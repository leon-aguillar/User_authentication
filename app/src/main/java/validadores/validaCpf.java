package validadores;

public class validaCpf {

    public static boolean ValidadorCpf(String cpf){

        // Aceita somente 11 números, sem pontos e sem traço
        if (cpf == null || !cpf.matches("[0-9]{11}")) {
            return false;
        }

        // CPF com todos os números iguais passa no cálculo, mas não é válido
        if (todosIguais(cpf)) {
            return false;
        }

        int primeiroDigito = calcularDigito(cpf, 9);
        int segundoDigito = calcularDigito(cpf, 10);

        return Character.getNumericValue(cpf.charAt(9)) == primeiroDigito
                && Character.getNumericValue(cpf.charAt(10)) == segundoDigito;
    }

    // Multiplica cada número pelo seu peso e soma tudo.
    // No primeiro dígito os pesos vão de 10 a 2 e no segundo, de 11 a 2.
    private static int calcularDigito(String cpf, int quantidade){

        int soma = 0;

        for (int i = 0; i < quantidade; i++) {
            int numero = Character.getNumericValue(cpf.charAt(i));
            soma += numero * (quantidade + 1 - i);
        }

        int digito = 11 - (soma % 11);

        // Resultado 10 ou 11 vira 0
        return digito > 9 ? 0 : digito;
    }

    private static boolean todosIguais(String cpf){

        for (int i = 1; i < cpf.length(); i++) {
            if (cpf.charAt(i) != cpf.charAt(0)) {
                return false;
            }
        }

        return true;
    }

}
