package modelo.validadores;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.faces.validator.ValidatorException;
import java.text.SimpleDateFormat;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de los validadores propios (@FacesValidator).
 * Los validadores no usan FacesContext ni UIComponent, por eso se pasan como null.
 */
class ValidadoresTest {

    private final ValidarUsuarioNombre nombre = new ValidarUsuarioNombre();
    private final ValidarUsuarioPsswd psswd = new ValidarUsuarioPsswd();
    private final ValidarFechaSalida fecha = new ValidarFechaSalida();

    @Test
    void nombreValidoDe3a20LetrasONumeros() {
        assertDoesNotThrow(() -> nombre.validate(null, null, "admin"));
        assertDoesNotThrow(() -> nombre.validate(null, null, "opp026"));
        assertDoesNotThrow(() -> nombre.validate(null, null, "abc"));
        assertDoesNotThrow(() -> nombre.validate(null, null, "a".repeat(20)));
    }

    @Test
    void nombreInvalidoLanzaValidatorException() {
        ValidatorException e = assertThrows(ValidatorException.class,
                () -> nombre.validate(null, null, "ab"));
        assertEquals("nombre incorrecto", e.getFacesMessage().getSummary());
        assertThrows(ValidatorException.class, () -> nombre.validate(null, null, "a".repeat(21)));
        assertThrows(ValidatorException.class, () -> nombre.validate(null, null, "admin!"));
        assertThrows(ValidatorException.class, () -> nombre.validate(null, null, "con espacio"));
    }

    @Test
    void contrasenaValidaDe6a12LetrasONumeros() {
        assertDoesNotThrow(() -> psswd.validate(null, null, "123456"));
        assertDoesNotThrow(() -> psswd.validate(null, null, "abcDEF123456"));
    }

    @Test
    void contrasenaInvalidaLanzaValidatorException() {
        ValidatorException e = assertThrows(ValidatorException.class,
                () -> psswd.validate(null, null, "12345"));
        assertEquals("contraseña incorrecta", e.getFacesMessage().getSummary());
        assertThrows(ValidatorException.class, () -> psswd.validate(null, null, "1234567890123"));
        assertThrows(ValidatorException.class, () -> psswd.validate(null, null, "12345$"));
    }

    @Test
    void fechaConAnioDe4DigitosEsValida() throws Exception {
        java.util.Date d = new SimpleDateFormat("yyyy-MM-dd").parse("2015-03-15");
        assertDoesNotThrow(() -> fecha.validate(null, null, d));
    }

    @Test
    void fechaConAnioDe5DigitosEsInvalida() throws Exception {
        java.util.Date d = new SimpleDateFormat("yyyy-MM-dd").parse("12015-03-15");
        assertThrows(ValidatorException.class, () -> fecha.validate(null, null, d));
    }
}
