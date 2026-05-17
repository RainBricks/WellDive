package com.WellDive.game;

import com.WellDive.ecs.components.PlayerComponent;

import static com.WellDive.game.GameConfig.*;

public final class ScoreCalculator {
    private ScoreCalculator() {
    }

    public static int calculateFinalScore(PlayerComponent player, double clearTimeSeconds) {
        int timeBonus = calculateTimeBonus(clearTimeSeconds);
        int activityScore =
            player.gemsCollected * SCORE_GEM
                + player.stompKills * SCORE_STOMP_KILL
                + player.shotKills * SCORE_SHOT_KILL
                + player.blocksDestroyed * SCORE_BLOCK_DESTROYED;

        return SCORE_BASE + timeBonus + activityScore;
    }

    private static int calculateTimeBonus(double clearTimeSeconds) {
        double safeTime = Math.max(1.0, clearTimeSeconds);
        double inverseRatio = SCORE_TARGET_CLEAR_SECONDS / (safeTime + SCORE_TARGET_CLEAR_SECONDS);
        return SCORE_MIN_TIME_BONUS + (int) Math.round(SCORE_MAX_TIME_BONUS * inverseRatio);
    }
}
