package com.example.mathquizapplication;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;

public class QuizSessionTest {
    @Test public void perfectRound() {
        for (Difficulty difficulty : Difficulty.values()) {
            QuizSession quiz = new QuizSession(difficulty, 42);
            HashSet<String> questions = new HashSet<>();
            while (!quiz.complete()) {
                QuizSession.Question q = quiz.current();
                assertTrue(questions.add(q.expression));
                assertEquals(4, new HashSet<>(q.options()).size());
                assertEquals(QuizSession.Outcome.CORRECT, quiz.answer(q.options().indexOf(q.answer)));
            }
            assertEquals(10, quiz.correct());
            assertEquals(0, quiz.wrong());
            assertEquals(0, quiz.timedOut());
        }
    }
    @Test public void timeoutAndRestore() {
        QuizSession quiz = new QuizSession(Difficulty.HIGH, 7);
        quiz.timeout();
        quiz.answer((quiz.current().options().indexOf(quiz.current().answer) + 1) % 4);
        QuizSession restored = new QuizSession(Difficulty.HIGH, 7);
        restored.restore(quiz.position(), quiz.correct(), quiz.timedOut());
        assertEquals(quiz.current().expression, restored.current().expression);
        assertEquals(quiz.current().options(), restored.current().options());
        assertEquals(1, restored.timedOut());
        assertEquals(1, restored.wrong());
    }
    @Test(expected = IllegalStateException.class) public void noAnswersAfterCompletion() {
        QuizSession quiz = new QuizSession(Difficulty.LOW, 9);
        while (!quiz.complete()) quiz.timeout();
        quiz.answer(0);
    }
}
