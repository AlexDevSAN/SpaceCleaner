package ru.samsung.gamestudio.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;

import java.util.ArrayList;

public class MemoryManager {

    // Этот кусок кода отвечает за доступ к файлу постоянных сохранений игры
    private static final Preferences preferences = Gdx.app.getPreferences("user saves");

    // Этот кусок кода отвечает за сохранение и чтение настройки звуковых эффектов
    public static void saveSoundSettings(boolean isOn) {
        preferences.putBoolean("isSoundOn", isOn);
        preferences.flush();
    }

    public static boolean loadIsSoundOn() {
        return preferences.getBoolean("isSoundOn", true);
    }

    // Этот кусок кода отвечает за сохранение и чтение настройки фоновой музыки
    public static void saveMusicSettings(boolean isOn) {
        preferences.putBoolean("isMusicOn", isOn);
        preferences.flush();
    }

    public static boolean loadIsMusicOn() {
        return preferences.getBoolean("isMusicOn", true);
    }

    // Этот кусок кода отвечает за сохранение и чтение того, сколько планет на карте уже открыто (сначала одна)
    public static void saveOpenedLevels(int count) {
        preferences.putInteger("openedLevels", count);
        preferences.flush();
    }

    public static int loadOpenedLevels() {
        return preferences.getInteger("openedLevels", 1);
    }

    // Этот кусок кода отвечает за сохранение и чтение таблицы рекордов в формате JSON
    public static void saveTableOfRecords(ArrayList<Integer> table) {
        Json json = new Json();
        String tableInString = json.toJson(table);
        preferences.putString("recordTable", tableInString);
        preferences.flush();
    }

    public static ArrayList<Integer> loadRecordsTable() {
        if (!preferences.contains("recordTable")) {
            return null;
        }

        String scores = preferences.getString("recordTable");
        Json json = new Json();
        ArrayList<Integer> table = json.fromJson(ArrayList.class, scores);
        return table;
    }
}
