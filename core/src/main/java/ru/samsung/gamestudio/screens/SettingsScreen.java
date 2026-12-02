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
import ru.samsung.gamestudio.components.MovingBackgroundView;
import ru.samsung.gamestudio.components.TextView;
import ru.samsung.gamestudio.managers.MemoryManager;

import java.util.ArrayList;

public class SettingsScreen extends ScreenAdapter {

    // Этот кусок кода отвечает за ссылку на игру и элементы интерфейса экрана настроек
    MyGdxGame myGdxGame;

    MovingBackgroundView backgroundView;
    TextView titleTextView;
    ImageView blackoutImageView;
    ButtonView returnButton;
    TextView musicSettingView;
    TextView soundSettingView;
    TextView clearSettingView;
    TextView resetLevelsView;

    public SettingsScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;

        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        titleTextView = new TextView(myGdxGame.largeWhiteFont, 0, 956, "Настройки");
        titleTextView.setPosition((GameSettings.SCREEN_WIDTH - titleTextView.getWidth()) / 2, 956);
        // Этот кусок кода отвечает за тёмную панель под пунктами: нужна маленькая подложка, полноэкранная вылезала за экран и затемняла заголовок
        blackoutImageView = new ImageView(85, 365, GameResources.BLACKOUT_MIDDLE_IMG_PATH);
        clearSettingView = new TextView(myGdxGame.commonWhiteFont, 173, 599, "Очистить рекорды");
        // Этот кусок кода отвечает за пункт, который снова закрывает все планеты, кроме первой
        resetLevelsView = new TextView(myGdxGame.commonWhiteFont, 173, 540, "Сбросить уровни");

        musicSettingView = new TextView(
            myGdxGame.commonWhiteFont,
            173, 717,
            "Музыка: " + translateStateToText(myGdxGame.audioManager.isMusicOn)
        );

        soundSettingView = new TextView(
            myGdxGame.commonWhiteFont,
            173, 658,
            "Звуки: " + translateStateToText(myGdxGame.audioManager.isSoundOn)
        );

        returnButton = new ButtonView(
            280, 447,
            160, 70,
            myGdxGame.commonBlackFont,
            GameResources.BUTTON_SHORT_BG_IMG_PATH,
            "Назад"
        );
    }

    @Override
    public void render(float delta) {
        handleInput();

        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        myGdxGame.batch.begin();

        backgroundView.draw(myGdxGame.batch);
        titleTextView.draw(myGdxGame.batch);
        blackoutImageView.draw(myGdxGame.batch);
        returnButton.draw(myGdxGame.batch);
        musicSettingView.draw(myGdxGame.batch);
        soundSettingView.draw(myGdxGame.batch);
        clearSettingView.draw(myGdxGame.batch);
        resetLevelsView.draw(myGdxGame.batch);

        myGdxGame.batch.end();
    }

    // Этот кусок кода отвечает за обработку нажатий на элементы настроек и сохранение изменений в память
    void handleInput() {
        if (Gdx.input.justTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            if (returnButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                myGdxGame.setScreen(myGdxGame.menuScreen);
            }
            if (clearSettingView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                MemoryManager.saveTableOfRecords(new ArrayList<>());
                clearSettingView.setText("Рекорды очищены");
            }
            if (resetLevelsView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                MemoryManager.saveOpenedLevels(1);
                resetLevelsView.setText("Уровни сброшены");
            }
            if (musicSettingView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                MemoryManager.saveMusicSettings(!MemoryManager.loadIsMusicOn());
                musicSettingView.setText("Музыка: " + translateStateToText(MemoryManager.loadIsMusicOn()));
                myGdxGame.audioManager.updateMusicFlag();
            }
            if (soundSettingView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                MemoryManager.saveSoundSettings(!MemoryManager.loadIsSoundOn());
                soundSettingView.setText("Звуки: " + translateStateToText(MemoryManager.loadIsSoundOn()));
                myGdxGame.audioManager.updateSoundFlag();
            }
        }
    }

    // Этот кусок кода отвечает за преобразование булевого флага в текст «вкл» или «выкл»
    private String translateStateToText(boolean state) {
        return state ? "вкл" : "выкл";
    }
}
