package com.example.mathquizapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.google.firebase.firestore.DocumentSnapshot;

public class finalscore extends SessionActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!requirePlayer()) return;

        setContentView(R.layout.activity_finalscore);

        Intent data = getIntent();

        Difficulty difficulty =
                Difficulty.parse(data.getStringExtra("difficulty"));

        int correct = data.getIntExtra("correct", 0);
        int wrong = data.getIntExtra("wrong", 0);
        int timeouts = data.getIntExtra("timeouts", 0);

        boolean saved = data.getBooleanExtra("saved", false);

        ScoreStore scores = new ScoreStore(this, username);

        TextView result = findViewById(R.id.finalScoreText);
        TextView detail = findViewById(R.id.finalScoreDetails);

        result.setText(
                "Your score is " + correct + "/10\n"
                        + difficulty.label + " \u2022 "
                        + correct * 10 + "%"
        );

        String summary =
                "Correct: " + correct
                        + "   Incorrect: " + wrong
                        + "\nTimed out: " + timeouts;

        String saveStatus = saved
                ? ""
                : "\nScore could not be saved";

        detail.setText(
                summary + "\nBest: Loading..." + saveStatus
        );

        scores.best(difficulty)
                .addOnCompleteListener(task -> {

                    if (isFinishing() || isDestroyed()) return;

                    if (!task.isSuccessful() ||
                            task.getResult() == null) {

                        detail.setText(
                                summary
                                        + "\nBest: Unavailable"
                                        + saveStatus
                        );

                        return;
                    }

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

                    String bestText = hasScores
                            ? best + "/10"
                            : "Not played yet";

                    detail.setText(
                            summary
                                    + "\nBest: " + bestText
                                    + saveStatus
                    );
                });

        findViewById(R.id.btnLow).setOnClickListener(v -> {

            Intent again = new Intent(this, questions.class)
                    .putExtra("difficulty", difficulty.name());

            startActivity(again);
            finish();
        });

        findViewById(R.id.btnMedium).setOnClickListener(v ->
                openRoot(playOptions.class)
        );
    }
}