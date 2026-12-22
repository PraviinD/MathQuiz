package com.example.mathquizapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

public class options extends SessionActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requirePlayer()) return;
        setContentView(R.layout.activity_options);
        MathQuizApp app = (MathQuizApp) getApplication();
        TextView music = findViewById(R.id.sound);
        Runnable refresh = () -> music.setText("Music: " + (app.isMusicEnabled() ? "On" : "Off"));
        refresh.run();
        View.OnClickListener toggle = v -> {
            app.setMusicEnabled(!app.isMusicEnabled());
            refresh.run();
            Toast.makeText(this, app.isMusicEnabled() ? "Music on" : "Music off", Toast.LENGTH_SHORT).show();
        };
        music.setOnClickListener(toggle);
        findViewById(R.id.musicPanel).setOnClickListener(toggle);
        findViewById(R.id.backArrow).setOnClickListener(v -> finish());
    }
}
