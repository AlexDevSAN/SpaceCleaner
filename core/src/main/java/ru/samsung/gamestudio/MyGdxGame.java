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
import ru.samsung.gamestudio.screens.GameScreen;

public class MyGdxGame extends Game {

    // Этот кусок кода отвечает за основные компоненты игры, камеру, физический мир и общий шрифт
    public SpriteBatch batch;
    public OrthographicCamera camera;
    public World world;
    public Vector3 touch;
    public BitmapFont commonWhiteFont;

    public GameScreen gameScreen;

    float accumulator = 0;

    @Override
    public void create() {
        // Этот кусок кода отвечает за инициализацию Box2D, мира, камеры, шрифта и запуск экрана игры
        Box2D.init();
        world = new World(new Vector2(0, 0), true);

        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT);

        commonWhiteFont = FontBuilder.generate(24, Color.WHITE, GameResources.FONT_PATH);

        gameScreen = new GameScreen(this);
        setScreen(gameScreen);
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

    @Override
    public void dispose() {
        batch.dispose();
    }
}
