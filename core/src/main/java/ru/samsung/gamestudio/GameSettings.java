package ru.samsung.gamestudio;

public class GameSettings {

    // Этот кусок кода отвечает за размеры игрового экрана
    public static final int SCREEN_WIDTH = 720;
    public static final int SCREEN_HEIGHT = 1280;

    // Этот кусок кода отвечает за настройки шага физического мира Box2D и масштаб
    public static final float STEP_TIME = 1f / 60;
    public static final int VELOCITY_ITERATIONS = 6;
    public static final int POSITION_ITERATIONS = 6;
    public static final float SCALE = 0.05f;

    // Этот кусок кода отвечает за размеры корабля и силу его перемещения
    public static final int SHIP_WIDTH = 150;
    public static final int SHIP_HEIGHT = 150;
    public static final float SHIP_FORCE_RATIO = 10;

    // Этот кусок кода отвечает за размеры, скорость и начальную задержку появления мусора
    public static final int TRASH_WIDTH = 140;
    public static final int TRASH_HEIGHT = 100;
    public static final int TRASH_VELOCITY = -20;
    public static final long STARTING_TRASH_APPEARANCE_COOL_DOWN = 2000;

    // Этот кусок кода отвечает за размеры, скорость и перезарядку лазерных пуль
    public static final int BULLET_WIDTH = 15;
    public static final int BULLET_HEIGHT = 45;
    public static final int BULLET_VELOCITY = 200;
    public static final int SHOOTING_COOL_DOWN = 1000;

    // Этот кусок кода отвечает за биты категорий объектов для фильтрации столкновений
    public static final short TRASH_BIT = 1;
    public static final short SHIP_BIT = 2;
    public static final short BULLET_BIT = 4;

}
