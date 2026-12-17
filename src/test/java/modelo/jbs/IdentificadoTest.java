package modelo.jbs;

import static org.junit.jupiter.api.Assertions.*;

import modelo.Cliente;
import modelo.Usuario;
import org.junit.jupiter.api.Test;

/** Reglas de rol del bean de sesión oIdentificado. */
class IdentificadoTest {

    @Test
    void sinUsuarioNoEstaIdentificado() {
        Identificado id = new Identificado();
        assertFalse(id.isIdentificado());
        assertFalse(id.isCliente());
        assertFalse(id.isAdministrador());
    }

    @Test
    void clienteEsIdentificadoYCliente() {
        Identificado id = new Identificado();
        id.setUsuario(new Cliente());
        assertTrue(id.isIdentificado());
        assertTrue(id.isCliente());
        assertFalse(id.isAdministrador());
    }

    @Test
    void usuarioQueNoEsClienteEsAdministrador() {
        Identificado id = new Identificado();
        id.setUsuario(new Usuario());
        assertTrue(id.isIdentificado());
        assertFalse(id.isCliente());
        assertTrue(id.isAdministrador());
    }
}
