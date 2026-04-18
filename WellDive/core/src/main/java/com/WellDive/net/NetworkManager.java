package com.WellDive.net;

import com.WellDive.storage.UserDataManager;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.files.FileHandle;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/** Handles all HTTP communications for the game. */
public class NetworkManager {

    // Interface for handling asynchronous network responses.
    public interface RequestCallback {
        void onSuccess(Net.HttpResponse httpResponse);
        void onFailure(String errorMessage);
    }

    public interface NetworkCallback {
        void onSuccess(String response);
        void onFailure(String errorMessage);
    }

    public interface NetworkCallbackByte {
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

    // Sends an HTTP GET request to get string callback
    private static void sendGetRequest(String url, final NetworkCallback callback) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(url);

        sendRequest(request, new RequestCallback() {
            @Override
            public void onSuccess(Net.HttpResponse httpResponse) {
                Gdx.app.postRunnable(() -> {
                    if (callback != null) {
                        callback.onSuccess(httpResponse.getResultAsString());
                    }
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.postRunnable(() -> {
                    if (callback != null) {
                        callback.onFailure(errorMessage);
                    }
                });
            }
        });
    }

    // Sends an HTTP GET request to get byte callback
    private static void sendGetRequest(String url, final NetworkCallbackByte callback) {

        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(url);

        sendRequest(request, new RequestCallback() {
            @Override
            public void onSuccess(Net.HttpResponse httpResponse) {
                Gdx.app.postRunnable(() -> {
                    if (callback != null) {
                        callback.onSuccess(httpResponse.getResult());
                    }
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.postRunnable(() -> {
                    if (callback != null) {
                        callback.onFailure(errorMessage);
                    }
                });
            }
        });
    }

    // Internal helper method to execute the request and handle LibGDX threading.
    private static void sendRequest(Net.HttpRequest request, final RequestCallback callback) {
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                Gdx.app.postRunnable(() -> {
                    if (callback != null) {
                        callback.onSuccess(httpResponse);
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


    // Handle login
    public static void login(String email, String password, final NetworkCallback callback) {
        Gdx.app.log("NetworkManager", "Initiating login request for email: " + email);

        sendGetRequest(Constants.LOGIN_URL + "/" + email + "/" + hashPassword(password), new NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                Gdx.app.log("NetworkManager", "Login response received: " + response);

                if (callback != null) {
                    callback.onSuccess(response);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.error("NetworkManager", "Login request failed: " + errorMessage);
                if (callback != null) {
                    callback.onFailure(errorMessage);
                }
            }
        });
    }

    // Register.
    public static void register(String username, String email, String password, final NetworkCallback callback) {
        Gdx.app.log("NetworkManager", "Initiating registration for: " + username + " (" + email + ")");

        sendGetRequest(Constants.REGISTER_URL + "/" + username + "/" + email + "/" + hashPassword(password), new NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                Gdx.app.log("NetworkManager", "Registration response: " + response);
                if (callback != null) callback.onSuccess(response);
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.error("NetworkManager", "Registration failed: " + errorMessage);
                if (callback != null) callback.onFailure(errorMessage);
            }
        });
    }

    //Download avatar
    public static void downloadAvatar(String avatarName) {
        Gdx.app.log("NetworkManager", "Initiating avatar download from: " + Constants.GET_AVATAR_URL + "/" + avatarName);
        sendGetRequest(Constants.GET_AVATAR_URL + "/" + avatarName, new NetworkCallbackByte() {
            @Override
            public void onSuccess(byte[] imageBytes) {
                try {
                    FileHandle file = Gdx.files.local(Constants.LOCAL_AVATAR_PATH + "/" + avatarName);
                    file.writeBytes(imageBytes, false);
                    Gdx.app.log("NetworkManager", "Avatar successfully saved to:" + file.path());

                } catch (Exception e) {
                    final String errorMsg = "Error writing avatar to local storage: " + e.getMessage();
                    Gdx.app.error("NetworkManager", errorMsg, e);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.error("NetworkManager", "Avatar download failed: " + errorMessage);
            }
        });
    }

    // Post avatar
    public static void postAvatar(String email,FileHandle imageFile) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(Constants.POST_AVATAR_URL);

        // Generate a random boundary string to separate parts of the data
        String boundary = "----LibGDXFormBoundary" + System.currentTimeMillis();

        // Set the exact header required for file uploads
        request.setHeader("Content-Type", "multipart/form-data; boundary=" + boundary);

        try {
            // Use ByteArrayOutputStream to cleanly combine strings and raw image bytes
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            // Get extension
            String extension = "";
            int dotIndex = imageFile.name().lastIndexOf('.');
            if (dotIndex > 0) {
                extension = imageFile.name().substring(dotIndex);
            }

            // Make filename safe
            String safeEmail = email.replaceAll("[^a-zA-Z0-9]", "_");

            String uniqueFileName = safeEmail + extension;

            // Part 1: Prefix
            String prefix = "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"image\"; filename=\"" + uniqueFileName + "\"\r\n" +
                "Content-Type: application/octet-stream\r\n\r\n";
            outputStream.write(prefix.getBytes(StandardCharsets.UTF_8));

            // Part 2: The actual raw binary bytes
            outputStream.write(imageFile.readBytes());

            // Part 3: The closing boundary
            String suffix = "\r\n--" + boundary + "--\r\n";
            outputStream.write(suffix.getBytes(StandardCharsets.UTF_8));

            // Set the fully constructed byte array as the request content
            request.setContent(Arrays.toString(outputStream.toByteArray()));

        } catch (IOException e) {
            // If building the byte array fails, trigger the failure callback immediately
            Gdx.app.error("NetworkManager","Error building image payload: " + e.getMessage());
            return;
        }

        // Send the request using your existing unified method
        sendRequest(request, new RequestCallback() {
            @Override
            public void onSuccess(Net.HttpResponse httpResponse) {
                Gdx.app.log("NetworkManager","Successfully uploaded avatar");
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.error("NetworkManager","Error uploading avatar: " + errorMessage);
            }
        });
    }
}
