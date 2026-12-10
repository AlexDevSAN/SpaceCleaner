package ru.samsung.gamestudio.components;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.TimeUtils;
import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSettings;

public class InsanityScene {

    // Этот кусок кода отвечает за реплики пришельца и за то, сколько миллисекунд видна каждая; строку с числом заполняем в start()
    private final String[] lines = {
        "Стоп-стоп-стоп. Опять ты?",
        "Я тебе когда-нибудь говорил...\nчто такое безумие?",
        "Безумие - это делать одно и то же...\nснова... и снова...",
        "...и ждать, что что-то ИЗМЕНИТСЯ.",
        "",
        "Влево. Вправо. Пиу. Бабах.",
        "ВлевоВправоПиуБабах.",
        "Ты даже сейчас стреляешь.\nПиу-пиу-пиу. Одно и то же.",
        "Может, это не безумие.\nМожет, это... упрямство.",
        "Люблю упрямых. Держи.",
        "Теперь это не безумие. Это план."
    };
    private final long[] lineTimes = {2200, 2600, 3000, 2600, 3000, 1800, 1200, 3000, 3000, 2200, 2600};

    // Этот кусок кода отвечает за номера особых реплик: на какой пришелец смеётся и трясётся, на какой даёт награду гык
    private static final int LAUGH_LINE = 7;
    private static final int REWARD_LINE = 9;

    // Этот кусок кода отвечает за картинку пришельца, субтитры и состояние сцены
    private ImageView alienView;
    private TextView subtitleView;
    private int lineIndex;
    private long lineEndTime;
    private float alienY;
    private boolean leaving;
    private boolean finished;
    private int frame;

    public InsanityScene(BitmapFont font) {
        alienView = new ImageView(0, 0, GameSettings.ALIEN_SIZE, GameSettings.ALIEN_SIZE, GameResources.ALIEN_IMG_PATH);
        subtitleView = new TextView(font, 0, 0, "");
    }

    // Этот кусок кода отвечает за начало сцены: пришелец появляется над экраном, в пятую реплику подставляем, сколько попаданий не хватило
    public void start(int hitsLeft) {
        lines[4] = "Третий раз, амиго. Тот же босс.\nДо победы оставалось всего " + hitsLeft + ".";
        lineIndex = 0;
        lineEndTime = TimeUtils.millis() + lineTimes[0];
        alienY = GameSettings.ALIEN_START_Y;
        leaving = false;
        finished = false;
        frame = 0;
        showLine();
    }

    // Этот кусок кода отвечает за переход к следующей реплике (по времени или по нажатию); после последней пришелец улетает
    public void next() {
        if (leaving) return;
        lineIndex += 1;
        if (lineIndex >= lines.length) {
            leaving = true;
            return;
        }
        lineEndTime = TimeUtils.millis() + lineTimes[lineIndex];
        showLine();
    }

    // Этот кусок кода отвечает за субтитры по центру под пришельцем
    private void showLine() {
        subtitleView.setText(lines[lineIndex]);
        subtitleView.setPosition((GameSettings.SCREEN_WIDTH - subtitleView.getWidth()) / 2, GameSettings.ALIEN_TEXT_Y);
    }

    // Этот кусок кода отвечает за каждый кадр сцены: смена реплик, прилёт сверху, покачивание и улёт
    public void update() {
        frame += 1;
        if (!leaving && TimeUtils.millis() >= lineEndTime) next();
        if (leaving) {
            alienY += GameSettings.ALIEN_SPEED;
            if (alienY > GameSettings.ALIEN_START_Y) finished = true;
        } else if (alienY > GameSettings.ALIEN_Y) {
            alienY = Math.max(GameSettings.ALIEN_Y, alienY - GameSettings.ALIEN_SPEED);
        }
    }

    // Этот кусок кода отвечает за момент награды: реплика «Люблю упрямых. Держи.»
    public boolean isRewardTime() {
        return lineIndex >= REWARD_LINE;
    }

    public boolean isFinished() {
        return finished;
    }

    // Этот кусок кода отвечает за отрисовку: пришелец покачивается, на смешной реплике трясётся, субтитры видны, пока он не улетает
    public void draw(SpriteBatch batch) {
        float x = (GameSettings.SCREEN_WIDTH - GameSettings.ALIEN_SIZE) / 2f;
        if (lineIndex == LAUGH_LINE && !leaving) x += (frame % 4 < 2) ? -6 : 6;
        float y = alienY - GameSettings.ALIEN_SIZE / 2f + (float) Math.sin(frame / 15.0) * 8;
        alienView.setPosition(x, y);
        alienView.draw(batch);
        if (!leaving) subtitleView.draw(batch);
    }
}
