package ru.samsung.gamestudio.components;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

public class View implements Disposable {

    // Этот кусок кода отвечает за координаты и размеры UI-элемента
    protected float x;
    float y;

    float width;
    float height;

    public View(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public View(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    // Этот кусок кода отвечает за проверку попадания нажатия в область элемента
    public boolean isHit(float tx, float ty) {
        return (tx >= x && tx <= x + width && ty >= y && ty <= y + height);
    }

    // Этот кусок кода отвечает за перенос элемента на новое место и за его ширину, чтобы ставить надписи по центру
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float getWidth() {
        return width;
    }

    public void draw(SpriteBatch batch) {
    }

    @Override
    public void dispose() {
    }
}
