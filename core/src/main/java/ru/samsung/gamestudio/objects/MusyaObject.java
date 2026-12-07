package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameSettings;

import java.util.Random;

public class MusyaObject extends GameObject {

    // Этот кусок кода отвечает за отступ от краёв экрана и за то, что случилось с Мусей: попала пуля или её поймал корабль
    private static final int paddingHorizontal = 30;
    private boolean shot;
    private boolean rescued;

    // Этот кусок кода отвечает за Мусю в случайном месте над экраном: она падает, как мусор, только медленнее
    public MusyaObject(Texture texture, World world) {
        super(
            texture,
            GameSettings.MUSYA_WIDTH / 2 + paddingHorizontal + (new Random()).nextInt(GameSettings.SCREEN_WIDTH - 2 * paddingHorizontal - GameSettings.MUSYA_WIDTH),
            GameSettings.SCREEN_HEIGHT + GameSettings.MUSYA_HEIGHT / 2,
            GameSettings.MUSYA_WIDTH,
            GameSettings.MUSYA_HEIGHT,
            GameSettings.MUSYA_BIT,
            world
        );
        // Этот кусок кода отвечает за датчик, как у бонуса: Муся сообщает о касании, но никого не толкает
        body.getFixtureList().first().setSensor(true);
        body.setLinearVelocity(new Vector2(0, GameSettings.MUSYA_VELOCITY));
    }

    // Этот кусок кода отвечает за попадание пули: в Мусю стрелять нельзя
    @Override
    public void hit() {
        shot = true;
    }

    // Этот кусок кода отвечает за касание корабля: Муся спасена
    public void rescue() {
        rescued = true;
    }

    public boolean wasShot() {
        return shot;
    }

    public boolean wasRescued() {
        return rescued;
    }

    // Этот кусок кода отвечает за проверку, что Муся ещё не упала за нижний край экрана
    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }
}
