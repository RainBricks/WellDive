package com.WellDive.net;

import com.WellDive.storage.UserDataManager;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Timer;

public class HeartbeatManager {
    private Timer.Task pingTask;

    public HeartbeatManager() {
    }

    public void start(String email) {
        Gdx.app.log("HeartbeatManager", "Heartbeat started");
        pingTask = new Timer.Task() {
            @Override
            public void run() {
                sendPing(email);
            }
        };
        Timer.schedule(pingTask, 0,Constants.PING_INTERVAL_SECONDS);
    }

    public void stop() {
        Gdx.app.log("HeartbeatManager", "Heartbeat stopped");
        if (pingTask != null && pingTask.isScheduled()) {
            pingTask.cancel();
        }
    }

    private void sendPing(String email) {
        NetworkManager.ping(email,new NetworkManager.NetworkCallback() {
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
