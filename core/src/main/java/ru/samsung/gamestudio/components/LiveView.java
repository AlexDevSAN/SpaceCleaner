package ru.samsung.gamestudio.components;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ru.samsung.gamestudio.GameResources;

public class LiveView extends View {

    // Этот кусок кода отвечает за отступ между сердечками, текстуру и текущее число жизней
    private final static int livePadding = 6;

    Texture texture;
    int leftLives;

    public LiveView(float x, float y) {
        super(x, y);
        texture = new Texture(GameResources.LIVE_IMG_PATH);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        this.width = texture.getWidth();
        this.height = texture.getHeight();
        leftLives = 3;
    }

    // Этот кусок кода отвечает за обновление отображаемого количества жизней
    public void setLeftLives(int leftLives) {
        this.leftLives = leftLives;
    }

    // Этот кусок кода отвечает за отрисовку сердечек в зависимости от оставшихся жизней
    @Override
    public void draw(SpriteBatch batch) {
        if (leftLives > 0) batch.draw(texture, x + (texture.getWidth() + livePadding), y, width, height);
        if (leftLives > 1) batch.draw(texture, x, y, width, height);
        if (leftLives > 2) batch.draw(texture, x + 2 * (texture.getWidth() + livePadding), y, width, height);
    }

    @Override
    public void dispose() {
        texture.dispose();
    }
}
