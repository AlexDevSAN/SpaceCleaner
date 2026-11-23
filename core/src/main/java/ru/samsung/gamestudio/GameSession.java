package ru.samsung.gamestudio;

import com.badlogic.gdx.utils.TimeUtils;

public class GameSession {

    // Этот кусок кода отвечает за хранение времени старта сессии и времени следующего появления мусора
    long nextTrashSpawnTime;
    long sessionStartTime;

    public GameSession() {
    }

    // Этот кусок кода отвечает за запуск отсчёта времени при старте новой игры
    public void startGame() {
        sessionStartTime = TimeUtils.millis();
        nextTrashSpawnTime = sessionStartTime + (long) (GameSettings.STARTING_TRASH_APPEARANCE_COOL_DOWN
            * getTrashPeriodCoolDown());
    }

    // Этот кусок кода отвечает за проверку, пора ли создавать новый объект мусора
    public boolean shouldSpawnTrash() {
        if (nextTrashSpawnTime <= TimeUtils.millis()) {
            nextTrashSpawnTime = TimeUtils.millis() + (long) (GameSettings.STARTING_TRASH_APPEARANCE_COOL_DOWN
                * getTrashPeriodCoolDown());
            return true;
        }
        return false;
    }

    // Этот кусок кода отвечает за расчёт коэффициента ускорения спавна мусора с течением времени
    private float getTrashPeriodCoolDown() {
        return (float) Math.exp(-0.001 * (TimeUtils.millis() - sessionStartTime) / 1000);
    }
}
