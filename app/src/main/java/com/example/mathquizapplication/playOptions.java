package com.example.mathquizapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AlertDialog;

import com.google.firebase.firestore.DocumentSnapshot;

import java.text.DateFormat;
import java.util.Date;

public class playOptions extends SessionActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!requirePlayer()) return;

        setContentView(R.layout.activity_play_options);

        findViewById(R.id.btnPlay).setOnClickListener(v ->
                startActivity(new Intent(this, mode.class))
        );

        findViewById(R.id.btnOptions).setOnClickListener(v ->
                startActivity(new Intent(this, options.class))
        );
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        if (username == null) return false;

        menu.add(0, 1, 0, "High scores");
        menu.add(0, 2, 1, "Game history");
        menu.add(0, 3, 2, "Sign out");

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (username == null) {
            return super.onOptionsItemSelected(item);
        }

        switch (item.getItemId()) {

            case 1:
                showHighScores();
                return true;

            case 2:
                showHistory();
                return true;

            case 3:
                new AlertDialog.Builder(this)
                        .setTitle("Sign out?")
                        .setMessage(
                                "Your saved scores and history will be kept in your account."
                        )
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Sign out", (d, w) -> {
                            accounts.signOut();
                            openRoot(login.class);
                        })
                        .show();

                return true;

            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private void showHighScores() {

        ScoreStore scores = new ScoreStore(this, username);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("High scores")
                .setMessage("Loading your high scores...")
                .setPositiveButton("Close", null)
                .show();

        Difficulty[] levels = Difficulty.values();

        String[] results = new String[levels.length];

        int[] completed = {0};

        for (int i = 0; i < levels.length; i++) {

            final int index = i;
            Difficulty difficulty = levels[i];

            scores.best(difficulty)
                    .addOnCompleteListener(task -> {

                        if (isFinishing() || isDestroyed()) return;

                        if (!task.isSuccessful() ||
                                task.getResult() == null) {

                            results[index] =
                                    difficulty.label + ": Unavailable";

                        } else {

                            int best = 0;
                            boolean hasScores = false;

                            for (DocumentSnapshot document :
                                    task.getResult().getDocuments()) {

                                Long value = document.getLong("correct");

                                if (value != null) {
                                    best = Math.max(best, value.intValue());
                                    hasScores = true;
                                }
                            }

                            results[index] = difficulty.label + ": "
                                    + (hasScores
                                    ? best + "/10"
                                    : "Not played yet");
                        }

                        completed[0]++;

                        if (completed[0] == levels.length &&
                                dialog.isShowing()) {

                            dialog.setMessage(
                                    String.join("\n", results)
                            );
                        }
                    });
        }
    }

    private void showHistory() {

        ScoreStore scores = new ScoreStore(this, username);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Game history")
                .setMessage("Loading your game history...")
                .setPositiveButton("Close", null)
                .show();

        scores.history()
                .addOnCompleteListener(task -> {

                    if (isFinishing() ||
                            isDestroyed() ||
                            !dialog.isShowing()) return;

                    if (!task.isSuccessful() ||
                            task.getResult() == null) {

                        dialog.setMessage(
                                "Unable to load game history."
                        );

                        return;
                    }

                    if (task.getResult().isEmpty()) {

                        dialog.setMessage(
                                "No completed quizzes yet."
                        );

                        return;
                    }

                    StringBuilder text = new StringBuilder();

                    DateFormat format =
                            DateFormat.getDateTimeInstance(
                                    DateFormat.MEDIUM,
                                    DateFormat.SHORT
                            );

                    for (DocumentSnapshot document :
                            task.getResult().getDocuments()) {

                        Difficulty difficulty = Difficulty.parse(
                                document.getString("difficulty")
                        );

                        Date date = document.getDate("date");

                        if (text.length() > 0) {
                            text.append("\n\n");
                        }

                        text.append(difficulty.label)
                                .append(" - ")
                                .append(number(document, "correct"))
                                .append("/10");

                        if (date != null) {
                            text.append("\n")
                                    .append(format.format(date));
                        }

                        text.append("\nIncorrect: ")
                                .append(number(document, "wrong"))
                                .append("  Timed out: ")
                                .append(number(document, "timeout"));
                    }

                    dialog.setMessage(text.toString());
                });
    }

    private int number(DocumentSnapshot document, String field) {

        Long value = document.getLong(field);

        return value == null ? 0 : value.intValue();
    }
}