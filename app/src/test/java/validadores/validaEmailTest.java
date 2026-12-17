package validadores;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class validaEmailTest {

    @Test
    public void aceitaEmailValido() {
        assertTrue(validaEmail.ValidadorEmail("leon@gmail.com"));
        assertTrue(validaEmail.ValidadorEmail("nome.sobrenome+teste@empresa.com.br"));
    }

    @Test
    public void aceitaExtensaoLonga() {
        assertTrue(validaEmail.ValidadorEmail("contato@site.technology"));
    }

    @Test
    public void recusaFormatoIncompleto() {
        assertFalse(validaEmail.ValidadorEmail(""));
        assertFalse(validaEmail.ValidadorEmail("leon"));
        assertFalse(validaEmail.ValidadorEmail("leon@gmail"));
        assertFalse(validaEmail.ValidadorEmail("@gmail.com"));
        assertFalse(validaEmail.ValidadorEmail("leon@.com"));
    }

    @Test
    public void recusaPontosSeguidos() {
        assertFalse(validaEmail.ValidadorEmail("leon@gmail..com"));
        assertFalse(validaEmail.ValidadorEmail("leon..a@gmail.com"));
    }

    @Test
    public void recusaEspacos() {
        assertFalse(validaEmail.ValidadorEmail("leon a@gmail.com"));
        assertFalse(validaEmail.ValidadorEmail(" leon@gmail.com"));
        assertFalse(validaEmail.ValidadorEmail("leon@gmail.com "));
    }

    @Test
    public void recusaNulo() {
        assertFalse(validaEmail.ValidadorEmail(null));
    }

}
