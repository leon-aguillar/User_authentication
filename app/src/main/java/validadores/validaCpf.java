package validadores;

/**
 * Validação de CPF pelo cálculo dos dígitos verificadores.
 *
 * <p>Os dois últimos números de um CPF são calculados a partir dos nove primeiros. Refazendo
 * esse cálculo, é possível saber se o número informado é válido sem consultar nenhum serviço
 * externo. A validação confirma apenas o formato, e não se o CPF pertence a uma pessoa real.</p>
 *
 * <p>Os validadores ficam em um pacote separado das telas para que o cadastro e o login possam
 * reutilizar as mesmas regras.</p>
 */
public class validaCpf {

    /**
     * Verifica se o CPF informado é válido.
     *
     * @param cpf CPF com 11 números, sem pontos e sem traço
     * @return {@code true} se os dois dígitos verificadores conferem
     */
    public static boolean ValidadorCpf(String cpf){

        int[] vetor;
        int mutiplicar = 10;  // peso inicial do cálculo do primeiro dígito verificador
        int mutiplicar2 = 11; // peso inicial do cálculo do segundo dígito verificador
        int soma = 0;
        int soma2 = 0;
        int digitovec1;
        int digitovec2;

        if (cpf.length() == 11) {

            // Cada posição do vetor guarda um número do CPF
            vetor = new int[cpf.length()];

            for (int i = 0; i < cpf.length(); i++) {
                vetor[i] = Integer.parseInt(cpf.substring(i, i + 1)); // converte o caractere em número
            }

            // CPFs com todos os números iguais (por exemplo, 11111111111) passam no cálculo dos
            // dígitos verificadores, mas não são válidos. Por isso são recusados antes dele.
            boolean iguais = true;

            for (int i = 1; i < 11; i++) {
                if (vetor[i] != vetor[0]) {
                    iguais = false;
                    break;
                }
            }

            if (iguais == false) {

                // Primeiro dígito verificador: soma dos 9 primeiros números com pesos de 10 a 2
                for (int i = 0; i < 9; i++) {
                    soma = soma + (vetor[i] * mutiplicar);
                    mutiplicar--;
                }

                // Segundo dígito verificador: soma dos 10 primeiros números com pesos de 11 a 2
                for (int i = 0; i < 10; i++) {
                    soma2 = soma2 + (vetor[i] * mutiplicar2);
                    mutiplicar2--;
                }

                // O dígito é 11 menos o resto da divisão da soma por 11.
                // Quando o resultado é 10 ou 11, a regra do CPF define que o dígito é 0.
                digitovec1 = 11 - (soma % 11);
                digitovec2 = 11 - (soma2 % 11);

                if (digitovec1 > 9) {
                    digitovec1 = 0;
                }
                if (digitovec2 > 9) {
                    digitovec2 = 0;
                }

                // Compara os dígitos calculados com os dois últimos números informados
                if (vetor[9] == digitovec1 && vetor[10] == digitovec2) {
                    return true;
                } else {
                    return false;
                }

            } else {
                return false; // todos os números são iguais
            }

        } else {
            return false; // quantidade de números diferente de 11
        }

    }

}
