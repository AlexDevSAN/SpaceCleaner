package ru.samsung.gamestudio.components;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ru.samsung.gamestudio.GameSettings;

import java.util.Random;

public class DebrisView extends View {

    // Этот кусок кода отвечает за картинки осколков и за запас мест для них: у каждого осколка координаты, скорость, срок жизни и картинка гык
    Texture[] textures;
    float[] debrisX;
    float[] debrisY;
    float[] speedX;
    float[] speedY;
    int[] lifeLeft;
    int[] textureIndex;
    Random random;

    public DebrisView(String[] texturePaths) {
        super(0, 0);
        textures = new Texture[texturePaths.length];
        for (int i = 0; i < texturePaths.length; i++) {
            textures[i] = new Texture(texturePaths[i]);
            textures[i].setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        debrisX = new float[GameSettings.DEBRIS_MAX];
        debrisY = new float[GameSettings.DEBRIS_MAX];
        speedX = new float[GameSettings.DEBRIS_MAX];
        speedY = new float[GameSettings.DEBRIS_MAX];
        lifeLeft = new int[GameSettings.DEBRIS_MAX];
        textureIndex = new int[GameSettings.DEBRIS_MAX];
        random = new Random();
    }

    // Этот кусок кода отвечает за взрыв: count осколков разлетаются из точки (x, y) в случайные стороны
    public void burst(float x, float y, int count) {
        for (int i = 0; i < GameSettings.DEBRIS_MAX && count > 0; i++) {
            if (lifeLeft[i] > 0) continue;
            double angle = random.nextDouble() * Math.PI * 2;
            float speed = 2 + random.nextFloat() * 5;
            debrisX[i] = x;
            debrisY[i] = y;
            speedX[i] = (float) Math.cos(angle) * speed;
            speedY[i] = (float) Math.sin(angle) * speed;
            lifeLeft[i] = GameSettings.DEBRIS_LIFE;
            textureIndex[i] = random.nextInt(textures.length);
            count -= 1;
        }
    }

    // Этот кусок кода отвечает за полёт: каждый кадр осколок сдвигается на свою скорость, чуть тормозит и живёт на кадр меньше
    public void update() {
        for (int i = 0; i < GameSettings.DEBRIS_MAX; i++) {
            if (lifeLeft[i] <= 0) continue;
            debrisX[i] += speedX[i];
            debrisY[i] += speedY[i];
            speedX[i] *= 0.95f;
            speedY[i] *= 0.95f;
            lifeLeft[i] -= 1;
        }
    }

    // Этот кусок кода отвечает за удаление всех осколков при новом запуске уровня
    public void clear() {
        for (int i = 0; i < GameSettings.DEBRIS_MAX; i++) lifeLeft[i] = 0;
    }

    // Этот кусок кода отвечает за отрисовку: чем меньше осколку осталось жить, тем он прозрачнее
    @Override
    public void draw(SpriteBatch batch) {
        for (int i = 0; i < GameSettings.DEBRIS_MAX; i++) {
            if (lifeLeft[i] <= 0) continue;
            batch.setColor(1f, 1f, 1f, (float) lifeLeft[i] / GameSettings.DEBRIS_LIFE);
            batch.draw(textures[textureIndex[i]], debrisX[i] - GameSettings.DEBRIS_SIZE / 2f, debrisY[i] - GameSettings.DEBRIS_SIZE / 2f,
                GameSettings.DEBRIS_SIZE, GameSettings.DEBRIS_SIZE);
        }
        batch.setColor(Color.WHITE);
    }

    @Override
    public void dispose() {
        for (Texture texture : textures) texture.dispose();
    }
}
