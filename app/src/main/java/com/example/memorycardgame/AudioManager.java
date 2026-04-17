package com.example.memorycardgame;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

public class AudioManager {
    private final Vibrator vibrator;
    private SoundPool soundPool;
    private int soundSuccess, soundError, soundClick;
    private boolean soundsLoaded = false;

    public AudioManager(Context context) {
        vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        
        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build();

        // Load system sounds as placeholders if raw resources aren't ready
        // In a real app, you'd put mp3 files in res/raw
        // For now, we use a simple click logic or placeholder
    }

    public void playSuccess() {
        vibrateSuccess();
        // soundPool.play(soundSuccess, 1, 1, 0, 0, 1);
    }

    public void playError() {
        vibrateError();
        // soundPool.play(soundError, 1, 1, 0, 0, 1);
    }

    public void playClick() {
        // soundPool.play(soundClick, 0.5f, 0.5f, 0, 0, 1);
    }

    public void vibrateSuccess() {
        if (vibrator == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(50);
        }
    }

    public void vibrateError() {
        if (vibrator == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            long[] pattern = {0, 50, 50, 50};
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
        } else {
            vibrator.vibrate(100);
        }
    }
}
