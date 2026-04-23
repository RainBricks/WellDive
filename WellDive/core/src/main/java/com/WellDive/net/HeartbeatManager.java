package com.WellDive.net;

import com.WellDive.storage.UserDataManager;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Timer;

public class HeartbeatManager {
    private final Timer.Task pingTask;

    public HeartbeatManager() {
        pingTask = new Timer.Task() {
            @Override
            public void run() {
                sendPing();
            }
        };
    }

    public void start() {
        Gdx.app.log("HeartbeatManager", "Heartbeat started");
        Timer.schedule(pingTask, Constants.PING_INTERVAL_SECONDS,Constants.PING_INTERVAL_SECONDS);
    }

    public void stop() {
        Gdx.app.log("HeartbeatManager", "Heartbeat stopped");
        if (pingTask != null && pingTask.isScheduled()) {
            pingTask.cancel();
        }
    }

    private void sendPing() {
        NetworkManager.ping(UserDataManager.getEmail(),new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                Gdx.app.log("HeartbeatManager", "Ping successful");
            }

            @Override
            public void onFailure(String errorMessage) {
                Gdx.app.error("HeartbeatManager", "Ping failed");
                // TODO: What should we do when we are disconnected?
            }
        });
    }
}
