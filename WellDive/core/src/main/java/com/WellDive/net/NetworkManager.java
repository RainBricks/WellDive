package com.WellDive.net;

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
import java.util.Base64;

/** Handles all HTTP communications for the game. */
public class NetworkManager {

    // Interface for handling asynchronous network responses.
    public interface NetworkCallback {
        void onSuccess(String response);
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

    // Sends an HTTP GET request to the specified URL.
    private static void sendGetRequest(String url, final NetworkCallback callback) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(url);

        sendRequest(request, callback);
    }

    // Sends an HTTP POST request to the specified URL
    private static void sendPostRequest(String url, String content, final NetworkCallback callback) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(url);
        request.setContent(content);

        // It is standard practice to define the content type for POST requests
        request.setHeader("Content-Type", "application/x-www-form-urlencoded");

        sendRequest(request, callback);
    }

    // Sends an HTTP POST request with an image file using multipart/form-data.
    private static void sendImagePostRequest(FileHandle imageFile, final NetworkCallback callback) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(Constants.POST_AVATAR_URL);

        // Generate a random boundary string to separate parts of the data
        String boundary = "----LibGDXFormBoundary" + System.currentTimeMillis();

        // Set the exact header required for file uploads
        request.setHeader("Content-Type", "multipart/form-data; boundary=" + boundary);

        try {
            // Use ByteArrayOutputStream to cleanly combine strings and raw image bytes
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            // Part 1: The opening boundary and headers for the file part
            String prefix = "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"image\"; filename=\"" + imageFile.name() + "\"\r\n" +
                "Content-Type: application/octet-stream\r\n\r\n";
            outputStream.write(prefix.getBytes());

            // Part 2: The actual raw binary bytes of the image
            outputStream.write(imageFile.readBytes());

            // Part 3: The closing boundary
            String suffix = "\r\n--" + boundary + "--\r\n";
            outputStream.write(suffix.getBytes());

            // Set the fully constructed byte array as the request content
            request.setContent(Arrays.toString(outputStream.toByteArray()));

        } catch (IOException e) {
            // If building the byte array fails, trigger the failure callback immediately
            Gdx.app.postRunnable(() -> {
                if (callback != null) {
                    callback.onFailure("Error building image payload: " + e.getMessage());
                }
            });
            return;
        }

        // Send the request using your existing unified method
        sendRequest(request, callback);
    }

    // Internal helper method to execute the request and handle LibGDX threading.
    private static void sendRequest(Net.HttpRequest request, final NetworkCallback callback) {
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                final String result = httpResponse.getResultAsString();

                Gdx.app.postRunnable(() -> {
                    if (callback != null) {
                        callback.onSuccess(result);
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
}
