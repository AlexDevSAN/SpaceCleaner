package ru.samsung.gamestudio;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.managers.AudioManager;
import ru.samsung.gamestudio.screens.GameScreen;
import ru.samsung.gamestudio.screens.MapScreen;
import ru.samsung.gamestudio.screens.MenuScreen;
import ru.samsung.gamestudio.screens.SettingsScreen;

public class MyGdxGame extends Game {

    // Этот кусок кода отвечает за основные компоненты игры, камеру, физический мир, шрифты и менеджер аудио
    public SpriteBatch batch;
    public OrthographicCamera camera;
    public World world;
    public Vector3 touch;
    public BitmapFont commonWhiteFont;
    public BitmapFont largeWhiteFont;
    public BitmapFont commonBlackFont;

    public GameScreen gameScreen;
    public MenuScreen menuScreen;
    public SettingsScreen settingsScreen;
    public MapScreen mapScreen;

    // Этот кусок кода отвечает за номер выбранного на карте уровня: 0 это первая планета, 4 это пятая
    public int currentLevel;

    public AudioManager audioManager;

    float accumulator = 0;

    @Override
    public void create() {
        // Этот кусок кода отвечает за инициализацию Box2D, мира, камеры, аудио, экранов и запуск меню
        Box2D.init();
        world = new World(new Vector2(0, 0), true);

        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT);

        commonWhiteFont = FontBuilder.generate(24, Color.WHITE, GameResources.FONT_PATH);
        largeWhiteFont = FontBuilder.generate(48, Color.WHITE, GameResources.FONT_PATH);
        commonBlackFont = FontBuilder.generate(24, Color.BLACK, GameResources.FONT_PATH);

        audioManager = new AudioManager();

        gameScreen = new GameScreen(this);
        menuScreen = new MenuScreen(this);
        settingsScreen = new SettingsScreen(this);
        mapScreen = new MapScreen(this);

        setScreen(menuScreen);
    }

    // Этот кусок кода отвечает за обновление физического мира с фиксированным шагом времени
    public void stepWorld() {
        float delta = Gdx.graphics.getDeltaTime();
        accumulator += delta;

        if (accumulator >= GameSettings.STEP_TIME) {
            accumulator -= GameSettings.STEP_TIME;
            world.step(GameSettings.STEP_TIME, GameSettings.VELOCITY_ITERATIONS, GameSettings.POSITION_ITERATIONS);
        }
    }

    // Этот кусок кода отвечает за освобождение памяти при выходе: картинки игровых объектов, batch, шрифты, музыка и звуки, физический мир
    @Override
    public void dispose() {
        gameScreen.dispose();
        batch.dispose();
        commonWhiteFont.dispose();
        largeWhiteFont.dispose();
        commonBlackFont.dispose();
        audioManager.dispose();
        world.dispose();
    }
}
