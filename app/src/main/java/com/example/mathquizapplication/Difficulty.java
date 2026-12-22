package com.example.mathquizapplication;

public enum Difficulty {
    LOW("Low", 20), MEDIUM("Medium", 15), HIGH("High", 10);

    public final String label;
    public final int secondsPerQuestion;

    Difficulty(String label, int secondsPerQuestion) {
        this.label = label;
        this.secondsPerQuestion = secondsPerQuestion;
    }

    public static Difficulty parse(String name) {
        try { return valueOf(name); }
        catch (IllegalArgumentException | NullPointerException e) { return LOW; }
    }
}
