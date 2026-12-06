package ru.samsung.gamestudio.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import ru.samsung.gamestudio.GameResources;

public class AudioManager {

    // Этот кусок кода отвечает за флаги включения звука/музыки и сами аудиоресурсы
    public boolean isSoundOn;
    public boolean isMusicOn;

    public Music backgroundMusic;
    public Sound shootSound;
    public Sound explosionSound;

    // Этот кусок кода отвечает за загрузку аудиофайлов и синхронизацию настроек из памяти
    public AudioManager() {
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal(GameResources.BACKGROUND_MUSIC_PATH));
        shootSound = Gdx.audio.newSound(Gdx.files.internal(GameResources.SHOOT_SOUND_PATH));
        explosionSound = Gdx.audio.newSound(Gdx.files.internal(GameResources.DESTROY_SOUND_PATH));

        backgroundMusic.setVolume(0.2f);
        backgroundMusic.setLooping(true);

        updateSoundFlag();
        updateMusicFlag();
    }

    // Этот кусок кода отвечает за чтение флага музыки из памяти и управление воспроизведением
    public void updateMusicFlag() {
        isMusicOn = MemoryManager.loadIsMusicOn();
        if (isMusicOn) backgroundMusic.play();
        else backgroundMusic.stop();
    }

    // Этот кусок кода отвечает за чтение флага звуков из памяти
    public void updateSoundFlag() {
        isSoundOn = MemoryManager.loadIsSoundOn();
    }

    // Этот кусок кода отвечает за освобождение музыки и звуков при выходе из игры
    public void dispose() {
        backgroundMusic.dispose();
        shootSound.dispose();
        explosionSound.dispose();
    }
}
