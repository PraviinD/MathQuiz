package com.example.mathquizapplication;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatDelegate;

/** Keeps the original Music option functional without playing in the background. */
public final class MathQuizApp extends Application implements Application.ActivityLifecycleCallbacks {
    private SharedPreferences settings;
    private AudioManager audio;
    private MediaPlayer player;
    private int visibleActivities;
    private boolean hasFocus;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable delayedStop = () -> { if (visibleActivities == 0) stopMusic(); };
    private final AudioManager.OnAudioFocusChangeListener focusListener = change -> {
        if (change == AudioManager.AUDIOFOCUS_GAIN) {
            hasFocus = true;
            if (player != null && visibleActivities > 0 && isMusicEnabled()) {
                player.setVolume(0.22f, 0.22f);
                player.start();
            }
        } else if (change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
            if (player != null) player.setVolume(0.05f, 0.05f);
        } else if (change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            hasFocus = false;
            if (player != null && player.isPlaying()) player.pause();
        } else if (change == AudioManager.AUDIOFOCUS_LOSS) {
            stopMusic();
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        // The original artwork has a light background; preserve its readable light palette.
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        settings = getSharedPreferences("mathquiz_settings", Context.MODE_PRIVATE);
        audio = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        registerActivityLifecycleCallbacks(this);
    }
    boolean isMusicEnabled() { return settings.getBoolean("music", false); }
    void setMusicEnabled(boolean enabled) {
        settings.edit().putBoolean("music", enabled).apply();
        if (enabled && visibleActivities > 0) startMusic(); else stopMusic();
    }
    private void startMusic() {
        if (!isMusicEnabled() || player != null || audio == null) return;
        hasFocus = audio.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        if (!hasFocus) return;
        player = MediaPlayer.create(this, R.raw.quiz_music);
        if (player == null) { stopMusic(); return; }
        player.setLooping(true);
        player.setVolume(0.22f, 0.22f);
        player.start();
    }
    private void stopMusic() {
        if (player != null) { player.release(); player = null; }
        hasFocus = false;
        if (audio != null) audio.abandonAudioFocus(focusListener);
    }
    @Override public void onActivityStarted(Activity a) {
        visibleActivities++;
        handler.removeCallbacks(delayedStop);
        startMusic();
    }
    @Override public void onActivityStopped(Activity a) {
        visibleActivities = Math.max(0, visibleActivities - 1);
        if (visibleActivities == 0) handler.postDelayed(delayedStop, 350);
    }
    @Override public void onActivityCreated(Activity a, Bundle b) {}
    @Override public void onActivityResumed(Activity a) {}
    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
    @Override public void onActivityDestroyed(Activity a) {}
}
