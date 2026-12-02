package ru.samsung.gamestudio.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSettings;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.ButtonView;
import ru.samsung.gamestudio.components.ImageView;
import ru.samsung.gamestudio.components.TextView;
import ru.samsung.gamestudio.managers.MemoryManager;

public class MapScreen extends ScreenAdapter {

    // Этот кусок кода отвечает за ссылку на игру и элементы карты: фон с дорожкой, заголовок, планеты, их названия, замок, кораблик и кнопку «Назад»
    MyGdxGame myGdxGame;
    ImageView backgroundView;
    TextView titleView;
    ButtonView[] planetButtons;
    TextView[] planetNameViews;
    ImageView lockView;
    ImageView markerView;
    ButtonView backButton;

    // Этот кусок кода отвечает за то, сколько планет открыто: их можно нажимать, остальные под замком
    int openedLevels;

    public MapScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;

        backgroundView = new ImageView(0, 0, GameResources.MAP_BG_IMG_PATH);
        titleView = new TextView(myGdxGame.largeWhiteFont, 0, 1160, "Карта галактики");
        titleView.setPosition((GameSettings.SCREEN_WIDTH - titleView.getWidth()) / 2, 1160);

        // Этот кусок кода отвечает за пять планет-кнопок и подписи под ними, центры планет берём из GameSettings
        planetButtons = new ButtonView[GameSettings.LEVEL_COUNT];
        planetNameViews = new TextView[GameSettings.LEVEL_COUNT];
        for (int i = 0; i < GameSettings.LEVEL_COUNT; i++) {
            float left = GameSettings.PLANET_X[i] - GameSettings.PLANET_SIZE / 2f;
            float bottom = GameSettings.PLANET_Y[i] - GameSettings.PLANET_SIZE / 2f;
            planetButtons[i] = new ButtonView(left, bottom, GameSettings.PLANET_SIZE, GameSettings.PLANET_SIZE, GameResources.PLANET_IMG_PATHS[i]);

            planetNameViews[i] = new TextView(myGdxGame.commonWhiteFont, 0, bottom - 34, (i + 1) + ". " + GameSettings.LEVEL_NAMES[i]);
            planetNameViews[i].setPosition(GameSettings.PLANET_X[i] - planetNameViews[i].getWidth() / 2, bottom - 34);
        }

        lockView = new ImageView(0, 0, 56, 56, GameResources.LOCK_IMG_PATH);
        markerView = new ImageView(0, 0, 72, 72, GameResources.SHIP_IMG_PATH);
        backButton = new ButtonView(280, 30, 160, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Назад");
    }

    // Этот кусок кода отвечает за чтение прогресса из памяти и за кораблик рядом с последней открытой планетой
    @Override
    public void show() {
        openedLevels = Math.max(1, Math.min(GameSettings.LEVEL_COUNT, MemoryManager.loadOpenedLevels()));
        int current = openedLevels - 1;
        markerView.setPosition(GameSettings.PLANET_X[current] + 62, GameSettings.PLANET_Y[current] + 34);
    }

    @Override
    public void render(float delta) {
        handleInput();

        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        myGdxGame.batch.begin();

        backgroundView.draw(myGdxGame.batch);
        titleView.draw(myGdxGame.batch);

        // Этот кусок кода отвечает за планеты: закрытые рисуем затемнёнными и кладём на них замок
        for (int i = 0; i < GameSettings.LEVEL_COUNT; i++) {
            if (i < openedLevels) {
                planetButtons[i].draw(myGdxGame.batch);
            } else {
                myGdxGame.batch.setColor(0.35f, 0.35f, 0.4f, 1f);
                planetButtons[i].draw(myGdxGame.batch);
                myGdxGame.batch.setColor(Color.WHITE);
                lockView.setPosition(GameSettings.PLANET_X[i] - 28, GameSettings.PLANET_Y[i] - 28);
                lockView.draw(myGdxGame.batch);
            }
            planetNameViews[i].draw(myGdxGame.batch);
        }

        markerView.draw(myGdxGame.batch);
        backButton.draw(myGdxGame.batch);

        myGdxGame.batch.end();
    }

    // Этот кусок кода отвечает за нажатия: открытая планета запускает свой уровень, «Назад» возвращает в меню
    private void handleInput() {
        if (Gdx.input.justTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            if (backButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                myGdxGame.setScreen(myGdxGame.menuScreen);
            }
            for (int i = 0; i < openedLevels; i++) {
                if (planetButtons[i].isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                    myGdxGame.currentLevel = i;
                    myGdxGame.setScreen(myGdxGame.gameScreen);
                }
            }
        }
    }
}
