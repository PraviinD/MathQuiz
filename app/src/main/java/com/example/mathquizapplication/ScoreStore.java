package com.example.mathquizapplication;

import android.content.Context;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;

final class ScoreStore {

    private final FirebaseFirestore db;
    private final CollectionReference scores;

    ScoreStore(Context context, String uid) {

        db = FirebaseFirestore.getInstance();

        scores = db.collection("users")
                .document(uid)
                .collection("scores");
    }

    Task<Void> record(String roundId, QuizSession session) {

        if (!session.complete()) {
            return Tasks.forException(
                    new IllegalStateException("Quiz is incomplete")
            );
        }

        Map<String, Object> result = new HashMap<>();

        result.put("id", roundId);
        result.put("difficulty", session.difficulty.name());
        result.put("correct", session.correct());
        result.put("wrong", session.wrong());
        result.put("timeout", session.timedOut());
        result.put("total", QuizSession.TOTAL);
        result.put("percentage", session.correct() * 10);
        result.put("date", FieldValue.serverTimestamp());

        return db.runTransaction(transaction -> {

            com.google.firebase.firestore.DocumentReference ref =
                    scores.document(roundId);

            if (!transaction.get(ref).exists()) {
                transaction.set(ref, result);
            }

            return null;
        });
    }

    Task<QuerySnapshot> history() {

        return scores.orderBy(
                "date",
                Query.Direction.DESCENDING
        ).limit(50).get();
    }

    Task<QuerySnapshot> best(Difficulty difficulty) {

        return scores.whereEqualTo(
                "difficulty",
                difficulty.name()
        ).get();
    }
}