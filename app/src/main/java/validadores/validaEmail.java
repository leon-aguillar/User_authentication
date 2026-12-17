package validadores;

public class validaEmail {

    // Formato nome@dominio.com, sem espaços e sem pontos seguidos
    private static final String FORMATO_EMAIL =
            "^[A-Za-z0-9+_-]+(\\.[A-Za-z0-9+_-]+)*@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}$";

    public static boolean ValidadorEmail(String email){
        return email != null && email.matches(FORMATO_EMAIL);
    }

}
