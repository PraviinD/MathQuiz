package com.example.mathquizapplication;

import org.junit.Test;
import static org.junit.Assert.*;

public class PasswordHasherTest {
    @Test public void verifiesOnlyCorrectPassword() throws Exception {
        byte[] salt = PasswordHasher.salt();
        byte[] hash = PasswordHasher.derive("SamplePassword!".toCharArray(), salt);
        assertTrue(PasswordHasher.verify("SamplePassword!".toCharArray(), salt, hash));
        assertFalse(PasswordHasher.verify("WrongPassword!".toCharArray(), salt, hash));
    }
}
