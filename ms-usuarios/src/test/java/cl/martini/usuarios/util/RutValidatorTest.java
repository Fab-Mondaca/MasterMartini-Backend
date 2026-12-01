package cl.martini.usuarios.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RutValidatorTest {

    @Test
    void rutConDigitoCorrectoEsValido() {
        assertTrue(RutValidator.esValido("12.345.678-5"));
        assertTrue(RutValidator.esValido("123456785"));
    }

    @Test
    void rutConDigitoIncorrectoEsInvalido() {
        assertFalse(RutValidator.esValido("12.345.678-9"));
    }

    @Test
    void rutConDigitoKEsValido() {
        assertTrue(RutValidator.esValido("6.000.000-K"));
    }

    @Test
    void rutVacioOMuyCortoEsInvalido() {
        assertFalse(RutValidator.esValido(""));
        assertFalse(RutValidator.esValido(null));
        assertFalse(RutValidator.esValido("1-9"));
        assertFalse(RutValidator.esValido("ABCDEFGH-1"));
    }
}
