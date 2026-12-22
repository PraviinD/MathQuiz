package com.example.mathquizapplication;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Standalone Java checks; run without Android SDK or Gradle. */
public final class MathQuizCoreChecks {
    private static int assertions;
    private static void check(boolean value, String message) {
        assertions++;
        if (!value) throw new AssertionError(message);
    }
    private static void verifyQuestion(QuizSession.Question q) {
        String[] parts = q.expression.split(" ");
        int a = Integer.parseInt(parts[0]), b = Integer.parseInt(parts[2]);
        int expected;
        switch (parts[1]) {
            case "+": expected = a + b; break;
            case "−": expected = a - b; check(a >= b, "nonnegative subtraction"); break;
            case "×": expected = a * b; break;
            case "÷": check(b > 0 && a % b == 0, "division must be exact"); expected = a / b; break;
            default: throw new AssertionError("Invalid operation");
        }
        check(expected == q.answer, "math result");
        List<Integer> options = q.options();
        check(options.size() == 4 && new HashSet<>(options).size() == 4, "four distinct options");
        check(options.contains(expected), "correct choice is present");
        check(options.stream().allMatch(n -> n >= 0), "nonnegative options");
    }
    public static void run() throws Exception {
        for (Difficulty difficulty : Difficulty.values()) {
            for (int seed = 0; seed < 1000; seed++) {
                QuizSession quiz = new QuizSession(difficulty, seed);
                Set<String> expressions = new HashSet<>();
                Set<String> operations = new HashSet<>();
                for (int i = 0; i < QuizSession.TOTAL; i++) {
                    QuizSession.Question q = quiz.current();
                    verifyQuestion(q);
                    check(expressions.add(q.expression), "no repeated question");
                    operations.add(q.expression.split(" ")[1]);
                    int index = q.options().indexOf(q.answer);
                    if (i % 3 == 0) {
                        check(quiz.answer(index) == QuizSession.Outcome.CORRECT, "correct answer");
                    } else if (i % 3 == 1) {
                        check(quiz.answer((index + 1) % 4) == QuizSession.Outcome.INCORRECT, "wrong answer");
                    } else {
                        check(quiz.timeout() == QuizSession.Outcome.TIMEOUT, "timeout");
                    }
                    if (i == 4) {
                        QuizSession restored = new QuizSession(difficulty, seed);
                        restored.restore(quiz.position(), quiz.correct(), quiz.timedOut());
                        check(restored.current().expression.equals(quiz.current().expression), "restore expression");
                        check(restored.current().options().equals(quiz.current().options()), "restore options");
                        check(restored.correct() == quiz.correct() && restored.wrong() == quiz.wrong()
                                && restored.timedOut() == quiz.timedOut(), "restore score");
                        quiz = restored;
                    }
                }
                check(operations.size() == 4, "all four operations");
                check(quiz.complete() && quiz.correct() == 4 && quiz.wrong() == 3 && quiz.timedOut() == 3,
                        "final totals");
                boolean ended = false;
                try { quiz.timeout(); } catch (IllegalStateException expected) { ended = true; }
                check(ended, "cannot score after final question");
            }
        }
        QuizSession invalid = new QuizSession(Difficulty.LOW, 0);
        boolean threw = false;
        try { invalid.answer(4); } catch (IllegalArgumentException expected) { threw = true; }
        check(threw && invalid.position() == 0, "invalid choice must not advance");
        threw = false;
        try { invalid.restore(3, 3, 1); } catch (IllegalArgumentException expected) { threw = true; }
        check(threw, "invalid restore rejected");
        char[] password = "TestPass123!".toCharArray();
        char[] incorrect = "TestPass123?".toCharArray();
        byte[] salt = PasswordHasher.salt(), salt2 = PasswordHasher.salt();
        byte[] hash = PasswordHasher.derive(password, salt);
        check(salt.length == 16 && !Arrays.equals(salt, salt2), "random salt");
        check(hash.length == 32, "256-bit verifier");
        check(PasswordHasher.verify(password, salt, hash), "correct password");
        check(!PasswordHasher.verify(incorrect, salt, hash), "incorrect password rejected");
        check(!Arrays.equals(hash, PasswordHasher.derive(password, salt2)), "different salts yield different verifiers");
        Arrays.fill(password, '\0');
        Arrays.fill(incorrect, '\0');
    }
    public static void main(String[] args) throws Exception {
        run();
        System.out.println("PASS: 3,000 rounds / 30,000 questions; " + assertions + " checks including password verification.");
    }
}
