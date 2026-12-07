package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.BonusType;
import ru.samsung.gamestudio.GameSettings;

public class BonusObject extends GameObject {

    // Этот кусок кода отвечает за вид бонуса и за то, поймал ли его корабль
    private BonusType type;
    private boolean collected;

    // Этот кусок кода отвечает за бонус, выпавший из мусора или снаряда босса в точке (x, y): он медленно падает вниз
    public BonusObject(int x, int y, BonusType type, Texture texture, World world) {
        super(texture, x, y, GameSettings.BONUS_SIZE, GameSettings.BONUS_SIZE, GameSettings.BONUS_BIT, world);
        // Этот кусок кода отвечает за датчик: бонус сообщает о касании, но никого не толкает и пули сквозь него пролетают
        body.getFixtureList().first().setSensor(true);
        body.setLinearVelocity(new Vector2(0, GameSettings.BONUS_VELOCITY));
        this.type = type;
        collected = false;
    }

    // Этот кусок кода отвечает за касание корабля: бонус пойман
    @Override
    public void hit() {
        collected = true;
    }

    public boolean isCollected() {
        return collected;
    }

    public BonusType getType() {
        return type;
    }

    // Этот кусок кода отвечает за проверку, что бонус ещё не упал за нижний край экрана
    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }
}
