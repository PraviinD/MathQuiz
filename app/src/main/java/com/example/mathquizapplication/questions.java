package com.example.mathquizapplication;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import java.util.Random;
import java.util.UUID;

public class questions extends SessionActivity {

    private QuizSession session;
    private String roundId;
    private long deadline, nextAcceptAt;
    private Toast feedbackToast;
    private CountDownTimer timer;
    private TextView score, progress, expression;
    private final Button[] answers = new Button[4];
    private boolean processing, navigated;
    private AlertDialog exitDialog;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        if (!requirePlayer()) return;

        setContentView(R.layout.activity_questions);

        score = findViewById(R.id.quizScore);
        progress = findViewById(R.id.quizProgress);
        expression = findViewById(R.id.quizExpression);

        int[] ids = {
                R.id.btnOne,
                R.id.btnTwo,
                R.id.btnThree,
                R.id.btnFour
        };

        for (int i = 0; i < ids.length; i++) {
            answers[i] = findViewById(ids[i]);
            final int choice = i;
            answers[i].setOnClickListener(v -> submit(choice));
        }

        Difficulty difficulty = Difficulty.parse(
                state == null
                        ? getIntent().getStringExtra("difficulty")
                        : state.getString("difficulty")
        );

        long seed = state == null
                ? new Random().nextLong()
                : state.getLong("seed");

        session = new QuizSession(difficulty, seed);

        roundId = state == null
                ? UUID.randomUUID().toString()
                : state.getString("id");

        if (roundId == null) {
            roundId = UUID.randomUUID().toString();
        }

        if (state != null) {
            session.restore(
                    state.getInt("position"),
                    state.getInt("correct"),
                    state.getInt("timeouts")
            );

            deadline = state.getLong("deadline");

        } else {
            deadline = nextDeadline();
        }

        if (!session.complete()) render();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (session == null) return;

        if (session.complete()) {
            finishRound();
        } else {
            startTimer();
        }
    }

    @Override
    protected void onPause() {
        stopTimer();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        stopTimer();

        if (exitDialog != null) {
            exitDialog.dismiss();
        }

        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {

        if (session != null) {
            out.putString("difficulty", session.difficulty.name());
            out.putLong("seed", session.seed);
            out.putInt("position", session.position());
            out.putInt("correct", session.correct());
            out.putInt("timeouts", session.timedOut());
            out.putString("id", roundId);
            out.putLong("deadline", deadline);
        }

        super.onSaveInstanceState(out);
    }

    private long nextDeadline() {
        return SystemClock.elapsedRealtime()
                + session.difficulty.secondsPerQuestion * 1000L;
    }

    private void render() {

        QuizSession.Question q = session.current();

        score.setText(
                "Your Score is " + session.correct()
                        + "/" + QuizSession.TOTAL
        );

        expression.setText(q.expression + " = ?");

        for (int i = 0; i < answers.length; i++) {
            answers[i].setText(
                    String.valueOf(q.options().get(i))
            );

            answers[i].setEnabled(true);
        }

        showTime(
                Math.max(
                        0,
                        deadline - SystemClock.elapsedRealtime()
                )
        );
    }

    private void showTime(long remaining) {

        progress.setText(
                session.difficulty.label
                        + " \u2022 Question "
                        + (session.position() + 1)
                        + "/" + QuizSession.TOTAL
                        + " \u2022 "
                        + ((remaining + 999) / 1000)
                        + "s"
        );
    }

    private void stopTimer() {

        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void startTimer() {

        stopTimer();

        long remaining =
                deadline - SystemClock.elapsedRealtime();

        if (remaining <= 0) {
            advance(-1);
            return;
        }

        showTime(remaining);

        timer = new CountDownTimer(remaining, 250) {

            @Override
            public void onTick(long millis) {
                showTime(
                        Math.max(
                                0,
                                deadline - SystemClock.elapsedRealtime()
                        )
                );
            }

            @Override
            public void onFinish() {
                advance(-1);
            }

        }.start();
    }

    private void submit(int choice) {

        if (session == null
                || session.complete()
                || processing
                || navigated
                || SystemClock.elapsedRealtime() < nextAcceptAt) {
            return;
        }

        advance(
                SystemClock.elapsedRealtime() >= deadline
                        ? -1
                        : choice
        );
    }

    private void advance(int choice) {

        if (session == null
                || session.complete()
                || processing
                || navigated
                || isFinishing()) {
            return;
        }

        processing = true;

        stopTimer();

        for (Button answer : answers) {
            answer.setEnabled(false);
        }

        int correctAnswer = session.current().answer;

        QuizSession.Outcome result = choice == -1
                ? session.timeout()
                : session.answer(choice);

        String feedback =
                result == QuizSession.Outcome.CORRECT
                        ? "Correct!"
                        : (result == QuizSession.Outcome.TIMEOUT
                        ? "Time's up! "
                        : "Incorrect. ")
                        + "Answer: " + correctAnswer;

        if (feedbackToast != null) {
            feedbackToast.cancel();
        }

        feedbackToast = Toast.makeText(
                this,
                feedback,
                Toast.LENGTH_SHORT
        );

        feedbackToast.show();

        if (session.complete()) {

            finishRound();

        } else {

            deadline = nextDeadline();

            nextAcceptAt =
                    SystemClock.elapsedRealtime() + 350;

            processing = false;

            render();
            startTimer();
        }
    }

    private void finishRound() {

        if (navigated) return;

        navigated = true;

        stopTimer();

        if (exitDialog != null) {
            exitDialog.dismiss();
        }

        for (Button answer : answers) {
            answer.setEnabled(false);
        }

        progress.setText("Saving your score...");

        ScoreStore scores = new ScoreStore(this, username);

        scores.record(roundId, session)
                .addOnCompleteListener(task -> {

                    if (isFinishing() || isDestroyed()) return;

                    boolean saved = task.isSuccessful();

                    if (!saved) {
                        android.util.Log.e(
                                "MathQuiz",
                                "Score saving failed",
                                task.getException()
                        );
                    }

                    Intent result =
                            new Intent(this, finalscore.class);

                    result.putExtra(
                            "difficulty",
                            session.difficulty.name()
                    );

                    result.putExtra("correct", session.correct());
                    result.putExtra("wrong", session.wrong());
                    result.putExtra("timeouts", session.timedOut());
                    result.putExtra("saved", saved);

                    startActivity(result);
                    finish();
                });
    }

    @Override
    public void onBackPressed() {

        if (session == null || session.complete()) {
            super.onBackPressed();
            return;
        }

        if (exitDialog != null && exitDialog.isShowing()) {
            return;
        }

        exitDialog = new AlertDialog.Builder(this)
                .setTitle("Leave quiz?")
                .setMessage(
                        "This unfinished round will not be saved. "
                                + "The timer continues while this message is open."
                )
                .setNegativeButton("Keep playing", null)
                .setPositiveButton("Leave", (d, w) -> {
                    stopTimer();
                    finish();
                })
                .show();
    }
}