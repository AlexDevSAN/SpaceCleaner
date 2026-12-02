package ru.samsung.gamestudio.components;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class ImageView extends View {

    // Этот кусок кода отвечает за хранение и загрузку текстуры картинки
    Texture texture;

    public ImageView(float x, float y, String imagePath) {
        super(x, y);
        texture = new Texture(imagePath);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        this.width = texture.getWidth();
        this.height = texture.getHeight();
    }

    // Этот кусок кода отвечает за картинку заданного размера, а не размера самого файла (замок и кораблик на карте)
    public ImageView(float x, float y, float width, float height, String imagePath) {
        super(x, y, width, height);
        texture = new Texture(imagePath);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(texture, x, y, width, height);
    }

    @Override
    public void dispose() {
        texture.dispose();
    }
}
