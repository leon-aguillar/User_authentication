package com.leonaguillar.userauth.validation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PasswordValidatorTest {

    @Test
    public void acceptsLettersAndNumbers() {
        assertTrue(PasswordValidator.isValid("abcd1234"));
        assertTrue(PasswordValidator.isValid("Senha@2026"));
    }

    @Test
    public void rejectsShortPassword() {
        assertFalse(PasswordValidator.isValid(""));
        assertFalse(PasswordValidator.isValid("abc1234"));
    }

    @Test
    public void rejectsOnlyNumbers() {
        assertFalse(PasswordValidator.isValid("12345678"));
    }

    @Test
    public void rejectsOnlyLetters() {
        assertFalse(PasswordValidator.isValid("abcdefgh"));
    }

    @Test
    public void rejectsOnlySpaces() {
        assertFalse(PasswordValidator.isValid("        "));
    }

    @Test
    public void rejectsNull() {
        assertFalse(PasswordValidator.isValid(null));
    }

}
