package com.leonaguillar.userauth.security;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PasswordHasherTest {

    // Custo mínimo para o teste ser rápido
    private final PasswordHasher passwordHasher = new PasswordHasher(4);

    @Test
    public void hashDoesNotContainPassword() {
        assertFalse(passwordHasher.hash("abcd1234").contains("abcd1234"));
    }

    @Test
    public void samePasswordGeneratesDifferentHashes() {
        assertNotEquals(passwordHasher.hash("abcd1234"), passwordHasher.hash("abcd1234"));
    }

    @Test
    public void verifiesCorrectPassword() {
        assertTrue(passwordHasher.verify("abcd1234", passwordHasher.hash("abcd1234")));
    }

    @Test
    public void rejectsWrongPassword() {
        String hash = passwordHasher.hash("abcd1234");

        assertFalse(passwordHasher.verify("Abcd1234", hash));
        assertFalse(passwordHasher.verify("", hash));
    }

    @Test
    public void supportsPasswordsLongerThanBcryptLimit() {
        String longPassword = new String(new char[100]).replace('\0', 'a') + "1";
        String hash = passwordHasher.hash(longPassword);

        assertTrue(passwordHasher.verify(longPassword, hash));
        assertFalse(passwordHasher.verify(longPassword + "2", hash));
    }

}
