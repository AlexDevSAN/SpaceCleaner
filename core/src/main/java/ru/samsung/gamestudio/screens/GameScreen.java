package ru.samsung.gamestudio.screens;

import com.badlogic.gdx.ScreenAdapter;
import ru.samsung.gamestudio.MyGdxGame;

public class GameScreen extends ScreenAdapter {

    // Этот кусок кода отвечает за связь игрового экрана с главным классом игры
    MyGdxGame myGdxGame;

    public GameScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
    }

}
