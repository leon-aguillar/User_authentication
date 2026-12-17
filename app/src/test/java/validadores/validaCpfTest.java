package validadores;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class validaCpfTest {

    @Test
    public void aceitaCpfValido() {
        assertTrue(validaCpf.ValidadorCpf("52998224725"));
        assertTrue(validaCpf.ValidadorCpf("11144477735"));
    }

    @Test
    public void aceitaCpfQueComecaComZero() {
        assertTrue(validaCpf.ValidadorCpf("00000000191"));
    }

    @Test
    public void recusaDigitoVerificadorErrado() {
        assertFalse(validaCpf.ValidadorCpf("52998224724"));
        assertFalse(validaCpf.ValidadorCpf("52998224715"));
    }

    @Test
    public void recusaNumerosIguais() {
        assertFalse(validaCpf.ValidadorCpf("00000000000"));
        assertFalse(validaCpf.ValidadorCpf("11111111111"));
    }

    @Test
    public void recusaTamanhoErrado() {
        assertFalse(validaCpf.ValidadorCpf(""));
        assertFalse(validaCpf.ValidadorCpf("5299822472"));
        assertFalse(validaCpf.ValidadorCpf("529982247250"));
    }

    @Test
    public void recusaLetrasEPontuacao() {
        assertFalse(validaCpf.ValidadorCpf("abcdefghijk"));
        assertFalse(validaCpf.ValidadorCpf("529.982.247"));
        assertFalse(validaCpf.ValidadorCpf("529.982.247-25"));
    }

    @Test
    public void recusaNulo() {
        assertFalse(validaCpf.ValidadorCpf(null));
    }

}
