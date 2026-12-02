package ru.samsung.gamestudio;

import com.badlogic.gdx.utils.TimeUtils;
import ru.samsung.gamestudio.managers.MemoryManager;

import java.util.ArrayList;

public class GameSession {

    // Этот кусок кода отвечает за состояние сессии, счёт, сбитый мусор и временные метки
    public GameState state;
    long nextTrashSpawnTime;
    long sessionStartTime;
    long pauseStartTime;
    long trashCoolDown;
    private int score;
    int destructedTrashNumber;

    public GameSession() {
    }

    // Этот кусок кода отвечает за запуск уровня: обнуляем счёт и запоминаем, как часто на этом уровне падает мусор
    public void startGame(long trashCoolDown) {
        this.trashCoolDown = trashCoolDown;
        state = GameState.PLAYING;
        score = 0;
        destructedTrashNumber = 0;
        sessionStartTime = TimeUtils.millis();
        nextTrashSpawnTime = sessionStartTime + (long) (trashCoolDown * getTrashPeriodCoolDown());
    }

    // Этот кусок кода отвечает за перевод игры в состояние паузы и запоминание времени её начала
    public void pauseGame() {
        state = GameState.PAUSED;
        pauseStartTime = TimeUtils.millis();
    }

    // Этот кусок кода отвечает за выход из паузы и корректировку времени старта сессии
    public void resumeGame() {
        state = GameState.PLAYING;
        sessionStartTime += TimeUtils.millis() - pauseStartTime;
    }

    // Этот кусок кода отвечает за завершение игры и сохранение результата в таблицу рекордов
    public void endGame() {
        updateScore();
        state = GameState.ENDED;
        saveScoreToRecords();
    }

    // Этот кусок кода отвечает за прохождение уровня: результат тоже попадает в таблицу рекордов
    public void completeLevel() {
        updateScore();
        state = GameState.LEVEL_COMPLETE;
        saveScoreToRecords();
    }

    // Этот кусок кода отвечает за вставку результата в таблицу рекордов так, чтобы она шла от большего к меньшему
    private void saveScoreToRecords() {
        ArrayList<Integer> recordsTable = MemoryManager.loadRecordsTable();
        if (recordsTable == null) {
            recordsTable = new ArrayList<>();
        }
        int foundIdx = 0;
        for (; foundIdx < recordsTable.size(); foundIdx++) {
            if (recordsTable.get(foundIdx) < getScore()) break;
        }
        recordsTable.add(foundIdx, getScore());
        MemoryManager.saveTableOfRecords(recordsTable);
    }

    // Этот кусок кода отвечает за регистрацию уничтожения мусора и расчёт текущих очков
    public void destructionRegistration() {
        destructedTrashNumber += 1;
    }

    public void updateScore() {
        score = (int) (TimeUtils.millis() - sessionStartTime) / 100 + destructedTrashNumber * 100;
    }

    public int getScore() {
        return score;
    }

    // Этот кусок кода отвечает за проверку, прошла ли минута уровня (время на паузе не считается, его вычитает resumeGame)
    public boolean isLevelComplete() {
        return TimeUtils.millis() - sessionStartTime >= GameSettings.LEVEL_DURATION;
    }

    // Этот кусок кода отвечает за долю пройденного уровня от 0 до 1, она нужна полоске сверху
    public float getLevelProgress() {
        return Math.min(1f, (float) (TimeUtils.millis() - sessionStartTime) / GameSettings.LEVEL_DURATION);
    }

    // Этот кусок кода отвечает за проверку, показывать ли ещё название уровня в начале
    public boolean isLevelTitleVisible() {
        return TimeUtils.millis() - sessionStartTime < GameSettings.LEVEL_TITLE_DURATION;
    }

    // Этот кусок кода отвечает за проверку, пора ли создавать новый объект мусора
    public boolean shouldSpawnTrash() {
        if (nextTrashSpawnTime <= TimeUtils.millis()) {
            nextTrashSpawnTime = TimeUtils.millis() + (long) (trashCoolDown * getTrashPeriodCoolDown());
            return true;
        }
        return false;
    }

    // Этот кусок кода отвечает за расчёт коэффициента ускорения спавна мусора с течением времени
    private float getTrashPeriodCoolDown() {
        return (float) Math.exp(-0.001 * (TimeUtils.millis() - sessionStartTime) / 1000);
    }
}
