package validadores;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class validaSenhaTest {

    @Test
    public void aceitaLetrasENumeros() {
        assertTrue(validaSenha.ValidadorSenha("abcd1234"));
        assertTrue(validaSenha.ValidadorSenha("Senha@2026"));
    }

    @Test
    public void recusaSenhaCurta() {
        assertFalse(validaSenha.ValidadorSenha(""));
        assertFalse(validaSenha.ValidadorSenha("abc1234"));
    }

    @Test
    public void recusaSomenteNumeros() {
        assertFalse(validaSenha.ValidadorSenha("12345678"));
    }

    @Test
    public void recusaSomenteLetras() {
        assertFalse(validaSenha.ValidadorSenha("abcdefgh"));
    }

    @Test
    public void recusaSomenteEspacos() {
        assertFalse(validaSenha.ValidadorSenha("        "));
    }

    @Test
    public void recusaNulo() {
        assertFalse(validaSenha.ValidadorSenha(null));
    }

}
