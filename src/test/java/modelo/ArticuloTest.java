package modelo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import org.junit.jupiter.api.Test;

/** Reglas de disponibilidad que usa el catálogo (sin base de datos). */
class ArticuloTest {

    private static Date haceDias(int dias) {
        GregorianCalendar gc = new GregorianCalendar();
        gc.add(Calendar.DAY_OF_MONTH, -dias);
        return gc.getTime();
    }

    private static Articulo articulo(Date fecha, int existencia) {
        Articulo a = new Articulo();
        a.setFechaSalida(fecha);
        a.setExistencia(existencia);
        return a;
    }

    @Test
    void publicadoConExistenciaEstaDisponibleParaCarrito() {
        Articulo a = articulo(haceDias(10), 5);
        assertTrue(a.isPublicado());
        assertTrue(a.isDisponible());
        assertEquals("Agregar al carrito", a.getMsg());
        assertEquals("cbCantidad", a.getChk());
    }

    @Test
    void sinExistenciaSoloSePuedeApartar() {
        Articulo a = articulo(haceDias(10), 0);
        assertTrue(a.isPublicado());
        assertFalse(a.isDisponible());
        assertEquals("Apartar", a.getMsg());
        assertEquals("cbApartado", a.getChk());
    }

    @Test
    void conFechaFuturaNoEstaPublicado() {
        Articulo a = articulo(haceDias(-30), 5);
        assertFalse(a.isPublicado());
        assertFalse(a.isDisponible());
        assertEquals("Apartar", a.getMsg());
    }

    @Test
    void esSerializableParaGuardarseEnSesion() throws Exception {
        Articulo a = articulo(haceDias(1), 1);
        a.setClave("SW00001");
        java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(new java.io.ByteArrayOutputStream());
        assertDoesNotThrow(() -> out.writeObject(a));
    }
}
