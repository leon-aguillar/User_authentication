package validadores;

public class validaSenha {

    private static final int TAMANHO_MINIMO = 8;

    // A senha precisa ter o tamanho mínimo, uma letra e um número
    public static boolean ValidadorSenha(String senha){

        if (senha == null || senha.length() < TAMANHO_MINIMO) {
            return false;
        }

        boolean temLetra = false;
        boolean temNumero = false;

        for (char caractere : senha.toCharArray()) {
            if (Character.isLetter(caractere)) {
                temLetra = true;
            } else if (Character.isDigit(caractere)) {
                temNumero = true;
            }
        }

        return temLetra && temNumero;
    }

}
