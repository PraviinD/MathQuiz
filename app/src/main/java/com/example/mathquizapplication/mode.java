package com.example.mathquizapplication;

import android.content.Intent;
import android.os.Bundle;

public class mode extends SessionActivity {
    private boolean starting;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requirePlayer()) return;
        setContentView(R.layout.activity_mode);
        findViewById(R.id.btnLow).setOnClickListener(v -> begin(Difficulty.LOW));
        findViewById(R.id.btnMedium).setOnClickListener(v -> begin(Difficulty.MEDIUM));
        findViewById(R.id.btnHigh).setOnClickListener(v -> begin(Difficulty.HIGH));
    }
    @Override protected void onResume() { super.onResume(); starting = false; }
    private void begin(Difficulty difficulty) {
        if (starting) return;
        starting = true;
        startActivity(new Intent(this, questions.class).putExtra("difficulty", difficulty.name()));
    }
}
