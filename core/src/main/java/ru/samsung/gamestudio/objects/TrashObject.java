package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameSettings;

import java.util.Random;

public class TrashObject extends GameObject {

    // Этот кусок кода отвечает за отступ от краёв экрана и прочность мусора
    private static final int paddingHorizontal = 30;
    private int livesLeft;
    private boolean crashed;

    // Этот кусок кода отвечает за создание мусора в случайном месте сверху и задание скорости падения (у каждого уровня своя)
    public TrashObject(int width, int height, Texture texture, int velocity, World world) {
        super(
            texture,
            width / 2 + paddingHorizontal + (new Random()).nextInt((GameSettings.SCREEN_WIDTH - 2 * paddingHorizontal - width)),
            GameSettings.SCREEN_HEIGHT + height / 2,
            width,
            height,
            GameSettings.TRASH_BIT,
            world
        );
        body.setLinearVelocity(new Vector2(0, velocity));
        livesLeft = 1;
    }

    // Этот кусок кода отвечает за проверку, находится ли мусор в пределах экрана по нижней границе
    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    // Этот кусок кода отвечает за получение урона мусором и проверку его целостности
    @Override
    public void hit() {
        livesLeft -= 1;
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    // Этот кусок кода отвечает за мусор, врезавшийся в корабль: он разбивается, но очков и бонуса за него не дают
    @Override
    public void crash() {
        livesLeft -= 1;
        crashed = true;
    }

    public boolean isCrashed() {
        return crashed;
    }
}
