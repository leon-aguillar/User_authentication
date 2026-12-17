package com.leonaguillar.userauth.validation;

public class PasswordValidator {

    private static final int MIN_LENGTH = 8;

    // A senha precisa ter o tamanho mínimo, uma letra e um número
    public static boolean isValid(String password) {

        if (password == null || password.length() < MIN_LENGTH) {
            return false;
        }

        boolean hasLetter = false;
        boolean hasDigit = false;

        for (char character : password.toCharArray()) {
            if (Character.isLetter(character)) {
                hasLetter = true;
            } else if (Character.isDigit(character)) {
                hasDigit = true;
            }
        }

        return hasLetter && hasDigit;
    }

}
