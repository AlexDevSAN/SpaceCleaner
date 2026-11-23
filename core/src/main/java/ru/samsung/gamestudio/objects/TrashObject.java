package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameSettings;

import java.util.Random;

public class TrashObject extends GameObject {

    // Этот кусок кода отвечает за отступ от краёв экрана при появлении мусора
    private static final int paddingHorizontal = 30;

    // Этот кусок кода отвечает за создание мусора в случайном месте сверху и задание скорости падения
    public TrashObject(int width, int height, String texturePath, World world) {
        super(
            texturePath,
            width / 2 + paddingHorizontal + (new Random()).nextInt((GameSettings.SCREEN_WIDTH - 2 * paddingHorizontal - width)),
            GameSettings.SCREEN_HEIGHT + height / 2,
            width,
            height,
            world
        );
        body.setLinearVelocity(new Vector2(0, GameSettings.TRASH_VELOCITY));
    }

    // Этот кусок кода отвечает за проверку, находится ли мусор в пределах экрана по нижней границе
    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }
}

