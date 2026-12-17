package validadores;

/**
 * Validação do tamanho da senha.
 */
public class validaSenha {

    /**
     * Verifica se a senha tem exatamente 6 caracteres.
     *
     * <p>A restrição para apenas números é feita pelo teclado numérico configurado no layout
     * ({@code inputType="numberPassword"}), e não por este método.</p>
     *
     * @param senha senha informada pelo usuário
     * @return {@code true} se a senha tem 6 caracteres
     */
    public static boolean ValidadorSenha(String senha){

        if(senha == null){
            return  false;
        }

        if(senha.length() == 6){
            return true;
        }else {
            return false;
        }
    }
}
