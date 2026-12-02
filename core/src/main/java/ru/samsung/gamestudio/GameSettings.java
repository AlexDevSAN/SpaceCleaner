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

    // Этот кусок кода отвечает за размеры трёх видов мусора: спутник, банка, ботинок (номера как в GameResources.TRASH_IMG_PATHS)
    public static final int[] TRASH_WIDTHS = {140, 100, 114};
    public static final int[] TRASH_HEIGHTS = {106, 106, 106};

    // Этот кусок кода отвечает за размеры, скорость и перезарядку лазерных пуль (перезарядка 0,3 с — больше трёх выстрелов в секунду)
    public static final int BULLET_WIDTH = 15;
    public static final int BULLET_HEIGHT = 45;
    public static final int BULLET_VELOCITY = 200;
    public static final int SHOOTING_COOL_DOWN = 300;

    // Этот кусок кода отвечает за биты категорий объектов для фильтрации столкновений
    public static final short TRASH_BIT = 1;
    public static final short SHIP_BIT = 2;
    public static final short BULLET_BIT = 4;

    // Этот кусок кода отвечает за уровни: сколько их, сколько длится уровень и сколько видно его название
    public static final int LEVEL_COUNT = 5;
    public static final long LEVEL_DURATION = 60000;
    public static final long LEVEL_TITLE_DURATION = 2000;

    // Этот кусок кода отвечает за названия планет и за то, как быстро и как часто падает мусор на каждом уровне
    public static final String[] LEVEL_NAMES = {"Дюара", "O₂", "Jail", "Яйцо", "Rocia"};
    public static final int[] LEVEL_TRASH_VELOCITY = {-20, -23, -26, -29, -32};
    public static final long[] LEVEL_TRASH_COOL_DOWN = {2000, 1750, 1500, 1300, 1100};

    // Этот кусок кода отвечает за центры планет на карте и их размер (дорожка на картинке карты нарисована через эти точки)
    public static final int[] PLANET_X = {190, 520, 205, 515, 300};
    public static final int[] PLANET_Y = {240, 410, 600, 790, 980};
    public static final int PLANET_SIZE = 150;

}
