package com.leonaguillar.userauth.validation;

public class CpfValidator {

    public static boolean isValid(String cpf) {

        // Aceita somente 11 números, sem pontos e sem traço
        if (cpf == null || !cpf.matches("[0-9]{11}")) {
            return false;
        }

        // CPF com todos os números iguais passa no cálculo, mas não é válido
        if (hasAllSameDigits(cpf)) {
            return false;
        }

        int firstDigit = calculateDigit(cpf, 9);
        int secondDigit = calculateDigit(cpf, 10);

        return Character.getNumericValue(cpf.charAt(9)) == firstDigit
                && Character.getNumericValue(cpf.charAt(10)) == secondDigit;
    }

    // Multiplica cada número pelo seu peso e soma tudo.
    // No primeiro dígito os pesos vão de 10 a 2 e no segundo, de 11 a 2.
    private static int calculateDigit(String cpf, int length) {

        int sum = 0;

        for (int i = 0; i < length; i++) {
            int number = Character.getNumericValue(cpf.charAt(i));
            sum += number * (length + 1 - i);
        }

        int digit = 11 - (sum % 11);

        // Resultado 10 ou 11 vira 0
        return digit > 9 ? 0 : digit;
    }

    private static boolean hasAllSameDigits(String cpf) {

        for (int i = 1; i < cpf.length(); i++) {
            if (cpf.charAt(i) != cpf.charAt(0)) {
                return false;
            }
        }

        return true;
    }

}
