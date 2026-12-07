package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.TimeUtils;
import ru.samsung.gamestudio.BossAttack;
import ru.samsung.gamestudio.GameSettings;

public class BossObject extends GameObject {

    // Этот кусок кода отвечает за здоровье, скорость, атаку и перерыв между бросками босса
    private int hp;
    private int maxHp;
    private float velocity;
    private BossAttack attack;
    private long throwCoolDown;

    // Этот кусок кода отвечает за состояние босса: выезжает ли он ещё, куда едет, когда следующий бросок, мигает ли он сейчас и сколько уже было бросков (для атак по кругу)
    private boolean entering;
    private int direction;
    private long nextThrowTime;
    private boolean warning;
    private int attackCounter;

    // Этот кусок кода отвечает за создание босса над экраном: потом он сам выезжает вниз на своё место
    public BossObject(int level, Texture texture, World world) {
        super(texture, GameSettings.SCREEN_WIDTH / 2, GameSettings.BOSS_START_Y, GameSettings.BOSS_WIDTH, GameSettings.BOSS_HEIGHT, GameSettings.BOSS_BIT, world);
        // Этот кусок кода отвечает за вид тела: кинематическое тело едет с той скоростью, которую мы задали, и пули его не толкают
        body.setType(BodyDef.BodyType.KinematicBody);
        body.setLinearVelocity(0, -GameSettings.BOSS_ENTRY_VELOCITY);

        maxHp = GameSettings.BOSS_HP[level];
        hp = maxHp;
        velocity = GameSettings.BOSS_VELOCITY[level];
        attack = GameSettings.LEVEL_BOSS_ATTACK[level];
        throwCoolDown = GameSettings.BOSS_THROW_COOL_DOWN[level];
        entering = true;
        direction = 1;
    }

    // Этот кусок кода отвечает за движение: сначала босс выезжает сверху, потом ездит влево-вправо и разворачивается у краёв
    public void update(long playTime) {
        if (entering) {
            if (getY() > GameSettings.BOSS_Y) return;
            entering = false;
            setY(GameSettings.BOSS_Y);
            nextThrowTime = playTime + throwCoolDown;
        }
        if (getX() <= GameSettings.BOSS_WIDTH / 2) direction = 1;
        if (getX() >= GameSettings.SCREEN_WIDTH - GameSettings.BOSS_WIDTH / 2) direction = -1;
        body.setLinearVelocity(getCurrentVelocity() * direction, 0);
        warning = nextThrowTime - playTime <= GameSettings.BOSS_WARNING_TIME;
    }

    // Этот кусок кода отвечает за скорость: на половине здоровья босс злится и едет быстрее
    private float getCurrentVelocity() {
        if (isAngry()) return velocity * GameSettings.BOSS_ANGRY_SPEED_UP;
        return velocity;
    }

    // Этот кусок кода отвечает за проверку, пора ли бросать (как needToShoot у корабля, только время без пауз)
    public boolean needToThrow(long playTime) {
        if (entering || playTime < nextThrowTime) return false;
        long coolDown = throwCoolDown;
        if (isAngry()) coolDown = (long) (throwCoolDown * GameSettings.BOSS_ANGRY_COOL_DOWN);
        nextThrowTime = playTime + coolDown;
        return true;
    }

    // Этот кусок кода отвечает за атаку этого броска: у пятого босса атаки идут по кругу
    public BossAttack getNextAttack() {
        if (attack != BossAttack.ALL) return attack;
        attackCounter += 1;
        if (attackCounter % 4 == 1) return BossAttack.SINGLE;
        if (attackCounter % 4 == 2) return BossAttack.FAN;
        if (attackCounter % 4 == 3) return BossAttack.AIMED;
        return BossAttack.WALL;
    }

    // Этот кусок кода отвечает за вспышку перед броском: последние полсекунды босс мигает красным
    @Override
    public void draw(SpriteBatch batch) {
        if (warning && TimeUtils.millis() / 100 % 2 == 0) {
            batch.setColor(1f, 0.45f, 0.45f, 1f);
            super.draw(batch);
            batch.setColor(Color.WHITE);
        } else {
            super.draw(batch);
        }
    }

    // Этот кусок кода отвечает за попадание пули: минус одна единица здоровья
    @Override
    public void hit() {
        hp -= 1;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public boolean isEntering() {
        return entering;
    }

    public boolean isAngry() {
        return hp <= maxHp / 2;
    }

    // Этот кусок кода отвечает за оставшееся здоровье: его называет пришелец из пасхалки
    public int getHp() {
        return hp;
    }

    // Этот кусок кода отвечает за долю оставшегося здоровья от 0 до 1, она нужна красной полоске
    public float getHpProgress() {
        return (float) hp / maxHp;
    }
}
