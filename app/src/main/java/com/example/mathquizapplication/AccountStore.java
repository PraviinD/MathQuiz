package com.example.mathquizapplication;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

final class AccountStore {

    private static String activeUser;
    private final FirebaseAuth auth;
    private final SharedPreferences prefs;

    AccountStore(Context context) {
        auth = FirebaseAuth.getInstance();

        prefs = context.getApplicationContext()
                .getSharedPreferences(
                        "mathquiz_firebase_session",
                        Context.MODE_PRIVATE
                );
    }

    static String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    static boolean validUsername(String name) {
        return name.trim().matches("[A-Za-z0-9_.-]{3,24}");
    }

    FirebaseAuth getAuth() {
        return auth;
    }

    String currentUser() {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            activeUser = null;
            return null;
        }

        String uid = user.getUid();

        if (uid.equals(activeUser)) {
            return uid;
        }

        if (uid.equals(prefs.getString("remembered_user", null))) {
            activeUser = uid;
            return uid;
        }

        signOut();
        return null;
    }

    String displayName(String username) {
        FirebaseUser user = auth.getCurrentUser();

        if (user != null && user.getUid().equals(username)) {
            String name = user.getDisplayName();

            if (name != null && !name.isEmpty()) {
                return name;
            }

            if (user.getEmail() != null) {
                return user.getEmail();
            }
        }

        return "Player";
    }

    void signIn(String uid, boolean remember) {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null || !uid.equals(user.getUid())) {
            return;
        }

        activeUser = uid;

        SharedPreferences.Editor edit = prefs.edit()
                .remove("remembered_user");

        if (remember) {
            edit.putString("remembered_user", uid);
        }

        edit.apply();
    }

    void signOut() {
        activeUser = null;
        auth.signOut();

        prefs.edit()
                .remove("remembered_user")
                .apply();
    }
}