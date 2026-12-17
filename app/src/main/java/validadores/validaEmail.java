package validadores;

/**
 * Validação do formato do endereço de email.
 */
public class validaEmail {

    /**
     * Verifica se o email segue o formato {@code usuario@dominio.extensao}.
     *
     * @param email endereço informado pelo usuário
     * @return {@code true} se o formato é válido; não garante que o endereço exista
     */
    public static boolean ValidadorEmail(String email){

        // Antes do @: letras, números e os símbolos + _ . -
        // Depois do @: domínio, um ponto e uma extensão de 2 a 6 letras (por exemplo, .com)
        String emailvalidaor = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";

        if (email == null){
            return  false;
        }

        if (email.matches(emailvalidaor)){
            return true;
        }
        else{
            return false;
        }
    }
}
