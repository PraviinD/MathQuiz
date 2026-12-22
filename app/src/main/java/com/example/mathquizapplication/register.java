package com.example.mathquizapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

public class register extends AppCompatActivity {

    private EditText username, email, password;
    private Button button;
    private boolean busy;
    private AccountStore accounts;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        accounts = new AccountStore(this);
        auth = accounts.getAuth();
        db = FirebaseFirestore.getInstance();

        username = findViewById(R.id.txtPhone);
        email = findViewById(R.id.txtEmail);
        password = findViewById(R.id.txtPassword);
        button = findViewById(R.id.btnRegister);

        button.setOnClickListener(v -> submit());

        password.setOnEditorActionListener((v, action, event) -> {
            if (action == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });
    }

    private void busy(boolean value) {
        busy = value;
        button.setEnabled(!value);
        username.setEnabled(!value);
        email.setEnabled(!value);
        password.setEnabled(!value);
    }

    private void submit() {

        if (busy) return;

        String name = username.getText().toString().trim();
        String address = email.getText().toString().trim();
        String secret = password.getText().toString();

        boolean valid = true;

        if (!AccountStore.validUsername(name)) {
            username.setError(
                    "Use 3-24 letters, numbers, dots, underscores or hyphens"
            );
            valid = false;
        }

        if (address.length() > 254 ||
                !Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
            email.setError("Enter a valid email address");
            valid = false;
        }

        if (secret.length() < 8 || secret.length() > 128) {
            password.setError("Use 8-128 characters");
            valid = false;
        }

        if (!valid) return;

        busy(true);

        auth.createUserWithEmailAndPassword(address, secret)
                .addOnCompleteListener(task -> {

                    if (!task.isSuccessful()) {
                        busy(false);

                        if (task.getException()
                                instanceof FirebaseAuthUserCollisionException) {
                            email.setError("Email already registered");
                        } else {
                            Toast.makeText(
                                    this,
                                    "Registration failed. Please try again.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                        return;
                    }

                    FirebaseUser user = auth.getCurrentUser();

                    if (user == null) {
                        busy(false);
                        Toast.makeText(
                                this,
                                "Account could not be initialized.",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    updateProfile(user, name, address);
                });
    }

    private void updateProfile(
            FirebaseUser user,
            String name,
            String address
    ) {

        UserProfileChangeRequest profile =
                new UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build();

        user.updateProfile(profile)
                .addOnCompleteListener(task -> {

                    if (!task.isSuccessful()) {
                        registrationIncomplete(address);
                        return;
                    }

                    saveUserProfile(user, name, address);
                });
    }

    private void saveUserProfile(
            FirebaseUser user,
            String name,
            String address
    ) {

        Map<String, Object> profile = new HashMap<>();

        profile.put("uid", user.getUid());
        profile.put("username", name);
        profile.put("email", address);
        profile.put("createdAt", FieldValue.serverTimestamp());

        db.collection("users")
                .document(user.getUid())
                .set(profile)
                .addOnCompleteListener(task -> {

                    if (!task.isSuccessful()) {
                        registrationIncomplete(address);
                        return;
                    }

                    accounts.signOut();
                    busy(false);
                    password.setText("");

                    Toast.makeText(
                            this,
                            "Account created. Please sign in.",
                            Toast.LENGTH_LONG
                    ).show();

                    setResult(
                            RESULT_OK,
                            new Intent().putExtra(
                                    "registered_username",
                                    address
                            )
                    );

                    finish();
                });
    }

    private void registrationIncomplete(String address) {

        accounts.signOut();
        busy(false);
        password.setText("");

        Toast.makeText(
                this,
                "Account created, but profile setup failed. Please sign in.",
                Toast.LENGTH_LONG
        ).show();

        setResult(
                RESULT_OK,
                new Intent().putExtra(
                        "registered_username",
                        address
                )
        );

        finish();
    }
}