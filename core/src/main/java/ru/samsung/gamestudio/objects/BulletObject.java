package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameSettings;

public class BulletObject extends GameObject {

    // Этот кусок кода отвечает за флаг попадания пули в цель
    public boolean wasHit;

    // Этот кусок кода отвечает за создание пули, задание её скорости и бита категории
    public BulletObject(int x, int y, int width, int height, String texturePath, World world) {
        super(texturePath, x, y, width, height, GameSettings.BULLET_BIT, world);
        body.setLinearVelocity(new Vector2(0, GameSettings.BULLET_VELOCITY));
        body.setBullet(true);
        wasHit = false;
    }

    // Этот кусок кода отвечает за проверку, должна ли пуля быть уничтожена при попадании или вылете за экран
    public boolean hasToBeDestroyed() {
        return wasHit || (getY() - height / 2 > GameSettings.SCREEN_HEIGHT);
    }

    // Этот кусок кода отвечает за фиксацию попадания пули
    @Override
    public void hit() {
        wasHit = true;
    }
}
