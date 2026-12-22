package com.example.mathquizapplication;

import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;

abstract class SessionActivity extends AppCompatActivity {
    protected AccountStore accounts;
    protected String username;

    protected boolean requirePlayer() {
        accounts = new AccountStore(this);
        username = accounts.currentUser();
        if (username == null) {
            openRoot(login.class);
            return false;
        }
        return true;
    }

    protected void openRoot(Class<?> destination) {
        Intent intent = new Intent(this, destination);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
