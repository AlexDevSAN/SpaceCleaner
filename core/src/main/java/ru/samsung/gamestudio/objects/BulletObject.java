package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameSettings;

public class BulletObject extends GameObject {

    // Этот кусок кода отвечает за флаг попадания пули в цель
    public boolean wasHit;

    // Этот кусок кода отвечает за создание пули, задание её скорости и бита категории
    // velocityX - скорость вбок: у обычной пули 0, у крайних пуль тройного выстрела - влево или вправо
    public BulletObject(int x, int y, int width, int height, Texture texture, float velocityX, World world) {
        super(texture, x, y, width, height, GameSettings.BULLET_BIT, world);
        body.setLinearVelocity(new Vector2(velocityX, GameSettings.BULLET_VELOCITY));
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
