package ru.samsung.gamestudio;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ru.samsung.gamestudio.screens.GameScreen;

public class MyGdxGame extends Game {

    // Этот кусок кода отвечает за объявление отрисовщика, камеры и игрового экрана
    public SpriteBatch batch;
    public OrthographicCamera camera;

    public GameScreen gameScreen;

    @Override
    public void create() {
        // Этот кусок кода отвечает за настройку камеры и запуск экрана игры
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT);

        gameScreen = new GameScreen(this);

        setScreen(gameScreen);
    }

    @Override
    public void dispose() {
        batch.dispose();
    }
}
