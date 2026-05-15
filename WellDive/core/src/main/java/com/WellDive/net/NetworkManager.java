package com.WellDive.net;

import com.WellDive.ecs.components.types.AchievementName;
import com.WellDive.game.AchievementEvaluator;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/** Handles all HTTP communications for the game. */
public class NetworkManager {

    public interface NetworkCallback {
        void onSuccess(String response);
        void onFailure(String errorMessage);
    }

    private interface NetworkCallbackByte {
        void onSuccess(byte[] response);
        void onFailure(String errorMessage);
    }

    // Hash password
    private static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new RuntimeException(ex);
        }
    }

    private static String encodePathSegment(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

    private static void sendRequest(Net.HttpRequest request, final NetworkCallbackByte callback) {
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                final int statusCode = httpResponse.getStatus().getStatusCode();
                final byte[] resultBytes = httpResponse.getResult();

                Gdx.app.postRunnable(() -> {
                    if (callback != null) {
                        if (statusCode >= 200 && statusCode < 300) {
                            callback.onSuccess(resultBytes);
                        } else {
                            String responseText = resultBytes != null ? new String(resultBytes, StandardCharsets.UTF_8) : "";
                            callback.onFailure("HTTP " + statusCode + ": " + responseText);
                        }
                    }
                });
            }

            @Override
            public void failed(Throwable t) {
                final String errorMessage = t.getMessage();
                Gdx.app.postRunnable(() -> {
                    if (callback != null) {
                        callback.onFailure(errorMessage != null ? errorMessage : "Unknown Network Error");
                    }
                });
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> {
                    if (callback != null) {
                        callback.onFailure("Request was cancelled.");
                    }
                });
            }
        });
    }

    private static void sendGetRequest(String url, final NetworkCallback callback) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(url);

        sendRequest(request, new NetworkCallbackByte() {
            @Override
            public void onSuccess(byte[] responseBytes) {
                String strResult = responseBytes != null ? new String(responseBytes, StandardCharsets.UTF_8) : "";
                if (callback != null) callback.onSuccess(strResult);
            }

            @Override
            public void onFailure(String errorMessage) {
                if (callback != null) callback.onFailure(errorMessage);
            }
        });
    }

    private static void sendGetRequest(String url, final NetworkCallbackByte callback) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(url);
        sendRequest(request, callback);
    }

    public static void login(String email, String password, final NetworkCallback callback) {
        sendGetRequest(Constants.LOGIN_URL + "/" + email + "/" + hashPassword(password), callback);
    }

    public static void register(String username, String email, String password, final NetworkCallback callback) {
        sendGetRequest(Constants.REGISTER_URL + "/" + username + "/" + email + "/" + hashPassword(password), callback);
    }

    public static void logout(String email, final NetworkCallback callback) {
        sendGetRequest(Constants.LOGOUT_URL + "/" + email, callback);
    }

    public static void ping(String email, final NetworkCallback callback) {
        sendGetRequest(Constants.PING_URL + "/" + email, callback);
    }

    public static void statistics(String email, final NetworkCallback callback) {
        sendGetRequest(Constants.STATISTICS_URL + "/" + encodePathSegment(email), callback);
    }

    public static void submitLevelRecord(String email, int mapId, double clearTime, int score, final NetworkCallback callback) {
        String clearTimeText = String.format(Locale.US, "%.2f", clearTime);
        sendGetRequest(
            Constants.SUBMIT_LEVEL_RECORD_URL + "/" + mapId + "/" + clearTimeText + "/" + score + "/" + encodePathSegment(email),
            callback
        );
    }

    public static void updateUserStats(String email, int lastLevelId, int kills, final NetworkCallback callback) {
        sendGetRequest(
            Constants.UPDATE_USER_STATS_URL + "/" + lastLevelId + "/" + kills + "/" + encodePathSegment(email),
            callback
        );
    }

    public static void leaderboard(int mapId, final NetworkCallback callback) {
        sendGetRequest(Constants.LEADERBOARD_URL + "/" + mapId, callback);
    }

    public static void unlockAchievement(String email, String achievementName, final NetworkCallback callback) {
        sendGetRequest(
            Constants.UNLOCK_ACHIEVEMENT_URL + "/" + encodePathSegment(achievementName) + "/" + encodePathSegment(email),
            callback
        );
    }

    public static void getUserAchievements(String email, final NetworkCallback callback) {
        sendGetRequest(Constants.GET_USER_ACHIEVEMENTS_URL + "/" + encodePathSegment(email), callback);
    }

    public static void getCompletedMaps(String email, final NetworkCallback callback) {
        sendGetRequest(Constants.GET_COMPLETED_MAPS_URL + "/" + encodePathSegment(email), callback);
    }

    public static void downloadAvatar(final String avatarName, final NetworkCallback callback) {
        sendGetRequest(Constants.GET_AVATAR_URL + "/" + avatarName, new NetworkCallbackByte() {
            @Override
            public void onSuccess(byte[] imageBytes) {
                try {
                    if (imageBytes == null || imageBytes.length == 0) {
                        throw new IOException("Server returned 0 bytes");
                    }
                    FileHandle file = Gdx.files.local(Constants.LOCAL_AVATAR_PATH + "/" + avatarName);
                    if (!file.parent().exists()) {
                        file.parent().mkdirs();
                    }
                    file.writeBytes(imageBytes, false);
                    if (callback != null) callback.onSuccess(file.path());
                } catch (Exception e) {
                    if (callback != null) callback.onFailure("Error writing avatar: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                if (callback != null) callback.onFailure("Avatar download failed: " + errorMessage);
            }
        });
    }

    public static void downloadAchievement(final String achievementName, final NetworkCallback callback) {
        sendGetRequest(Constants.GET_ACHIEVEMENT_URL + "/" + achievementName, new NetworkCallbackByte() {
            @Override
            public void onSuccess(byte[] imageBytes) {
                try {
                    if (imageBytes == null || imageBytes.length == 0) {
                        throw new IOException("Server returned 0 bytes");
                    }
                    FileHandle file = Gdx.files.local(Constants.LOCAL_ACHIEVEMENT_PATH + "/" + achievementName);
                    if (!file.parent().exists()) {
                        file.parent().mkdirs();
                    }
                    file.writeBytes(imageBytes, false);
                    if (callback != null) callback.onSuccess(file.path());
                } catch (Exception e) {
                    if (callback != null) callback.onFailure("Error writing achievement: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                if (callback != null) callback.onFailure("Achievement download failed: " + errorMessage);
            }
        });
    }

    public static void postAvatar(String avatarName, String absoluteFilePath, final NetworkCallback callback) {
        FileHandle imageFile = Gdx.files.absolute(absoluteFilePath);
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(Constants.POST_URL);

        String boundary = "----LibGDXFormBoundary" + System.currentTimeMillis();
        request.setHeader("Content-Type", "multipart/form-data; boundary=" + boundary);

        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            String prefix = "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"image\"; filename=\"" + avatarName + "\"\r\n" +
                "Content-Type: application/octet-stream\r\n\r\n";
            outputStream.write(prefix.getBytes(StandardCharsets.UTF_8));
            outputStream.write(imageFile.readBytes());
            String suffix = "\r\n--" + boundary + "--\r\n";
            outputStream.write(suffix.getBytes(StandardCharsets.UTF_8));

            byte[] finalPayload = outputStream.toByteArray();
            request.setContent(new ByteArrayInputStream(finalPayload), finalPayload.length);

        } catch (IOException e) {
            if (callback != null) callback.onFailure(e.getMessage());
            return;
        }

        sendRequest(request, new NetworkCallbackByte() {
            @Override
            public void onSuccess(byte[] responseBytes) {
                String strResult = responseBytes != null ? new String(responseBytes, StandardCharsets.UTF_8) : "";
                FileHandle file = Gdx.files.local(Constants.LOCAL_AVATAR_PATH + "/" + avatarName);
                if (!file.parent().exists()) {
                    file.parent().mkdirs();
                }
                imageFile.copyTo(file);
                if (callback != null) callback.onSuccess(strResult);
            }

            @Override
            public void onFailure(String errorMessage) {
                if (callback != null) callback.onFailure(errorMessage);
            }
        });
    }

    public static class RunStatisticsData {
        public String email;
        public int mapId;
        public double clearTime;
        public int finalScore;
        public int finalKills;
        public boolean levelComplete;
        public Array<AchievementName> achievements;
    }

    public interface FullSyncCallback {
        void onComplete(boolean isSuccess, String leaderboardJson, String errorMessage);
    }

    public static void submitFullRunData(final RunStatisticsData data, final FullSyncCallback callback) {
        if (!data.levelComplete) {
            unlockAchievements(data.email, data.achievements);
            leaderboard(data.mapId, new NetworkCallback() {
                @Override
                public void onSuccess(String leaderboardResponse) {
                    if (callback != null) callback.onComplete(true, leaderboardResponse, null);
                }

                @Override
                public void onFailure(String error) {
                    if (callback != null) callback.onComplete(false, null, "Failed to get ranking: " + error);
                }
            });
            return;
        }

        submitLevelRecord(data.email, data.mapId, data.clearTime, data.finalScore, new NetworkCallback() {
            @Override
            public void onSuccess(String response) {

                updateUserStats(data.email, data.mapId, data.finalKills, null);
                unlockAchievements(data.email, data.achievements);
                unlockJourneyToTheCoreIfComplete(data.email);

                leaderboard(data.mapId, new NetworkCallback() {
                    @Override
                    public void onSuccess(String leaderboardResponse) {
                        if (callback != null) callback.onComplete(true, leaderboardResponse, null);
                    }

                    @Override
                    public void onFailure(String error) {
                        if (callback != null) callback.onComplete(false, null, "Upload successful but failed to get ranking: " + error);
                    }
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                if (callback != null) callback.onComplete(false, null, "成绩上传失败: " + errorMessage);
            }
        });
    }

    private static void unlockAchievements(String email, Array<AchievementName> achievements) {
        if (achievements == null) {
            return;
        }
        for (int i = 0; i < achievements.size; i++) {
            unlockAchievement(email, achievements.get(i).getStorageName(), null);
        }
    }

    private static void unlockJourneyToTheCoreIfComplete(String email) {
        getCompletedMaps(email, new NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    Array<AchievementName> achievements = AchievementEvaluator.evaluateCompletedMaps(response);
                    for (int i = 0; i < achievements.size; i++) {
                        unlockAchievement(email, achievements.get(i).getStorageName(), null);
                    }
                } catch (Exception e) {
                    Gdx.app.error("NetworkManager", "Failed to evaluate JourneyToTheCore from completed maps: " + response, e);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.error("NetworkManager", "Failed to fetch completed maps for JourneyToTheCore: " + errorMessage);
            }
        });
    }
}
