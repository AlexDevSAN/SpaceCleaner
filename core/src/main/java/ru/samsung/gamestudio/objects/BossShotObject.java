package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameSettings;

public class BossShotObject extends GameObject {

    // Этот кусок кода отвечает за прочность снаряда (одной пули хватает, чтобы его сбить) и за то, разбился ли он о корабль
    private int livesLeft;
    private boolean crashed;

    // Этот кусок кода отвечает за снаряд босса: летит из точки (x, y) с заданной скоростью, а для столкновений считается мусором
    public BossShotObject(int x, int y, Texture texture, float velocityX, float velocityY, World world) {
        super(texture, x, y, GameSettings.BOSS_SHOT_SIZE, GameSettings.BOSS_SHOT_SIZE, GameSettings.TRASH_BIT, world);
        body.setLinearVelocity(new Vector2(velocityX, velocityY));
        livesLeft = 1;
    }

    // Этот кусок кода отвечает за проверку, что снаряд ещё на экране: он может улететь вниз или в сторону
    public boolean isInFrame() {
        return getY() + height / 2 > 0
            && getX() + width / 2 > 0
            && getX() - width / 2 < GameSettings.SCREEN_WIDTH;
    }

    // Этот кусок кода отвечает за попадание пули: снаряд разрушается
    @Override
    public void hit() {
        livesLeft -= 1;
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    // Этот кусок кода отвечает за снаряд, попавший в корабль: он разрушается, но бонус из него не выпадает
    @Override
    public void crash() {
        livesLeft -= 1;
        crashed = true;
    }

    public boolean isCrashed() {
        return crashed;
    }
}
