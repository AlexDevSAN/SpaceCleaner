package ru.samsung.gamestudio.components;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class ProgressBarView extends View {

    // Этот кусок кода отвечает за две картинки полоски (подложка и заливка) и за то, какая часть полоски залита
    Texture trackTexture;
    Texture fillTexture;
    float progress;

    public ProgressBarView(float x, float y, float width, float height, String trackPath, String fillPath) {
        super(x, y, width, height);
        trackTexture = new Texture(trackPath);
        fillTexture = new Texture(fillPath);
        trackTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        fillTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        progress = 0;
    }

    // Этот кусок кода отвечает за то, какая часть полоски залита: 0 значит пусто, 1 значит вся
    public void setProgress(float progress) {
        this.progress = Math.max(0, Math.min(1, progress));
    }

    // Этот кусок кода отвечает за отрисовку: сначала вся подложка, поверх неё заливка нужной ширины
    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(trackTexture, x, y, width, height);
        batch.draw(fillTexture, x, y, width * progress, height);
    }

    @Override
    public void dispose() {
        trackTexture.dispose();
        fillTexture.dispose();
    }
}
