package com.example.mathquizapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class MainActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean routed;
    private final Runnable next = this::openNext;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        findViewById(R.id.logo).setOnClickListener(v -> openNext());
    }
    @Override protected void onResume() {
        super.onResume();
        handler.postDelayed(next, 900);
    }
    @Override protected void onPause() {
        handler.removeCallbacks(next);
        super.onPause();
    }
    private void openNext() {
        if (routed || isFinishing()) return;
        routed = true;
        Class<?> destination = new AccountStore(this).currentUser() == null
                ? login.class : playOptions.class;
        startActivity(new Intent(this, destination));
        finish();
    }
}
