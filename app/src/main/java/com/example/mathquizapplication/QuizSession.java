package com.example.mathquizapplication;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** A deterministic, Android-independent ten-question round. */
public final class QuizSession {
    public static final int TOTAL = 10;
    public enum Outcome { CORRECT, INCORRECT, TIMEOUT }
    public static final class Question {
        public final String expression;
        public final int answer;
        private final List<Integer> options;
        Question(String expression, int answer, Random random) {
            this.expression = expression;
            this.answer = answer;
            List<Integer> choices = new ArrayList<>();
            choices.add(answer);
            while (choices.size() < 4) {
                int candidate = Math.max(0, answer + random.nextInt(19) - 9);
                if (!choices.contains(candidate)) choices.add(candidate);
            }
            Collections.shuffle(choices, random);
            options = Collections.unmodifiableList(choices);
        }
        public List<Integer> options() { return options; }
    }

    public final Difficulty difficulty;
    public final long seed;
    private final List<Question> questions = new ArrayList<>();
    private int position, correct, timedOut;

    public QuizSession(Difficulty difficulty, long seed) {
        this.difficulty = difficulty;
        this.seed = seed;
        Random random = new Random(seed);
        Set<String> used = new HashSet<>();
        // Mix all four operations, then fill the remaining six slots randomly.
        List<Integer> operations = new ArrayList<>();
        for (int i = 0; i < 4; i++) operations.add(i);
        while (operations.size() < TOTAL) operations.add(random.nextInt(4));
        Collections.shuffle(operations, random);
        for (int op : operations) {
            Question q;
            do { q = generate(op, difficulty, random); }
            while (!used.add(q.expression));
            questions.add(q);
        }
    }

    private static int between(Random r, int min, int max) {
        return min + r.nextInt(max - min + 1);
    }

    private static Question generate(int op, Difficulty d, Random r) {
        int bound = d == Difficulty.LOW ? 10 : d == Difficulty.MEDIUM ? 50 : 250;
        int factor = d == Difficulty.LOW ? 5 : d == Difficulty.MEDIUM ? 12 : 25;
        int a, b, answer;
        String symbol;
        switch (op) {
            case 0:
                a = between(r, 1, bound); b = between(r, 1, bound);
                answer = a + b; symbol = "+"; break;
            case 1:
                a = between(r, 1, bound); b = between(r, 0, a);
                answer = a - b; symbol = "−"; break;
            case 2:
                a = between(r, 1, factor); b = between(r, 1, factor);
                answer = a * b; symbol = "×"; break;
            default:
                b = between(r, 1, factor); answer = between(r, 1, factor);
                a = b * answer; symbol = "÷";
        }
        return new Question(a + " " + symbol + " " + b, answer, r);
    }

    public int position() { return position; }
    public int correct() { return correct; }
    public int timedOut() { return timedOut; }
    public boolean complete() { return position == TOTAL; }
    public Question current() {
        if (complete()) throw new IllegalStateException("Round already finished");
        return questions.get(position);
    }
    public Outcome answer(int optionIndex) {
        if (optionIndex < 0 || optionIndex >= 4) throw new IllegalArgumentException("Invalid option");
        boolean right = current().options().get(optionIndex) == current().answer;
        if (right) correct++;
        position++;
        return right ? Outcome.CORRECT : Outcome.INCORRECT;
    }
    public Outcome timeout() {
        current(); // Check that the round is still open.
        timedOut++;
        position++;
        return Outcome.TIMEOUT;
    }
    public int wrong() { return position - correct - timedOut; }

    /** Re-create the identical questions after Android recreates the activity. */
    public void restore(int position, int correct, int timedOut) {
        if (position < 0 || position > TOTAL || correct < 0 || timedOut < 0
                || correct > position || timedOut > position - correct)
            throw new IllegalArgumentException("Invalid quiz progress");
        this.position = position;
        this.correct = correct;
        this.timedOut = timedOut;
    }
}
