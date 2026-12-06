package ru.samsung.gamestudio;

public class GameResources {

    // Этот кусок кода отвечает за хранение путей к текстурам игровых объектов
    public static final String SHIP_IMG_PATH = "textures/ship.png";
    public static final String BULLET_IMG_PATH = "textures/bullet.png";
    public static final String[] TRASH_IMG_PATHS = {
        "textures/trash_satellite.png",
        "textures/trash_can.png",
        "textures/trash_boot.png"
    };

    // Этот кусок кода отвечает за хранение путей к текстурам интерфейса и шрифту
    public static final String BACKGROUND_IMG_PATH = "textures/background.png";
    public static final String BLACKOUT_TOP_IMG_PATH = "textures/blackout_top.png";
    public static final String BLACKOUT_FULL_IMG_PATH = "textures/blackout_full.png";
    public static final String BLACKOUT_MIDDLE_IMG_PATH = "textures/blackout_middle.png";
    public static final String LIVE_IMG_PATH = "textures/life.png";
    public static final String PAUSE_IMG_PATH = "textures/pause_icon.png";
    public static final String BUTTON_SHORT_BG_IMG_PATH = "textures/button_background_short.png";
    public static final String BUTTON_LONG_BG_IMG_PATH = "textures/button_background_long.png";
    public static final String PROGRESS_TRACK_IMG_PATH = "textures/progress_track.png";
    public static final String PROGRESS_FILL_IMG_PATH = "textures/progress_fill.png";
    public static final String FONT_PATH = "fonts/montserrat.ttf";

    // Этот кусок кода отвечает за хранение путей к картинкам карты: фон с дорожкой, планеты и замок для закрытых
    public static final String MAP_BG_IMG_PATH = "textures/map_bg.png";
    public static final String LOCK_IMG_PATH = "textures/lock.png";
    public static final String[] PLANET_IMG_PATHS = {
        "textures/planet1.png",
        "textures/planet2.png",
        "textures/planet3.png",
        "textures/planet4.png",
        "textures/planet5.png"
    };

    // Этот кусок кода отвечает за хранение путей к фонам пяти уровней
    public static final String[] LEVEL_BG_IMG_PATHS = {
        "textures/level1_bg.png",
        "textures/level2_bg.png",
        "textures/level3_bg.png",
        "textures/level4_bg.png",
        "textures/level5_bg.png"
    };

    // Этот кусок кода отвечает за картинки пяти боссов, их снарядов (номер как у планеты) и красной полоски здоровья
    public static final String[] BOSS_IMG_PATHS = {
        "textures/boss1.png",
        "textures/boss2.png",
        "textures/boss3.png",
        "textures/boss4.png",
        "textures/boss5.png"
    };
    public static final String[] BOSS_SHOT_IMG_PATHS = {
        "textures/shot_milk.png",
        "textures/shot_smoke.png",
        "textures/shot_ball.png",
        "textures/shot_shell.png",
        "textures/shot_x.png"
    };
    public static final String BOSS_HP_FILL_IMG_PATH = "textures/boss_hp_fill.png";

    // Этот кусок кода отвечает за картинки бонусов (порядок как в BonusType) и пузыря щита вокруг корабля
    public static final String[] BONUS_IMG_PATHS = {
        "textures/bonus_shield.png",
        "textures/bonus_triple.png",
        "textures/bonus_life.png"
    };
    public static final String SHIELD_IMG_PATH = "textures/shield.png";

    // Этот кусок кода отвечает за картинку Муси в космическом шлеме
    public static final String MUSYA_IMG_PATH = "textures/musya.png";

    // Этот кусок кода отвечает за картинку пришельца из пасхалки с безумием
    public static final String ALIEN_IMG_PATH = "textures/alien.png";

    // Этот кусок кода отвечает за картинки осколков: пластилиновые крошки четырёх цветов
    public static final String[] DEBRIS_IMG_PATHS = {
        "textures/debris1.png",
        "textures/debris2.png",
        "textures/debris3.png",
        "textures/debris4.png"
    };

    // Этот кусок кода отвечает за хранение путей к музыке и звуковым эффектам
    public static final String BACKGROUND_MUSIC_PATH = "sounds/background_music.mp3";
    public static final String SHOOT_SOUND_PATH = "sounds/shoot.mp3";
    public static final String DESTROY_SOUND_PATH = "sounds/destroy.mp3";

}
