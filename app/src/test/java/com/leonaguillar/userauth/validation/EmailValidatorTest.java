package com.leonaguillar.userauth.validation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class EmailValidatorTest {

    @Test
    public void acceptsValidEmail() {
        assertTrue(EmailValidator.isValid("leon@gmail.com"));
        assertTrue(EmailValidator.isValid("nome.sobrenome+teste@empresa.com.br"));
    }

    @Test
    public void acceptsLongTopLevelDomain() {
        assertTrue(EmailValidator.isValid("contato@site.technology"));
    }

    @Test
    public void rejectsIncompleteFormat() {
        assertFalse(EmailValidator.isValid(""));
        assertFalse(EmailValidator.isValid("leon"));
        assertFalse(EmailValidator.isValid("leon@gmail"));
        assertFalse(EmailValidator.isValid("@gmail.com"));
        assertFalse(EmailValidator.isValid("leon@.com"));
    }

    @Test
    public void rejectsConsecutiveDots() {
        assertFalse(EmailValidator.isValid("leon@gmail..com"));
        assertFalse(EmailValidator.isValid("leon..a@gmail.com"));
    }

    @Test
    public void rejectsSpaces() {
        assertFalse(EmailValidator.isValid("leon a@gmail.com"));
        assertFalse(EmailValidator.isValid(" leon@gmail.com"));
        assertFalse(EmailValidator.isValid("leon@gmail.com "));
    }

    @Test
    public void rejectsNull() {
        assertFalse(EmailValidator.isValid(null));
    }

}
