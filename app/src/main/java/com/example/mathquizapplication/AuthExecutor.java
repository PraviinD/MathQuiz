package com.example.mathquizapplication;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class AuthExecutor {
    static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private AuthExecutor() {}
}
