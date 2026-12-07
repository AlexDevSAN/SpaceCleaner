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

    // Этот кусок кода отвечает за неуязвимость корабля после удара: полторы секунды он мигает и не теряет жизни
    public static final long SHIP_INVULNERABILITY_TIME = 1500;

    // Этот кусок кода отвечает за размеры трёх видов мусора: спутник, банка, ботинок (номера как в GameResources.TRASH_IMG_PATHS)
    public static final int[] TRASH_WIDTHS = {140, 100, 114};
    public static final int[] TRASH_HEIGHTS = {106, 106, 106};

    // Этот кусок кода отвечает за размеры, скорость и перезарядку лазерных пуль (перезарядка 0,3 с, это больше трёх выстрелов в секунду)
    public static final int BULLET_WIDTH = 15;
    public static final int BULLET_HEIGHT = 45;
    public static final int BULLET_VELOCITY = 200;
    public static final int SHOOTING_COOL_DOWN = 300;

    // Этот кусок кода отвечает за биты категорий объектов для фильтрации столкновений
    public static final short TRASH_BIT = 1;
    public static final short SHIP_BIT = 2;
    public static final short BULLET_BIT = 4;
    public static final short BOSS_BIT = 8;
    public static final short BONUS_BIT = 16;
    public static final short MUSYA_BIT = 32;

    // Этот кусок кода отвечает за то, сколько лучших результатов хранит и показывает таблица рекордов
    public static final int RECORDS_COUNT = 5;

    // Этот кусок кода отвечает за уровни: сколько их, через сколько прилетает босс и сколько видно название уровня
    public static final int LEVEL_COUNT = 5;
    public static final long TIME_TO_BOSS = 60000;
    public static final long LEVEL_TITLE_DURATION = 2000;

    // Этот кусок кода отвечает за названия планет и за то, как быстро и как часто падает мусор на каждом уровне
    public static final String[] LEVEL_NAMES = {"Дюара", "O₂", "Jail", "Яйцо", "Rocia"};
    public static final int[] LEVEL_TRASH_VELOCITY = {-20, -23, -26, -29, -32};
    public static final long[] LEVEL_TRASH_COOL_DOWN = {2000, 1750, 1500, 1300, 1100};

    // Этот кусок кода отвечает за центры планет на карте и их размер (дорожка на картинке карты нарисована через эти точки)
    public static final int[] PLANET_X = {190, 520, 205, 515, 300};
    public static final int[] PLANET_Y = {240, 410, 600, 790, 980};
    public static final int PLANET_SIZE = 150;

    // Этот кусок кода отвечает за босса: размер, где он висит, откуда выезжает и как быстро (скорость в метрах в секунду Box2D)
    public static final int BOSS_WIDTH = 260;
    public static final int BOSS_HEIGHT = 220;
    public static final int BOSS_Y = 1060;
    public static final int BOSS_START_Y = 1400;
    public static final float BOSS_ENTRY_VELOCITY = 9;

    // Этот кусок кода отвечает за боссов пяти планет: имя, здоровье, скорость, перерыв между бросками, скорость снарядов и атака
    public static final String[] LEVEL_BOSS_NAMES = {"Молокосос", "CO₂", "Prisoner", "Еггфиг", "Некий мистер X"};
    public static final int[] BOSS_HP = {30, 60, 90, 120, 150};
    public static final float[] BOSS_VELOCITY = {6, 7, 8, 9, 10};
    public static final long[] BOSS_THROW_COOL_DOWN = {1800, 1700, 1600, 1500, 1400};
    public static final float[] BOSS_SHOT_VELOCITY = {14, 15, 16, 17, 18};
    public static final BossAttack[] LEVEL_BOSS_ATTACK = {BossAttack.SINGLE, BossAttack.FAN, BossAttack.AIMED, BossAttack.WALL, BossAttack.ALL};

    // Этот кусок кода отвечает за честный бой: вспышка перед броском, злость на половине здоровья и награда за победу
    public static final long BOSS_WARNING_TIME = 500;
    public static final float BOSS_ANGRY_SPEED_UP = 1.4f;
    public static final float BOSS_ANGRY_COOL_DOWN = 0.75f;
    public static final int BOSS_BONUS = 1000;

    // Этот кусок кода отвечает за снаряды босса и стену: размер снаряда, шесть мест в ряду и шаг между ними
    public static final int BOSS_SHOT_SIZE = 70;
    public static final int WALL_SLOTS = 6;
    public static final int WALL_FIRST_X = 60;
    public static final int WALL_STEP = 120;

    // Этот кусок кода отвечает за веер из трёх снарядов: на сколько пикселей крайние стоят в стороне и насколько сильно летят вбок
    public static final int FAN_OFFSET = 80;
    public static final float FAN_SPREAD = 0.4f;

    // Этот кусок кода отвечает за бонусы: размер, скорость падения и шанс в процентах выпасть из мусора или снаряда босса
    public static final int BONUS_SIZE = 70;
    public static final int BONUS_VELOCITY = -6;
    public static final int BONUS_CHANCE_FROM_TRASH = 12;
    public static final int BONUS_CHANCE_FROM_BOSS_SHOT = 8;

    // Этот кусок кода отвечает за действие бонусов: сколько длятся щит и тройной выстрел, максимум жизней и наклон крайних пуль
    public static final long SHIELD_TIME = 5000;
    public static final long TRIPLE_SHOT_TIME = 8000;
    public static final int MAX_LIVES = 3;
    public static final float TRIPLE_SHOT_SPREAD = 0.15f;
    // Этот кусок кода отвечает за сдвиг крайних пуль от средней (тела пуль круглые, радиус 22,5 пикселя, и при сдвиге 50 они не задевают друг друга) и за размер пузыря щита
    public static final int TRIPLE_SHOT_OFFSET = 50;
    public static final int SHIELD_SIZE = 210;

    // Этот кусок кода отвечает за пасхалку с Мусей: шанс в процентах прилететь вместо мусора, размер, скорость, штраф и награда
    public static final int MUSYA_CHANCE = 3;
    public static final int MUSYA_WIDTH = 100;
    public static final int MUSYA_HEIGHT = 130;
    public static final int MUSYA_VELOCITY = -6;
    public static final int MUSYA_PENALTY = 200;
    public static final int MUSYA_REWARD = 300;

    // Этот кусок кода отвечает за то, сколько видна всплывающая надпись («Муся спасена!», «Мяу!»)
    public static final long POPUP_TIME = 1500;

    // Этот кусок кода отвечает за осколки: сколько мест для них, сколько кадров живёт осколок, его размер и сколько их от мусора, снаряда и босса
    public static final int DEBRIS_MAX = 80;
    public static final int DEBRIS_LIFE = 30;
    public static final int DEBRIS_SIZE = 20;
    public static final int DEBRIS_FROM_TRASH = 8;
    public static final int DEBRIS_FROM_SHOT = 5;
    public static final int DEBRIS_FROM_BOSS = 40;

    // Этот кусок кода отвечает за тряску экрана: сколько миллисекунд и на сколько пикселей при ударе по кораблю и при победе над боссом
    public static final long SHAKE_TIME = 300;
    public static final int SHAKE_POWER = 8;
    public static final long BOSS_SHAKE_TIME = 600;
    public static final int BOSS_SHAKE_POWER = 14;

    // Этот кусок кода отвечает за паузу между победой над боссом и окном «Уровень пройден»: секунда, чтобы увидеть взрыв
    public static final long VICTORY_DELAY = 1000;

    // Этот кусок кода отвечает за пасхалку с безумием: после скольких поражений подряд на одном боссе прилетает пришелец
    public static final int INSANITY_LOSSES = 3;

    // Этот кусок кода отвечает за пришельца: размер, откуда он прилетает, где висит, с какой скоростью летит и где его субтитры
    public static final int ALIEN_SIZE = 300;
    public static final int ALIEN_START_Y = 1500;
    public static final int ALIEN_Y = 800;
    public static final int ALIEN_SPEED = 12;
    public static final int ALIEN_TEXT_Y = 560;

}
