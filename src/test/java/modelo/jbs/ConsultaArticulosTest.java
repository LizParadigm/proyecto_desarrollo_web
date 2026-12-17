package modelo.jbs;

import static org.junit.jupiter.api.Assertions.*;

import modelo.Articulo;
import org.junit.jupiter.api.Test;

/** Navegación entre páginas y filtros del bean del catálogo (sin base de datos). */
class ConsultaArticulosTest {

    private static ConsultaArticulos bean(int n) {
        Articulo[] arr = new Articulo[n];
        for (int i = 0; i < n; i++) {
            Articulo a = new Articulo();
            a.setClave(String.format("SW%05d", i + 1));
            a.setNombre(i % 2 == 0 ? "Par " + i : "Impar " + i);
            a.setTipo(i % 2 == 0 ? "A" : "B");
            a.setExistencia(1);
            a.setFechaSalida(new java.util.Date(0));
            arr[i] = a;
        }
        ConsultaArticulos b = new ConsultaArticulos();
        b.setTodos(arr);
        return b;
    }

    @Test
    void porOmisionCincoPorPagina() {
        ConsultaArticulos b = bean(12);
        assertEquals(5, b.getLista().length);
        assertEquals(12, b.getTotal());
        assertEquals(3, b.getTotalPaginas());
        assertFalse(b.isHayAnterior());
        assertTrue(b.isHaySiguiente());
    }

    @Test
    void avanzarYRetrocederSinSalirDelRango() {
        ConsultaArticulos b = bean(12);
        b.siguiente();
        b.siguiente();
        assertEquals(3, b.getPagina());
        assertEquals(2, b.getLista().length);
        b.siguiente();
        assertEquals(3, b.getPagina(), "no pasa de la última");
        b.primera();
        b.anterior();
        assertEquals(1, b.getPagina(), "no baja de la primera");
        b.ultima();
        assertEquals(3, b.getPagina());
    }

    @Test
    void filtrarRegresaALaPrimeraPagina() {
        ConsultaArticulos b = bean(12);
        b.ultima();
        b.setTipo("A");
        b.filtrar();
        assertEquals(1, b.getPagina());
        assertEquals(6, b.getTotal());
        for (Articulo a : b.getLista()) {
            assertEquals("A", a.getTipo());
        }
    }

    @Test
    void limpiarQuitaLosCriterios() {
        ConsultaArticulos b = bean(12);
        b.setTexto("par");
        b.setSoloDisponibles(true);
        b.filtrar();
        b.limpiar();
        assertEquals("", b.getTexto());
        assertFalse(b.isSoloDisponibles());
        assertEquals(12, b.getTotal());
    }

    @Test
    void tamanioDePaginaSoloAceptaValoresDelCombo() {
        ConsultaArticulos b = bean(12);
        b.setTamPagina(10);
        assertEquals(10, b.getLista().length);
        b.setTamPagina(7);
        assertEquals(5, b.getTamPagina());
    }
}
