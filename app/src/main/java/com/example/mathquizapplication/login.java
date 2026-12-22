package com.example.mathquizapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class login extends AppCompatActivity {

    private EditText username, password;
    private CheckBox remember;
    private Button loginButton, registerButton;
    private AccountStore accounts;
    private FirebaseAuth auth;
    private boolean busy;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        accounts = new AccountStore(this);
        auth = accounts.getAuth();

        if (accounts.currentUser() != null) {
            openMenu();
            return;
        }

        setContentView(R.layout.activity_login);

        username = findViewById(R.id.txtPhone);
        password = findViewById(R.id.txtPassword);
        remember = findViewById(R.id.checkbox_remember);
        loginButton = findViewById(R.id.btnLogin);
        registerButton = findViewById(R.id.btnRegister);

        username.setText(
                getIntent().getStringExtra("registered_username")
        );

        loginButton.setOnClickListener(v -> submit());

        registerButton.setOnClickListener(v ->
                startActivityForResult(
                        new Intent(this, register.class), 1
                )
        );

        password.setOnEditorActionListener((v, action, event) -> {
            if (action ==
                    android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });
    }

    public void onCheckboxClicked(View view) {
        // Remember Me is applied after successful login.
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 &&
                resultCode == RESULT_OK &&
                data != null &&
                username != null) {

            username.setText(
                    data.getStringExtra("registered_username")
            );

            password.requestFocus();
        }
    }

    private void busy(boolean value) {
        busy = value;

        loginButton.setEnabled(!value);
        registerButton.setEnabled(!value);
        username.setEnabled(!value);
        password.setEnabled(!value);
        remember.setEnabled(!value);
    }

    private void submit() {

        if (busy) return;

        String email = username.getText().toString().trim();
        String secret = password.getText().toString();

        boolean valid = true;

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            username.setError("Enter a valid email address");
            valid = false;
        }

        if (secret.isEmpty()) {
            password.setError("Enter your password");
            valid = false;
        }

        if (!valid) return;

        final boolean rememberUser = remember.isChecked();

        busy(true);

        auth.signInWithEmailAndPassword(email, secret)
                .addOnCompleteListener(task -> {

                    if (isFinishing() || isDestroyed()) return;

                    if (!task.isSuccessful()) {
                        busy(false);
                        password.setText("");

                        Toast.makeText(
                                this,
                                "Login failed. Check your credentials and internet connection.",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    FirebaseUser user = auth.getCurrentUser();

                    if (user == null) {
                        busy(false);
                        return;
                    }

                    accounts.signIn(user.getUid(), rememberUser);

                    syncProfile(user);

                    busy(false);
                    password.setText("");

                    Toast.makeText(
                            this,
                            "Welcome, " +
                                    accounts.displayName(user.getUid()) + "!",
                            Toast.LENGTH_SHORT
                    ).show();

                    openMenu();
                });
    }

    private void syncProfile(FirebaseUser user) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        Map<String, Object> profile = new HashMap<>();

        profile.put("uid", user.getUid());
        profile.put("email", user.getEmail());
        profile.put("username", accounts.displayName(user.getUid()));
        profile.put("lastLogin", FieldValue.serverTimestamp());

        db.collection("users")
                .document(user.getUid())
                .set(profile, SetOptions.merge())
                .addOnFailureListener(error ->
                        android.util.Log.w(
                                "MathQuiz",
                                "Profile synchronization failed",
                                error
                        )
                );
    }

    private void openMenu() {

        Intent intent = new Intent(this, playOptions.class);

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}