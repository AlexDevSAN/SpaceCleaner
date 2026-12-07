package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.TimeUtils;
import ru.samsung.gamestudio.GameSettings;

public class ShipObject extends GameObject {

    // Этот кусок кода отвечает за время последнего выстрела, время последнего удара, время конца щита и количество жизней корабля
    long lastShotTime;
    long lastHitTime;
    long shieldEndTime;
    int livesLeft;

    // Этот кусок кода отвечает за создание корабля, установку бита категории и начальных жизней
    public ShipObject(int x, int y, int width, int height, Texture texture, World world) {
        super(texture, x, y, width, height, GameSettings.SHIP_BIT, world);
        body.setLinearDamping(10);
        livesLeft = GameSettings.MAX_LIVES;
    }

    // Этот кусок кода отвечает за возврат текущего количества оставшихся жизней корабля
    public int getLiveLeft() {
        return livesLeft;
    }

    // Этот кусок кода отвечает за ограничение перемещения корабля нижней половиной экрана и перенос по краям
    private void putInFrame() {
        if (getY() > (GameSettings.SCREEN_HEIGHT / 2f - height / 2f)) {
            setY(GameSettings.SCREEN_HEIGHT / 2 - height / 2);
        }
        if (getY() <= (height / 2f)) {
            setY(height / 2);
        }
        if (getX() < (-width / 2f)) {
            setX(GameSettings.SCREEN_WIDTH);
        }
        if (getX() > (GameSettings.SCREEN_WIDTH + width / 2f)) {
            setX(0);
        }
    }

    // Этот кусок кода отвечает за мигание после удара: пока корабль неуязвим, через каждые 0,1 с его не рисуем
    @Override
    public void draw(SpriteBatch batch) {
        putInFrame();
        if (isInvulnerable() && TimeUtils.millis() / 100 % 2 == 0) return;
        super.draw(batch);
    }

    // Этот кусок кода отвечает за перемещение корабля к точке касания с помощью физической силы
    public void move(Vector3 vector3) {
        body.applyForceToCenter(
            new Vector2(
                (vector3.x - getX()) * GameSettings.SHIP_FORCE_RATIO,
                (vector3.y - getY()) * GameSettings.SHIP_FORCE_RATIO
            ),
            true
        );
    }

    // Этот кусок кода отвечает за проверку, пора ли кораблю сделать следующий выстрел
    public boolean needToShoot() {
        if (TimeUtils.millis() - lastShotTime >= GameSettings.SHOOTING_COOL_DOWN) {
            lastShotTime = TimeUtils.millis();
            return true;
        }
        return false;
    }

    // Этот кусок кода отвечает за неуязвимость: прошло ли меньше полутора секунд после последнего удара
    public boolean isInvulnerable() {
        return TimeUtils.millis() - lastHitTime < GameSettings.SHIP_INVULNERABILITY_TIME;
    }

    // Этот кусок кода отвечает за щит из бонуса: SHIELD_TIME миллисекунд удары не отнимают жизни
    public void activateShield() {
        shieldEndTime = TimeUtils.millis() + GameSettings.SHIELD_TIME;
    }

    public boolean hasShield() {
        return TimeUtils.millis() < shieldEndTime;
    }

    // Этот кусок кода отвечает за паузу: щит и мигание после удара идут по обычным часам, поэтому после паузы
    // сдвигаем их время на длину паузы, и пауза их не съедает
    public void shiftTimers(long pauseLength) {
        shieldEndTime += pauseLength;
        lastHitTime += pauseLength;
    }

    // Этот кусок кода отвечает за лишнюю жизнь из бонуса или за спасённую Мусю, но не больше трёх
    public void addLife() {
        if (livesLeft < GameSettings.MAX_LIVES) livesLeft += 1;
    }

    // Этот кусок кода отвечает за уменьшение жизней при попадании и проверку, жив ли корабль (неуязвимый или со щитом удар не замечает)
    @Override
    public void hit() {
        if (isInvulnerable() || hasShield()) return;
        livesLeft -= 1;
        lastHitTime = TimeUtils.millis();
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }
}
