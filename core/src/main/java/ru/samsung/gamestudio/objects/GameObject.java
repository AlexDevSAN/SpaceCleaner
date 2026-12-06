package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameSettings;

public class GameObject {

    // Этот кусок кода отвечает за базовые параметры, бит категории и физическое тело объекта
    public short cBits;

    public int width;
    public int height;

    public Body body;
    Texture texture;

    GameObject(String texturePath, int x, int y, int width, int height, short cBits, World world) {
        this.width = width;
        this.height = height;
        this.cBits = cBits;

        texture = new Texture(texturePath);
        // Этот кусок кода отвечает за плавное сглаживание картинки при уменьшении, чтобы пластилин не рябил
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        body = createBody(x, y, world);
    }

    // Этот кусок кода отвечает за создание физического тела, коллайдера и привязку userData
    private Body createBody(float x, float y, World world) {
        BodyDef def = new BodyDef();

        def.type = BodyDef.BodyType.DynamicBody;
        def.fixedRotation = true;
        Body body = world.createBody(def);

        CircleShape circleShape = new CircleShape();
        circleShape.setRadius(Math.max(width, height) * GameSettings.SCALE / 2f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = circleShape;
        fixtureDef.density = 0.1f;
        fixtureDef.friction = 1f;
        fixtureDef.filter.categoryBits = cBits;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData(this);
        circleShape.dispose();

        body.setTransform(x * GameSettings.SCALE, y * GameSettings.SCALE, 0);
        return body;
    }

    // Этот кусок кода отвечает за перевод координат из метров Box2D в пиксели и обратно
    public int getX() {
        return (int) (body.getPosition().x / GameSettings.SCALE);
    }

    public int getY() {
        return (int) (body.getPosition().y / GameSettings.SCALE);
    }

    public void setX(int x) {
        body.setTransform(x * GameSettings.SCALE, body.getPosition().y, 0);
    }

    public void setY(int y) {
        body.setTransform(body.getPosition().x, y * GameSettings.SCALE, 0);
    }

    // Этот кусок кода отвечает за отрисовку текстуры по центру физического тела
    public void draw(SpriteBatch batch) {
        batch.draw(texture, getX() - (width / 2f), getY() - (height / 2f), width, height);
    }

    // Этот кусок кода отвечает за реакцию объекта на столкновение
    public void hit() {
    }

    // Этот кусок кода отвечает за удар о корабль: обычно это то же самое, что hit(), а мусор и снаряды босса переопределяют метод
    public void crash() {
        hit();
    }

    // Этот кусок кода отвечает за очистку текстуры из памяти
    public void dispose() {
        texture.dispose();
    }
}
