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
    private int bonusScore;
    int destructedTrashNumber;

    public GameSession() {
    }

    // Этот кусок кода отвечает за запуск уровня: обнуляем счёт и запоминаем, как часто на этом уровне падает мусор
    public void startGame(long trashCoolDown) {
        this.trashCoolDown = trashCoolDown;
        state = GameState.PLAYING;
        score = 0;
        bonusScore = 0;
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
    // (метод возвращает длину паузы: на неё GameScreen сдвигает свои таймеры)
    public long resumeGame() {
        state = GameState.PLAYING;
        long pauseLength = TimeUtils.millis() - pauseStartTime;
        sessionStartTime += pauseLength;
        // время следующего мусора тоже сдвигаем, иначе после долгой паузы мусор вылетал бы сразу
        nextTrashSpawnTime += pauseLength;
        return pauseLength;
    }

    // Этот кусок кода отвечает за сцену с пришельцем: время игры на это время замирает, как на паузе
    public void startScene() {
        state = GameState.INSANITY;
        pauseStartTime = TimeUtils.millis();
    }

    public void endScene() {
        resumeGame();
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
        // храним только лучшие RECORDS_COUNT результатов, чтобы таблица не росла без конца
        while (recordsTable.size() > GameSettings.RECORDS_COUNT) {
            recordsTable.remove(recordsTable.size() - 1);
        }
        MemoryManager.saveTableOfRecords(recordsTable);
    }

    // Этот кусок кода отвечает за регистрацию уничтожения мусора и расчёт текущих очков
    public void destructionRegistration() {
        destructedTrashNumber += 1;
    }

    public void updateScore() {
        // Math.max не даёт очкам уйти в минус, если штраф за Мусю больше набранного
        score = Math.max(0, (int) (TimeUtils.millis() - sessionStartTime) / 100 + destructedTrashNumber * 100 + bonusScore);
    }

    public int getScore() {
        return score;
    }

    // Этот кусок кода отвечает за награду сверх обычных очков, например за победу над боссом
    public void addBonus(int points) {
        bonusScore += points;
    }

    // Этот кусок кода отвечает за время игры на уровне без пауз: resumeGame сдвигает sessionStartTime на длину паузы
    public long getPlayTime() {
        return TimeUtils.millis() - sessionStartTime;
    }

    // Этот кусок кода отвечает за проверку, прошла ли минута и пора ли прилетать боссу
    public boolean isBossTime() {
        return getPlayTime() >= GameSettings.TIME_TO_BOSS;
    }

    // Этот кусок кода отвечает за долю пути до босса от 0 до 1, она нужна полоске сверху
    public float getProgressToBoss() {
        return Math.min(1f, (float) getPlayTime() / GameSettings.TIME_TO_BOSS);
    }

    // Этот кусок кода отвечает за проверку, показывать ли ещё название уровня в начале
    public boolean isLevelTitleVisible() {
        return getPlayTime() < GameSettings.LEVEL_TITLE_DURATION;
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
