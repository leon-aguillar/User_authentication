package com.leonaguillar.userauth.validation;

public class EmailValidator {

    // Formato nome@dominio.com, sem espaços e sem pontos seguidos
    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9+_-]+(\\.[A-Za-z0-9+_-]+)*@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}$";

    public static boolean isValid(String email) {
        return email != null && email.matches(EMAIL_PATTERN);
    }

}
