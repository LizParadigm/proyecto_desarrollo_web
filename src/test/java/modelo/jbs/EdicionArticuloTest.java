package modelo.jbs;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Texto del botón de la pantalla de edición según la operación. */
class EdicionArticuloTest {

    @Test
    void descripcionDeLaOperacion() {
        EdicionArticulo ed = new EdicionArticulo();
        assertEquals("Agregar", ed.getDescOpe());
        ed.setOpe("insertar");
        assertEquals("Agregar", ed.getDescOpe());
        ed.setOpe("modificar");
        assertEquals("Modificar", ed.getDescOpe());
        ed.setOpe("eliminar");
        assertEquals("Eliminar", ed.getDescOpe());
    }
}
