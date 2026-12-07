package ru.samsung.gamestudio.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.TimeUtils;
import ru.samsung.gamestudio.BonusType;
import ru.samsung.gamestudio.BossAttack;
import ru.samsung.gamestudio.ContactManager;
import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSession;
import ru.samsung.gamestudio.GameSettings;
import ru.samsung.gamestudio.GameState;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.ButtonView;
import ru.samsung.gamestudio.components.DebrisView;
import ru.samsung.gamestudio.components.ImageView;
import ru.samsung.gamestudio.components.InsanityScene;
import ru.samsung.gamestudio.components.LiveView;
import ru.samsung.gamestudio.components.MovingBackgroundView;
import ru.samsung.gamestudio.components.ProgressBarView;
import ru.samsung.gamestudio.components.RecordsListView;
import ru.samsung.gamestudio.components.TextView;
import ru.samsung.gamestudio.managers.MemoryManager;
import ru.samsung.gamestudio.objects.BonusObject;
import ru.samsung.gamestudio.objects.BossObject;
import ru.samsung.gamestudio.objects.BossShotObject;
import ru.samsung.gamestudio.objects.BulletObject;
import ru.samsung.gamestudio.objects.GameObject;
import ru.samsung.gamestudio.objects.MusyaObject;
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

    // Этот кусок кода отвечает за случайности: вид мусора, Муся, бонусы, дырка в стене, снаряды пятого босса и тряска экрана
    Random random;

    // Этот кусок кода отвечает за картинки игровых объектов: каждую загружаем один раз, а объекты только рисуют её
    Texture shipTexture;
    Texture bulletTexture;
    Texture musyaTexture;
    Texture[] trashTextures;
    Texture[] bossTextures;
    Texture[] bossShotTextures;
    Texture[] bonusTextures;

    // Этот кусок кода отвечает за босса уровня, его снаряды и за то, идёт ли сейчас бой с боссом
    BossObject bossObject;
    ArrayList<BossShotObject> bossShotArray;
    boolean isBossPhase;
    boolean diedOnBoss;

    // Этот кусок кода отвечает за бонусы на поле и за время, до которого корабль стреляет тройными
    ArrayList<BonusObject> bonusArray;
    long tripleShotEndTime;

    // Этот кусок кода отвечает за Мусю (на поле она бывает только одна) и за всплывающую надпись с её временем
    MusyaObject musyaObject;
    TextView popupView;
    long popupEndTime;

    // Этот кусок кода отвечает за осколки взрывов, тряску экрана (до какого времени и с какой силой) и прошлое число жизней
    DebrisView debrisView;
    long shakeEndTime;
    int shakePower;
    int lastLives;

    // Этот кусок кода отвечает за время, когда после победы над боссом покажется окно «Уровень пройден» (0 - пока не победили)
    long finishTime;

    // Этот кусок кода отвечает за пасхалку с безумием: сцена, сколько раз подряд и какому боссу проиграли, сколько ему оставалось,
    // показана ли уже сцена в этот запуск игры и включён ли «безумный» красный корабль
    InsanityScene insanityScene;
    int bossLosses;
    int bossLossLevel;
    int lastBossHpLeft;
    boolean insanityShown;
    boolean madMode;

    // Этот кусок кода отвечает за элементы интерфейса игрового экрана
    MovingBackgroundView backgroundView;
    MovingBackgroundView[] levelBackgrounds;
    ImageView topBlackoutView;
    LiveView liveView;
    TextView scoreTextView;
    ButtonView pauseButton;
    ProgressBarView levelProgressView;
    TextView levelTitleView;
    ProgressBarView bossHpView;
    TextView bossTitleView;
    ImageView shieldView;

    // Этот кусок кода отвечает за элементы интерфейса экрана паузы
    ImageView fullBlackoutView;
    TextView pauseTextView;
    ButtonView homeButton;
    ButtonView continueButton;

    // Этот кусок кода отвечает за элементы интерфейса экрана окончания игры и таблицы рекордов
    TextView recordsTextView;
    RecordsListView recordsListView;
    ButtonView retryButton;
    ButtonView homeButton2;

    // Этот кусок кода отвечает за окно «Уровень пройден»: заголовок, очки и кнопки
    TextView levelCompleteTextView;
    TextView levelScoreTextView;
    ButtonView mapButton;
    ButtonView nextLevelButton;
    ButtonView lastMapButton;

    // Этот кусок кода отвечает за создание экрана: списки объектов, картинки, интерфейс и окна (корабль создаёт restartGame)
    public GameScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;

        trashArray = new ArrayList<>();
        bulletArray = new ArrayList<>();
        bossShotArray = new ArrayList<>();
        bonusArray = new ArrayList<>();
        gameSession = new GameSession();
        random = new Random();

        contactManager = new ContactManager(myGdxGame.world);

        loadTextures();
        createGameViews();
        createPauseViews();
        createRecordsViews();
        createLevelCompleteViews();

        // Этот кусок кода отвечает за пасхалку: -1 значит, что ни одному боссу ещё не проигрывали
        bossLossLevel = -1;
    }

    // Этот кусок кода отвечает за загрузку картинок игровых объектов: один раз при создании экрана, а не для каждой пули и мусорины
    private void loadTextures() {
        shipTexture = loadTexture(GameResources.SHIP_IMG_PATH);
        bulletTexture = loadTexture(GameResources.BULLET_IMG_PATH);
        musyaTexture = loadTexture(GameResources.MUSYA_IMG_PATH);
        trashTextures = loadTextureArray(GameResources.TRASH_IMG_PATHS);
        bossTextures = loadTextureArray(GameResources.BOSS_IMG_PATHS);
        bossShotTextures = loadTextureArray(GameResources.BOSS_SHOT_IMG_PATHS);
        bonusTextures = loadTextureArray(GameResources.BONUS_IMG_PATHS);
    }

    // Этот кусок кода отвечает за одну картинку с плавным сглаживанием при уменьшении, чтобы пластилин не рябил
    private Texture loadTexture(String path) {
        Texture texture = new Texture(path);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return texture;
    }

    // Этот кусок кода отвечает за массив картинок по массиву путей: виды мусора, боссы, их снаряды и бонусы
    private Texture[] loadTextureArray(String[] paths) {
        Texture[] textures = new Texture[paths.length];
        for (int i = 0; i < paths.length; i++) {
            textures[i] = loadTexture(paths[i]);
        }
        return textures;
    }

    // Этот кусок кода отвечает за фон, верхнюю полосу, счёт, жизни, полоски, надписи и эффекты игрового экрана
    private void createGameViews() {
        // Этот кусок кода отвечает за фоны всех пяти уровней: загружаем их один раз, а в setupLevel выбираем нужный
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
        // Этот кусок кода отвечает за красную полоску здоровья босса (на месте жёлтой) и его имя, пока он выезжает
        bossHpView = new ProgressBarView(50, 1184, 620, 14, GameResources.PROGRESS_TRACK_IMG_PATH, GameResources.BOSS_HP_FILL_IMG_PATH);
        bossTitleView = new TextView(myGdxGame.largeWhiteFont, 0, 820, "");
        // Этот кусок кода отвечает за пузырь щита: его рисуем вокруг корабля, пока щит действует
        shieldView = new ImageView(0, 0, GameSettings.SHIELD_SIZE, GameSettings.SHIELD_SIZE, GameResources.SHIELD_IMG_PATH);
        popupView = new TextView(myGdxGame.largeWhiteFont, 0, 0, "");
        debrisView = new DebrisView(GameResources.DEBRIS_IMG_PATHS);
        insanityScene = new InsanityScene(myGdxGame.commonWhiteFont);
    }

    // Этот кусок кода отвечает за окно паузы: затемнение, надпись и две кнопки
    private void createPauseViews() {
        fullBlackoutView = new ImageView(0, 0, GameResources.BLACKOUT_FULL_IMG_PATH);
        pauseTextView = new TextView(myGdxGame.largeWhiteFont, 0, 842, "");
        setCenteredText(pauseTextView, "Пауза", 842);
        homeButton = new ButtonView(138, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "На карту");
        continueButton = new ButtonView(393, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Продолжить");
    }

    // Этот кусок кода отвечает за окно после проигрыша: таблица рекордов и две кнопки
    private void createRecordsViews() {
        recordsListView = new RecordsListView(myGdxGame.commonWhiteFont, 690);
        recordsTextView = new TextView(myGdxGame.largeWhiteFont, 0, 842, "");
        setCenteredText(recordsTextView, "Рекорды", 842);
        retryButton = new ButtonView(280, 455, 160, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Ещё раз");
        homeButton2 = new ButtonView(
            280, 365,
            160, 70,
            myGdxGame.commonBlackFont,
            GameResources.BUTTON_SHORT_BG_IMG_PATH,
            "На карту"
        );
    }

    // Этот кусок кода отвечает за окно «Уровень пройден»: надписи и кнопки (на последней планете одна кнопка «На карту»)
    private void createLevelCompleteViews() {
        levelCompleteTextView = new TextView(myGdxGame.largeWhiteFont, 0, 842, "");
        levelScoreTextView = new TextView(myGdxGame.commonWhiteFont, 0, 780, "");
        mapButton = new ButtonView(138, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "На карту");
        nextLevelButton = new ButtonView(393, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Дальше");
        lastMapButton = new ButtonView(260, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "На карту");
    }

    // Этот кусок кода отвечает за надпись по центру экрана по горизонтали на высоте y
    private void setCenteredText(TextView textView, String text, int y) {
        textView.setText(text);
        textView.setPosition((GameSettings.SCREEN_WIDTH - textView.getWidth()) / 2, y);
    }

    @Override
    public void show() {
        restartGame(false);
    }

    // Этот кусок кода отвечает за уход с экрана: камера общая для всех экранов, поэтому возвращаем её на место, если шла тряска
    @Override
    public void hide() {
        shakeEndTime = 0;
        myGdxGame.camera.position.set(GameSettings.SCREEN_WIDTH / 2f, GameSettings.SCREEN_HEIGHT / 2f, 0);
        myGdxGame.camera.update();
    }

    // Этот кусок кода отвечает за освобождение картинок игровых объектов при выходе из игры: их загружал этот экран
    @Override
    public void dispose() {
        shipTexture.dispose();
        bulletTexture.dispose();
        musyaTexture.dispose();
        disposeTextures(trashTextures);
        disposeTextures(bossTextures);
        disposeTextures(bossShotTextures);
        disposeTextures(bonusTextures);
    }

    // Этот кусок кода отвечает за освобождение всех картинок из массива
    private void disposeTextures(Texture[] textures) {
        for (Texture texture : textures) texture.dispose();
    }

    @Override
    public void render(float delta) {
        handleInput();

        // Этот кусок кода отвечает за сцену с пришельцем: корабль летает и стреляет, а время игры стоит
        if (gameSession.state == GameState.INSANITY) {
            updateInsanity();
        }

        // Этот кусок кода отвечает за обновление логики, счёта и проверку проигрыша в активном состоянии
        if (gameSession.state == GameState.PLAYING) {
            updateLevel();
            shootIfReady();
            checkLoss();
            updateObjects();
            updateHud();
            checkShipHit();
            myGdxGame.stepWorld();
        }

        draw();
    }

    // Этот кусок кода отвечает за две части уровня: сначала минута мусора, потом бой с боссом
    private void updateLevel() {
        if (isBossPhase) {
            // пока босс жив, идёт бой; после победы ждём finishTime и показываем окно
            if (bossObject != null) {
                updateBoss();
            } else if (finishTime > 0 && TimeUtils.millis() >= finishTime) {
                finishLevel();
            }
        } else {
            if (gameSession.shouldSpawnTrash()) spawnTrash();
            if (gameSession.isBossTime()) startBoss();
            levelProgressView.setProgress(gameSession.getProgressToBoss());
        }
    }

    // Этот кусок кода отвечает за автоматическую стрельбу: прошла перезарядка, и корабль стреляет со звуком
    private void shootIfReady() {
        if (shipObject.needToShoot()) {
            shoot();
            if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.shootSound.play();
        }
    }

    // Этот кусок кода отвечает за проигрыш: если в этом же кадре уровень уже пройден, проверку пропускаем
    private void checkLoss() {
        if (gameSession.state == GameState.PLAYING && !shipObject.isAlive()) {
            gameSession.endGame();
            diedOnBoss = isBossPhase;
            if (bossObject != null) registerBossLoss();
            recordsListView.setRecords(MemoryManager.loadRecordsTable());
        }
    }

    // Этот кусок кода отвечает за все объекты поля в каждом кадре: мусор, пули, снаряды, бонусы, Муся, фон и осколки
    private void updateObjects() {
        updateTrash();
        updateBullets();
        updateBossShots();
        updateBonuses();
        updateMusya();
        backgroundView.move();
        debrisView.update();
    }

    // Этот кусок кода отвечает за счёт и сердечки в верхней полосе
    private void updateHud() {
        gameSession.updateScore();
        scoreTextView.setText("Очки: " + gameSession.getScore());
        liveView.setLeftLives(shipObject.getLiveLeft());
    }

    // Этот кусок кода отвечает за удар по кораблю: жизней стало меньше, чем в прошлом кадре, значит трясём экран
    private void checkShipHit() {
        if (shipObject.getLiveLeft() < lastLives) {
            shake(GameSettings.SHAKE_TIME, GameSettings.SHAKE_POWER);
        }
        lastLives = shipObject.getLiveLeft();
    }

    // Этот кусок кода отвечает за выстрел: обычно одна пуля, а с бонусом тройного выстрела ещё две, летящие чуть в стороны
    private void shoot() {
        addBullet(0, 0);
        if (TimeUtils.millis() < tripleShotEndTime) {
            addBullet(-GameSettings.TRIPLE_SHOT_OFFSET, -GameSettings.BULLET_VELOCITY * GameSettings.TRIPLE_SHOT_SPREAD);
            addBullet(GameSettings.TRIPLE_SHOT_OFFSET, GameSettings.BULLET_VELOCITY * GameSettings.TRIPLE_SHOT_SPREAD);
        }
    }

    // Этот кусок кода отвечает за одну пулю над кораблём: offsetX - сдвиг вбок от середины, velocityX - скорость вбок
    private void addBullet(int offsetX, float velocityX) {
        BulletObject laserBullet = new BulletObject(
            shipObject.getX() + offsetX, shipObject.getY() + shipObject.height / 2,
            GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT,
            bulletTexture,
            velocityX,
            myGdxGame.world
        );
        bulletArray.add(laserBullet);
    }

    // Этот кусок кода отвечает за выпадение бонуса: с шансом chance процентов на месте сбитого появляется случайный бонус
    private void dropBonus(int x, int y, int chance) {
        if (random.nextInt(100) >= chance) return;
        int type = random.nextInt(bonusTextures.length);
        bonusArray.add(new BonusObject(x, y, BonusType.values()[type], bonusTextures[type], myGdxGame.world));
    }

    // Этот кусок кода отвечает за бонусы: пойманный срабатывает и исчезает, упавший за экран просто исчезает
    private void updateBonuses() {
        for (int i = 0; i < bonusArray.size(); i++) {
            BonusObject bonus = bonusArray.get(i);
            if (bonus.isCollected()) {
                applyBonus(bonus.getType());
            }
            if (bonus.isCollected() || !bonus.isInFrame()) {
                destroyObject(bonus);
                bonusArray.remove(i--);
            }
        }
    }

    // Этот кусок кода отвечает за действие пойманного бонуса
    private void applyBonus(BonusType type) {
        switch (type) {
            case SHIELD:
                shipObject.activateShield();
                break;
            case TRIPLE_SHOT:
                // берём большее время: бонус не должен укоротить тройной выстрел-награду от пришельца
                tripleShotEndTime = Math.max(tripleShotEndTime, TimeUtils.millis() + GameSettings.TRIPLE_SHOT_TIME);
                break;
            case LIFE:
                shipObject.addLife();
                break;
        }
    }

    // Этот кусок кода отвечает за Мусю: поймал - спасена и жизнь, подстрелил - «Мяу!» и штраф, упала вниз - просто исчезла
    private void updateMusya() {
        if (musyaObject == null) return;
        if (musyaObject.wasRescued()) {
            shipObject.addLife();
            gameSession.addBonus(GameSettings.MUSYA_REWARD);
            showPopup("Муся спасена!", musyaObject.getX(), musyaObject.getY());
        } else if (musyaObject.wasShot()) {
            gameSession.addBonus(-GameSettings.MUSYA_PENALTY);
            showPopup("Мяу! -" + GameSettings.MUSYA_PENALTY, musyaObject.getX(), musyaObject.getY());
        } else if (musyaObject.isInFrame()) {
            return;
        }
        removeMusya();
    }

    // Этот кусок кода отвечает за удаление Муси с поля
    private void removeMusya() {
        destroyObject(musyaObject);
        musyaObject = null;
    }

    // Этот кусок кода отвечает за всплывающую надпись на полторы секунды; её держим внутри экрана и ниже полосы с очками
    private void showPopup(String text, int x, int y) {
        popupView.setText(text);
        float left = Math.max(10, Math.min(GameSettings.SCREEN_WIDTH - popupView.getWidth() - 10, x - popupView.getWidth() / 2));
        popupView.setPosition(left, Math.max(200, Math.min(1100, y)));
        popupEndTime = TimeUtils.millis() + GameSettings.POPUP_TIME;
    }

    // Этот кусок кода отвечает за случайный вид мусора и скорость падения текущего уровня
    private void spawnTrash() {
        // Этот кусок кода отвечает за Мусю: изредка вместо мусора прилетает она, но только одна за раз
        if (musyaObject == null && random.nextInt(100) < GameSettings.MUSYA_CHANCE) {
            musyaObject = new MusyaObject(musyaTexture, myGdxGame.world);
            return;
        }
        int type = random.nextInt(trashTextures.length);
        TrashObject trashObject = new TrashObject(
            GameSettings.TRASH_WIDTHS[type], GameSettings.TRASH_HEIGHTS[type],
            trashTextures[type],
            GameSettings.LEVEL_TRASH_VELOCITY[myGdxGame.currentLevel],
            myGdxGame.world
        );
        trashArray.add(trashObject);
    }

    // Этот кусок кода отвечает за начало боя: мусор больше не появляется; если до этого было три поражения подряд на этом боссе, сначала прилетает пришелец
    private void startBoss() {
        isBossPhase = true;
        if (bossLosses >= GameSettings.INSANITY_LOSSES && bossLossLevel == myGdxGame.currentLevel && !insanityShown) {
            burstTrash();
            gameSession.startScene();
            insanityScene.start(lastBossHpLeft);
        } else {
            createBoss();
        }
    }

    // Этот кусок кода отвечает за мусор, который ещё падал, когда прилетел пришелец: он рассыпается на крошки без очков,
    // иначе во время сцены он падал бы дальше и мог отнять жизнь
    private void burstTrash() {
        for (TrashObject trash : trashArray) {
            debrisView.burst(trash.getX(), trash.getY(), GameSettings.DEBRIS_FROM_TRASH);
            destroyObject(trash);
        }
        trashArray.clear();
    }

    // Этот кусок кода отвечает за босса этой планеты: он выезжает сверху, пока видно его имя, полоска здоровья полная
    private void createBoss() {
        int level = myGdxGame.currentLevel;
        bossObject = new BossObject(level, bossTextures[level], myGdxGame.world);
        setCenteredText(bossTitleView, "Босс: " + GameSettings.LEVEL_BOSS_NAMES[level], 820);
        bossHpView.setProgress(1);
    }

    // Этот кусок кода отвечает за сцену с пришельцем в каждом кадре: корабль стреляет, реплики идут, на «Держи» корабль становится
    // красным и стреляет тройными до конца попытки, а когда пришелец улетает, время игры идёт дальше и выезжает босс
    private void updateInsanity() {
        shootIfReady();
        updateBullets();
        // крошки летят и тают и во время сцены, например от мусора, рассыпанного перед ней
        debrisView.update();
        insanityScene.update();
        if (insanityScene.isRewardTime() && !madMode) {
            madMode = true;
            tripleShotEndTime = Long.MAX_VALUE;
        }
        if (insanityScene.isFinished()) {
            gameSession.endScene();
            insanityShown = true;
            bossLosses = 0;
            createBoss();
        }
        myGdxGame.stepWorld();
    }

    // Этот кусок кода отвечает за подсчёт поражений подряд на одном и том же боссе и за то, сколько ему оставалось до смерти
    private void registerBossLoss() {
        if (bossLossLevel == myGdxGame.currentLevel) {
            bossLosses += 1;
        } else {
            bossLossLevel = myGdxGame.currentLevel;
            bossLosses = 1;
        }
        lastBossHpLeft = bossObject.getHp();
    }

    // Этот кусок кода отвечает за бой с боссом в каждом кадре: движение, броски, полоска здоровья и победа
    private void updateBoss() {
        long playTime = gameSession.getPlayTime();
        bossObject.update(playTime);
        if (bossObject.needToThrow(playTime)) {
            throwBossShots(bossObject.getNextAttack());
        }
        bossHpView.setProgress(bossObject.getHpProgress());
        if (!bossObject.isAlive()) {
            defeatBoss();
        }
    }

    // Этот кусок кода отвечает за бросок: снаряды появляются чуть ниже босса и летят по правилу его атаки
    private void throwBossShots(BossAttack attack) {
        float speed = GameSettings.BOSS_SHOT_VELOCITY[myGdxGame.currentLevel];
        int x = bossObject.getX();
        int y = GameSettings.BOSS_Y - GameSettings.BOSS_WIDTH / 2 - GameSettings.BOSS_SHOT_SIZE / 2 - 5;

        switch (attack) {
            case SINGLE:
                addBossShot(x, y, 0, -speed);
                break;

            case FAN:
                addBossShot(x - GameSettings.FAN_OFFSET, y, -speed * GameSettings.FAN_SPREAD, -speed);
                addBossShot(x, y, 0, -speed);
                addBossShot(x + GameSettings.FAN_OFFSET, y, speed * GameSettings.FAN_SPREAD, -speed);
                break;

            case AIMED:
                Vector2 direction = new Vector2(shipObject.getX() - x, shipObject.getY() - y).nor().scl(speed);
                addBossShot(x, y, direction.x, direction.y);
                break;

            case WALL:
                // дырка - это два соседних пустых места, в неё помещается корабль
                int gap = random.nextInt(GameSettings.WALL_SLOTS - 1);
                for (int i = 0; i < GameSettings.WALL_SLOTS; i++) {
                    if (i == gap || i == gap + 1) continue;
                    addBossShot(GameSettings.WALL_FIRST_X + i * GameSettings.WALL_STEP, y, 0, -speed);
                }
                break;
        }
    }

    // Этот кусок кода отвечает за один снаряд: у каждого босса своя картинка, а пятый кидает вещи всех боссов вперемешку
    private void addBossShot(int x, int y, float velocityX, float velocityY) {
        int level = myGdxGame.currentLevel;
        Texture texture = bossShotTextures[level];
        if (level == GameSettings.LEVEL_COUNT - 1) {
            texture = bossShotTextures[random.nextInt(bossShotTextures.length)];
        }
        bossShotArray.add(new BossShotObject(x, y, texture, velocityX, velocityY, myGdxGame.world));
    }

    // Этот кусок кода отвечает за тряску экрана: time миллисекунд камера дрожит на power пикселей
    private void shake(long time, int power) {
        shakeEndTime = TimeUtils.millis() + time;
        shakePower = power;
    }

    // Этот кусок кода отвечает за победу над боссом: взрыв и тряска, убираем его и снаряды, даём награду, а через секунду будет окно «Уровень пройден»
    private void defeatBoss() {
        debrisView.burst(bossObject.getX(), bossObject.getY(), GameSettings.DEBRIS_FROM_BOSS);
        shake(GameSettings.BOSS_SHAKE_TIME, GameSettings.BOSS_SHAKE_POWER);
        destroyObject(bossObject);
        bossObject = null;
        clearBossShots();
        gameSession.addBonus(GameSettings.BOSS_BONUS);
        if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.explosionSound.play();
        finishTime = TimeUtils.millis() + GameSettings.VICTORY_DELAY;
        bossLosses = 0;
    }

    // Этот кусок кода отвечает за обработку нажатий во всех состояниях игры (игра, сцена с пришельцем, пауза, проигрыш, уровень пройден)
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

                // Этот кусок кода отвечает за сцену с пришельцем: корабль можно водить, а новое нажатие листает реплики
                case INSANITY:
                    shipObject.move(myGdxGame.touch);
                    if (Gdx.input.justTouched()) insanityScene.next();
                    break;

                case PAUSED:
                    handlePauseButtons();
                    break;

                // Этот кусок кода отвечает за кнопки окон проигрыша и «Уровень пройден»: ждём нового нажатия,
                // чтобы палец, которым водили корабль, не нажал кнопку случайно
                case ENDED:
                    if (Gdx.input.justTouched()) handleRecordsButtons();
                    break;

                case LEVEL_COMPLETE:
                    if (Gdx.input.justTouched()) handleLevelCompleteButtons();
                    break;
            }
        }
    }

    // Этот кусок кода отвечает за кнопки паузы: «Продолжить» и «На карту»
    private void handlePauseButtons() {
        if (continueButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
            resumeFromPause();
        }
        if (homeButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
            myGdxGame.setScreen(myGdxGame.mapScreen);
        }
    }

    // Этот кусок кода отвечает за выход из паузы: время игры сдвигает GameSession, а щит, мигание корабля, тройной выстрел
    // и ожидание окна победы идут по обычным часам, поэтому их сдвигаем здесь на ту же длину паузы
    private void resumeFromPause() {
        long pauseLength = gameSession.resumeGame();
        shipObject.shiftTimers(pauseLength);
        // тройной выстрел из пасхалки бесконечный (Long.MAX_VALUE): к нему ничего не прибавляем, иначе число переполнится
        if (tripleShotEndTime != Long.MAX_VALUE) tripleShotEndTime += pauseLength;
        // 0 значит, что победы ещё не было: такой finishTime не трогаем
        if (finishTime > 0) finishTime += pauseLength;
    }

    // Этот кусок кода отвечает за кнопки после проигрыша: «Ещё раз» после проигрыша на боссе начинает сразу с босса
    private void handleRecordsButtons() {
        if (retryButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
            restartGame(diedOnBoss);
        }
        if (homeButton2.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
            myGdxGame.setScreen(myGdxGame.mapScreen);
        }
    }

    // Этот кусок кода отвечает за кнопки окна «Уровень пройден»: на последней планете есть только «На карту»
    private void handleLevelCompleteButtons() {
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
                restartGame(false);
            }
        }
    }

    // Этот кусок кода отвечает за удаление мусора, начисление очков за уничтожение и звук взрыва
    private void updateTrash() {
        for (int i = 0; i < trashArray.size(); i++) {
            TrashObject trash = trashArray.get(i);
            boolean hasToBeDestroyed = !trash.isAlive() || !trash.isInFrame();

            if (!trash.isAlive()) {
                // очки и бонус только за мусор, сбитый пулей; врезавшийся в корабль просто разлетается на осколки
                if (!trash.isCrashed()) {
                    gameSession.destructionRegistration();
                    dropBonus(trash.getX(), trash.getY(), GameSettings.BONUS_CHANCE_FROM_TRASH);
                }
                if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.explosionSound.play(0.2f);
                debrisView.burst(trash.getX(), trash.getY(), GameSettings.DEBRIS_FROM_TRASH);
            }

            if (hasToBeDestroyed) {
                destroyObject(trash);
                trashArray.remove(i--);
            }
        }
    }

    // Этот кусок кода отвечает за удаление пуль, попавших в цель или вылетевших за верхнюю границу
    private void updateBullets() {
        for (int i = 0; i < bulletArray.size(); i++) {
            if (bulletArray.get(i).hasToBeDestroyed()) {
                destroyObject(bulletArray.get(i));
                bulletArray.remove(i--);
            }
        }
    }

    // Этот кусок кода отвечает за удаление снарядов босса: сбитых пулей, ударившихся о корабль или улетевших за экран
    private void updateBossShots() {
        for (int i = 0; i < bossShotArray.size(); i++) {
            BossShotObject bossShot = bossShotArray.get(i);
            if (!bossShot.isAlive()) {
                if (!bossShot.isCrashed()) {
                    dropBonus(bossShot.getX(), bossShot.getY(), GameSettings.BONUS_CHANCE_FROM_BOSS_SHOT);
                }
                debrisView.burst(bossShot.getX(), bossShot.getY(), GameSettings.DEBRIS_FROM_SHOT);
            }
            if (!bossShot.isAlive() || !bossShot.isInFrame()) {
                destroyObject(bossShot);
                bossShotArray.remove(i--);
            }
        }
    }

    // Этот кусок кода отвечает за удаление всех снарядов босса сразу: после победы и при новом запуске уровня
    private void clearBossShots() {
        for (BossShotObject bossShot : bossShotArray) destroyObject(bossShot);
        bossShotArray.clear();
    }

    // Этот кусок кода отвечает за удаление объекта из физического мира; картинку не освобождаем, она общая для всех таких объектов
    private void destroyObject(GameObject object) {
        myGdxGame.world.destroyBody(object.body);
    }

    // Этот кусок кода отвечает за отрисовку игровых объектов, интерфейса, окна паузы, рекордов и окна «Уровень пройден»
    private void draw() {
        updateCamera();
        ScreenUtils.clear(Color.CLEAR);

        myGdxGame.batch.begin();
        drawGameObjects();
        drawHud();
        drawWindows();
        myGdxGame.batch.end();
    }

    // Этот кусок кода отвечает за тряску: пока она идёт, камера каждый кадр сдвигается в случайную сторону, потом встаёт на место
    private void updateCamera() {
        if (TimeUtils.millis() < shakeEndTime) {
            myGdxGame.camera.position.set(
                GameSettings.SCREEN_WIDTH / 2f + random.nextInt(2 * shakePower + 1) - shakePower,
                GameSettings.SCREEN_HEIGHT / 2f + random.nextInt(2 * shakePower + 1) - shakePower,
                0
            );
        } else {
            myGdxGame.camera.position.set(GameSettings.SCREEN_WIDTH / 2f, GameSettings.SCREEN_HEIGHT / 2f, 0);
        }
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
    }

    // Этот кусок кода отвечает за поле: фон, мусор, снаряды, бонусы, Муся, босс, корабль со щитом, пули, осколки и сцена с пришельцем
    private void drawGameObjects() {
        backgroundView.draw(myGdxGame.batch);
        for (TrashObject trash : trashArray) trash.draw(myGdxGame.batch);
        for (BossShotObject bossShot : bossShotArray) bossShot.draw(myGdxGame.batch);
        for (BonusObject bonus : bonusArray) bonus.draw(myGdxGame.batch);
        if (musyaObject != null) musyaObject.draw(myGdxGame.batch);
        if (bossObject != null) bossObject.draw(myGdxGame.batch);
        // Этот кусок кода отвечает за «безумный» корабль после пасхалки: рисуем его красноватым
        if (madMode) myGdxGame.batch.setColor(1f, 0.55f, 0.55f, 1f);
        shipObject.draw(myGdxGame.batch);
        myGdxGame.batch.setColor(Color.WHITE);
        // Этот кусок кода отвечает за пузырь щита: его центр ставим в центр корабля
        if (shipObject.hasShield()) {
            shieldView.setPosition(shipObject.getX() - GameSettings.SHIELD_SIZE / 2, shipObject.getY() - GameSettings.SHIELD_SIZE / 2);
            shieldView.draw(myGdxGame.batch);
        }
        for (BulletObject bullet : bulletArray) bullet.draw(myGdxGame.batch);
        debrisView.draw(myGdxGame.batch);
        if (gameSession.state == GameState.INSANITY) insanityScene.draw(myGdxGame.batch);
    }

    // Этот кусок кода отвечает за верхнюю полосу и надписи поверх поля: счёт, жизни, пауза, полоски, названия и всплывающая надпись
    private void drawHud() {
        topBlackoutView.draw(myGdxGame.batch);
        scoreTextView.draw(myGdxGame.batch);
        liveView.draw(myGdxGame.batch);
        // во время сцены с пришельцем пауза не работает, поэтому кнопку паузы прячем
        if (gameSession.state != GameState.INSANITY) pauseButton.draw(myGdxGame.batch);
        if (isBossPhase) {
            // красную полоску показываем, только пока босс на экране (её нет во время сцены с пришельцем и после победы)
            if (bossObject != null) bossHpView.draw(myGdxGame.batch);
        } else {
            levelProgressView.draw(myGdxGame.batch);
        }

        // Этот кусок кода отвечает за надписи в начале: название уровня первые две секунды и имя босса, пока он выезжает
        if (gameSession.state == GameState.PLAYING) {
            if (!isBossPhase && gameSession.isLevelTitleVisible()) {
                levelTitleView.draw(myGdxGame.batch);
            }
            if (bossObject != null && bossObject.isEntering()) {
                bossTitleView.draw(myGdxGame.batch);
            }
        }
        if (TimeUtils.millis() < popupEndTime) {
            popupView.draw(myGdxGame.batch);
        }
    }

    // Этот кусок кода отвечает за окна поверх игры: пауза, рекорды после проигрыша и «Уровень пройден»
    private void drawWindows() {
        if (gameSession.state == GameState.PAUSED) {
            fullBlackoutView.draw(myGdxGame.batch);
            pauseTextView.draw(myGdxGame.batch);
            homeButton.draw(myGdxGame.batch);
            continueButton.draw(myGdxGame.batch);
        } else if (gameSession.state == GameState.ENDED) {
            fullBlackoutView.draw(myGdxGame.batch);
            recordsTextView.draw(myGdxGame.batch);
            recordsListView.draw(myGdxGame.batch);
            retryButton.draw(myGdxGame.batch);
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
    }

    // Этот кусок кода отвечает за сброс объектов игрового поля и запуск выбранного уровня; fromBoss - начать сразу с босса
    private void restartGame(boolean fromBoss) {
        clearField();
        createShip();
        setupLevel();

        gameSession.startGame(GameSettings.LEVEL_TRASH_COOL_DOWN[myGdxGame.currentLevel]);
        // счёт показываем сразу: во время сцены с пришельцем он не обновляется
        scoreTextView.setText("Очки: " + gameSession.getScore());
        if (fromBoss) {
            startBoss();
        }
    }

    // Этот кусок кода отвечает за очистку поля: убираем мусор, пули, босса со снарядами, бонусы и Мусю, гасим эффекты и таймеры
    private void clearField() {
        for (TrashObject trash : trashArray) destroyObject(trash);
        trashArray.clear();
        for (BulletObject bullet : bulletArray) destroyObject(bullet);
        bulletArray.clear();

        clearBossShots();
        if (bossObject != null) {
            destroyObject(bossObject);
            bossObject = null;
        }

        // Этот кусок кода отвечает за сброс бонусов: убираем упавшие бонусы, тройной выстрел кончается
        for (BonusObject bonus : bonusArray) destroyObject(bonus);
        bonusArray.clear();
        tripleShotEndTime = 0;
        if (musyaObject != null) removeMusya();
        popupEndTime = 0;
        debrisView.clear();
        shakeEndTime = 0;
        finishTime = 0;
        madMode = false;
    }

    // Этот кусок кода отвечает за новый корабль внизу по центру: старый убираем, жизни снова полные
    private void createShip() {
        if (shipObject != null) {
            destroyObject(shipObject);
        }
        shipObject = new ShipObject(
            GameSettings.SCREEN_WIDTH / 2, 150,
            GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
            shipTexture,
            myGdxGame.world
        );
        lastLives = shipObject.getLiveLeft();
        liveView.setLeftLives(shipObject.getLiveLeft());
    }

    // Этот кусок кода отвечает за настройки выбранного уровня: фон, название по центру и пустая полоска до босса
    private void setupLevel() {
        int level = myGdxGame.currentLevel;
        backgroundView = levelBackgrounds[level];
        setCenteredText(levelTitleView, "Уровень " + (level + 1) + ". " + GameSettings.LEVEL_NAMES[level], 820);
        levelProgressView.setProgress(0);
        isBossPhase = false;
        diedOnBoss = false;
    }

    // Этот кусок кода отвечает за прохождение уровня: открываем следующую планету и готовим надписи окна
    private void finishLevel() {
        gameSession.completeLevel();

        int nextLevel = myGdxGame.currentLevel + 1;
        if (nextLevel < GameSettings.LEVEL_COUNT && nextLevel + 1 > MemoryManager.loadOpenedLevels()) {
            MemoryManager.saveOpenedLevels(nextLevel + 1);
        }

        if (isLastLevel()) {
            setCenteredText(levelCompleteTextView, "Галактика очищена!", 842);
        } else {
            setCenteredText(levelCompleteTextView, "Уровень пройден!", 842);
        }
        setCenteredText(levelScoreTextView, "Очки: " + gameSession.getScore(), 780);
    }

    // Этот кусок кода отвечает за проверку, последний ли это уровень (пятая планета)
    private boolean isLastLevel() {
        return myGdxGame.currentLevel == GameSettings.LEVEL_COUNT - 1;
    }
}
