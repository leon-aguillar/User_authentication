package com.leonaguillar.userauth.validation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CpfValidatorTest {

    @Test
    public void acceptsValidCpf() {
        assertTrue(CpfValidator.isValid("52998224725"));
        assertTrue(CpfValidator.isValid("11144477735"));
    }

    @Test
    public void acceptsCpfStartingWithZero() {
        assertTrue(CpfValidator.isValid("00000000191"));
    }

    @Test
    public void rejectsWrongCheckDigit() {
        assertFalse(CpfValidator.isValid("52998224724"));
        assertFalse(CpfValidator.isValid("52998224715"));
    }

    @Test
    public void rejectsRepeatedDigits() {
        assertFalse(CpfValidator.isValid("00000000000"));
        assertFalse(CpfValidator.isValid("11111111111"));
    }

    @Test
    public void rejectsWrongLength() {
        assertFalse(CpfValidator.isValid(""));
        assertFalse(CpfValidator.isValid("5299822472"));
        assertFalse(CpfValidator.isValid("529982247250"));
    }

    @Test
    public void rejectsLettersAndPunctuation() {
        assertFalse(CpfValidator.isValid("abcdefghijk"));
        assertFalse(CpfValidator.isValid("529.982.247"));
        assertFalse(CpfValidator.isValid("529.982.247-25"));
    }

    @Test
    public void rejectsNull() {
        assertFalse(CpfValidator.isValid(null));
    }

}
