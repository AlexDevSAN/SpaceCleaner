package ru.samsung.gamestudio.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import ru.samsung.gamestudio.ContactManager;
import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSession;
import ru.samsung.gamestudio.GameSettings;
import ru.samsung.gamestudio.GameState;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.ButtonView;
import ru.samsung.gamestudio.components.ImageView;
import ru.samsung.gamestudio.components.LiveView;
import ru.samsung.gamestudio.components.MovingBackgroundView;
import ru.samsung.gamestudio.components.ProgressBarView;
import ru.samsung.gamestudio.components.RecordsListView;
import ru.samsung.gamestudio.components.TextView;
import ru.samsung.gamestudio.managers.MemoryManager;
import ru.samsung.gamestudio.objects.BulletObject;
import ru.samsung.gamestudio.objects.ShipObject;
import ru.samsung.gamestudio.objects.TrashObject;

import java.util.ArrayList;
import java.util.Random;

public class GameScreen extends ScreenAdapter {

    // Этот кусок кода отвечает за основные объекты экрана игры, сессию и менеджер контактов
    MyGdxGame myGdxGame;
    GameSession gameSession;
    ShipObject shipObject;

    ArrayList<TrashObject> trashArray;
    ArrayList<BulletObject> bulletArray;

    ContactManager contactManager;

    // Этот кусок кода отвечает за выбор случайного вида мусора
    Random random;

    // Этот кусок кода отвечает за элементы интерфейса игрового экрана
    MovingBackgroundView backgroundView;
    MovingBackgroundView[] levelBackgrounds;
    ImageView topBlackoutView;
    LiveView liveView;
    TextView scoreTextView;
    ButtonView pauseButton;
    ProgressBarView levelProgressView;
    TextView levelTitleView;

    // Этот кусок кода отвечает за элементы интерфейса экрана паузы
    ImageView fullBlackoutView;
    TextView pauseTextView;
    ButtonView homeButton;
    ButtonView continueButton;

    // Этот кусок кода отвечает за элементы интерфейса экрана окончания игры и таблицы рекордов
    TextView recordsTextView;
    RecordsListView recordsListView;
    ButtonView homeButton2;

    // Этот кусок кода отвечает за окно «Уровень пройден»: заголовок, очки и кнопки
    TextView levelCompleteTextView;
    TextView levelScoreTextView;
    ButtonView mapButton;
    ButtonView nextLevelButton;
    ButtonView lastMapButton;

    public GameScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;

        trashArray = new ArrayList<>();
        bulletArray = new ArrayList<>();
        gameSession = new GameSession();
        random = new Random();

        contactManager = new ContactManager(myGdxGame.world);

        shipObject = new ShipObject(
            GameSettings.SCREEN_WIDTH / 2, 150,
            GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
            GameResources.SHIP_IMG_PATH,
            myGdxGame.world
        );

        // Этот кусок кода отвечает за фоны всех пяти уровней: загружаем их один раз, а в restartGame выбираем нужный
        levelBackgrounds = new MovingBackgroundView[GameSettings.LEVEL_COUNT];
        for (int i = 0; i < GameSettings.LEVEL_COUNT; i++) {
            levelBackgrounds[i] = new MovingBackgroundView(GameResources.LEVEL_BG_IMG_PATHS[i]);
        }
        backgroundView = levelBackgrounds[0];
        topBlackoutView = new ImageView(0, 1180, GameResources.BLACKOUT_TOP_IMG_PATH);
        liveView = new LiveView(305, 1215);
        scoreTextView = new TextView(myGdxGame.commonWhiteFont, 50, 1215);
        pauseButton = new ButtonView(605, 1200, 46, 54, GameResources.PAUSE_IMG_PATH);
        levelProgressView = new ProgressBarView(50, 1186, 620, 10, GameResources.PROGRESS_TRACK_IMG_PATH, GameResources.PROGRESS_FILL_IMG_PATH);
        levelTitleView = new TextView(myGdxGame.largeWhiteFont, 0, 820, "");

        fullBlackoutView = new ImageView(0, 0, GameResources.BLACKOUT_FULL_IMG_PATH);
        pauseTextView = new TextView(myGdxGame.largeWhiteFont, 0, 842, "Пауза");
        pauseTextView.setPosition((GameSettings.SCREEN_WIDTH - pauseTextView.getWidth()) / 2, 842);
        homeButton = new ButtonView(138, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "На карту");
        continueButton = new ButtonView(393, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Продолжить");

        recordsListView = new RecordsListView(myGdxGame.commonWhiteFont, 690);
        recordsTextView = new TextView(myGdxGame.largeWhiteFont, 0, 842, "Рекорды");
        recordsTextView.setPosition((GameSettings.SCREEN_WIDTH - recordsTextView.getWidth()) / 2, 842);
        homeButton2 = new ButtonView(
            280, 365,
            160, 70,
            myGdxGame.commonBlackFont,
            GameResources.BUTTON_SHORT_BG_IMG_PATH,
            "На карту"
        );

        levelCompleteTextView = new TextView(myGdxGame.largeWhiteFont, 0, 842, "");
        levelScoreTextView = new TextView(myGdxGame.commonWhiteFont, 0, 780, "");
        mapButton = new ButtonView(138, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "На карту");
        nextLevelButton = new ButtonView(393, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Дальше");
        lastMapButton = new ButtonView(260, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "На карту");
    }

    @Override
    public void show() {
        restartGame();
    }

    @Override
    public void render(float delta) {
        handleInput();

        // Этот кусок кода отвечает за обновление логики, счёта и проверку проигрыша в активном состоянии
        if (gameSession.state == GameState.PLAYING) {
            if (gameSession.shouldSpawnTrash()) {
                // Этот кусок кода отвечает за случайный вид мусора и скорость падения текущего уровня
                int type = random.nextInt(GameResources.TRASH_IMG_PATHS.length);
                TrashObject trashObject = new TrashObject(
                    GameSettings.TRASH_WIDTHS[type], GameSettings.TRASH_HEIGHTS[type],
                    GameResources.TRASH_IMG_PATHS[type],
                    GameSettings.LEVEL_TRASH_VELOCITY[myGdxGame.currentLevel],
                    myGdxGame.world
                );
                trashArray.add(trashObject);
            }

            if (shipObject.needToShoot()) {
                BulletObject laserBullet = new BulletObject(
                    shipObject.getX(), shipObject.getY() + shipObject.height / 2,
                    GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT,
                    GameResources.BULLET_IMG_PATH,
                    myGdxGame.world
                );
                bulletArray.add(laserBullet);
                if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.shootSound.play();
            }

            // Этот кусок кода отвечает за конец уровня: корабль разбит — проигрыш, минута прошла — уровень пройден
            if (!shipObject.isAlive()) {
                gameSession.endGame();
                recordsListView.setRecords(MemoryManager.loadRecordsTable());
            } else if (gameSession.isLevelComplete()) {
                finishLevel();
            }

            updateTrash();
            updateBullets();
            backgroundView.move();
            gameSession.updateScore();
            scoreTextView.setText("Очки: " + gameSession.getScore());
            liveView.setLeftLives(shipObject.getLiveLeft());
            levelProgressView.setProgress(gameSession.getLevelProgress());

            myGdxGame.stepWorld();
        }

        draw();
    }

    // Этот кусок кода отвечает за обработку нажатий во всех состояниях игры (игра, пауза, проигрыш, уровень пройден)
    private void handleInput() {
        if (Gdx.input.isTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            switch (gameSession.state) {
                case PLAYING:
                    if (pauseButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.pauseGame();
                    }
                    shipObject.move(myGdxGame.touch);
                    break;

                case PAUSED:
                    if (continueButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.resumeGame();
                    }
                    if (homeButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        myGdxGame.setScreen(myGdxGame.mapScreen);
                    }
                    break;

                case ENDED:
                    if (homeButton2.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        myGdxGame.setScreen(myGdxGame.mapScreen);
                    }
                    break;

                // Этот кусок кода отвечает за кнопки окна «Уровень пройден»: ждём нового нажатия, чтобы палец, которым водили корабль, не нажал кнопку случайно
                case LEVEL_COMPLETE:
                    if (Gdx.input.justTouched()) {
                        if (isLastLevel()) {
                            if (lastMapButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                                myGdxGame.setScreen(myGdxGame.mapScreen);
                            }
                        } else {
                            if (mapButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                                myGdxGame.setScreen(myGdxGame.mapScreen);
                            }
                            if (nextLevelButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                                myGdxGame.currentLevel += 1;
                                restartGame();
                            }
                        }
                    }
                    break;
            }
        }
    }

    // Этот кусок кода отвечает за удаление мусора, начисление очков за уничтожение и звук взрыва
    private void updateTrash() {
        for (int i = 0; i < trashArray.size(); i++) {
            boolean hasToBeDestroyed = !trashArray.get(i).isAlive() || !trashArray.get(i).isInFrame();

            if (!trashArray.get(i).isAlive()) {
                gameSession.destructionRegistration();
                if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.explosionSound.play(0.2f);
            }

            if (hasToBeDestroyed) {
                myGdxGame.world.destroyBody(trashArray.get(i).body);
                // Этот кусок кода отвечает за освобождение картинки мусора, иначе каждая сбитая мусорина остаётся в памяти
                trashArray.get(i).dispose();
                trashArray.remove(i--);
            }
        }
    }

    // Этот кусок кода отвечает за удаление пуль, попавших в цель или вылетевших за верхнюю границу
    private void updateBullets() {
        for (int i = 0; i < bulletArray.size(); i++) {
            if (bulletArray.get(i).hasToBeDestroyed()) {
                myGdxGame.world.destroyBody(bulletArray.get(i).body);
                bulletArray.get(i).dispose();
                bulletArray.remove(i--);
            }
        }
    }

    // Этот кусок кода отвечает за отрисовку игровых объектов, интерфейса, окна паузы, рекордов и окна «Уровень пройден»
    private void draw() {
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        myGdxGame.batch.begin();
        backgroundView.draw(myGdxGame.batch);
        for (TrashObject trash : trashArray) trash.draw(myGdxGame.batch);
        shipObject.draw(myGdxGame.batch);
        for (BulletObject bullet : bulletArray) bullet.draw(myGdxGame.batch);
        topBlackoutView.draw(myGdxGame.batch);
        scoreTextView.draw(myGdxGame.batch);
        liveView.draw(myGdxGame.batch);
        pauseButton.draw(myGdxGame.batch);
        levelProgressView.draw(myGdxGame.batch);

        // Этот кусок кода отвечает за название уровня, которое видно первые две секунды
        if (gameSession.state == GameState.PLAYING && gameSession.isLevelTitleVisible()) {
            levelTitleView.draw(myGdxGame.batch);
        }

        if (gameSession.state == GameState.PAUSED) {
            fullBlackoutView.draw(myGdxGame.batch);
            pauseTextView.draw(myGdxGame.batch);
            homeButton.draw(myGdxGame.batch);
            continueButton.draw(myGdxGame.batch);
        } else if (gameSession.state == GameState.ENDED) {
            fullBlackoutView.draw(myGdxGame.batch);
            recordsTextView.draw(myGdxGame.batch);
            recordsListView.draw(myGdxGame.batch);
            homeButton2.draw(myGdxGame.batch);
        } else if (gameSession.state == GameState.LEVEL_COMPLETE) {
            fullBlackoutView.draw(myGdxGame.batch);
            levelCompleteTextView.draw(myGdxGame.batch);
            levelScoreTextView.draw(myGdxGame.batch);
            if (isLastLevel()) {
                lastMapButton.draw(myGdxGame.batch);
            } else {
                mapButton.draw(myGdxGame.batch);
                nextLevelButton.draw(myGdxGame.batch);
            }
        }

        myGdxGame.batch.end();
    }

    // Этот кусок кода отвечает за сброс объектов игрового поля и запуск выбранного уровня
    private void restartGame() {
        for (int i = 0; i < trashArray.size(); i++) {
            myGdxGame.world.destroyBody(trashArray.get(i).body);
            trashArray.get(i).dispose();
            trashArray.remove(i--);
        }

        for (int i = 0; i < bulletArray.size(); i++) {
            myGdxGame.world.destroyBody(bulletArray.get(i).body);
            bulletArray.get(i).dispose();
            bulletArray.remove(i--);
        }

        if (shipObject != null) {
            myGdxGame.world.destroyBody(shipObject.body);
            shipObject.dispose();
        }

        shipObject = new ShipObject(
            GameSettings.SCREEN_WIDTH / 2, 150,
            GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
            GameResources.SHIP_IMG_PATH,
            myGdxGame.world
        );

        // Этот кусок кода отвечает за настройки выбранного уровня: фон, название по центру и частоту мусора
        int level = myGdxGame.currentLevel;
        backgroundView = levelBackgrounds[level];
        levelTitleView.setText("Уровень " + (level + 1) + ". " + GameSettings.LEVEL_NAMES[level]);
        levelTitleView.setPosition((GameSettings.SCREEN_WIDTH - levelTitleView.getWidth()) / 2, 820);
        levelProgressView.setProgress(0);

        gameSession.startGame(GameSettings.LEVEL_TRASH_COOL_DOWN[level]);
    }

    // Этот кусок кода отвечает за прохождение уровня: открываем следующую планету и готовим надписи окна
    private void finishLevel() {
        gameSession.completeLevel();

        int nextLevel = myGdxGame.currentLevel + 1;
        if (nextLevel < GameSettings.LEVEL_COUNT && nextLevel + 1 > MemoryManager.loadOpenedLevels()) {
            MemoryManager.saveOpenedLevels(nextLevel + 1);
        }

        if (isLastLevel()) {
            levelCompleteTextView.setText("Галактика очищена!");
        } else {
            levelCompleteTextView.setText("Уровень пройден!");
        }
        levelCompleteTextView.setPosition((GameSettings.SCREEN_WIDTH - levelCompleteTextView.getWidth()) / 2, 842);
        levelScoreTextView.setText("Очки: " + gameSession.getScore());
        levelScoreTextView.setPosition((GameSettings.SCREEN_WIDTH - levelScoreTextView.getWidth()) / 2, 780);
    }

    // Этот кусок кода отвечает за проверку, последний ли это уровень (пятая планета)
    private boolean isLastLevel() {
        return myGdxGame.currentLevel == GameSettings.LEVEL_COUNT - 1;
    }
}
