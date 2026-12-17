package modelo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Pruebas de la lógica de filtrado y paginación (Fase 3). */
class FiltroCatalogoTest {

    static Articulo art(String clave, String nombre, String marca, String tipo, int existencia, int diasDesdeSalida) {
        Articulo a = new Articulo();
        a.setClave(clave);
        a.setNombre(nombre);
        a.setMarca(marca);
        a.setTipo(tipo);
        a.setDescripcion("Descripcion de " + nombre);
        a.setExistencia(existencia);
        GregorianCalendar gc = new GregorianCalendar();
        gc.add(Calendar.DAY_OF_MONTH, -diasDesdeSalida);
        a.setFechaSalida(gc.getTime());
        return a;
    }

    static Articulo[] catalogo() {
        return new Articulo[] {
            art("SW00001", "Office 2010", "Microsoft", "Ofimatica", 4, 100),
            art("SW00002", "Windows 7", "Microsoft", "Operativo", 13, 100),
            art("SW00003", "AutoCAD", "AutoDesk", "Desarrollo", 0, 100),
            art("SW00004", "Visual Studio", "Microsoft", "Desarrollo", 2, -30),
        };
    }

    @Test
    void sinCriteriosDevuelveTodo() {
        assertEquals(4, FiltroCatalogo.filtrar(catalogo(), "", "", false).size());
        assertEquals(4, FiltroCatalogo.filtrar(catalogo(), null, null, false).size());
    }

    @Test
    void textoSinDistinguirMayusculasEnVariosCampos() {
        assertEquals(3, FiltroCatalogo.filtrar(catalogo(), "MICROSOFT", "", false).size());
        assertEquals("SW00003", FiltroCatalogo.filtrar(catalogo(), "autocad", "", false).get(0).getClave());
        assertEquals(1, FiltroCatalogo.filtrar(catalogo(), "sw00002", "", false).size());
        assertEquals(1, FiltroCatalogo.filtrar(catalogo(), "  office ", "", false).size(), "ignora espacios");
        assertTrue(FiltroCatalogo.filtrar(catalogo(), "linux", "", false).isEmpty());
    }

    @Test
    void filtroPorCategoria() {
        assertEquals(2, FiltroCatalogo.filtrar(catalogo(), "", "Desarrollo", false).size());
    }

    @Test
    void soloDisponiblesExcluyeSinExistenciaYNoPublicados() {
        List<Articulo> r = FiltroCatalogo.filtrar(catalogo(), "", "", true);
        assertEquals(2, r.size());
        assertEquals("SW00001", r.get(0).getClave());
        assertEquals("SW00002", r.get(1).getClave());
    }

    @Test
    void criteriosCombinados() {
        assertEquals(1, FiltroCatalogo.filtrar(catalogo(), "microsoft", "Desarrollo", false).size());
        assertTrue(FiltroCatalogo.filtrar(catalogo(), "microsoft", "Desarrollo", true).isEmpty());
    }

    @Test
    void totalPaginas() {
        assertEquals(1, FiltroCatalogo.totalPaginas(0, 5));
        assertEquals(1, FiltroCatalogo.totalPaginas(5, 5));
        assertEquals(2, FiltroCatalogo.totalPaginas(6, 5));
        assertEquals(2, FiltroCatalogo.totalPaginas(4, 2));
    }

    @Test
    void paginaDevuelveElTrozoCorrectoYAjustaLimites() {
        List<Integer> l = Arrays.asList(1, 2, 3, 4, 5);
        assertEquals(Arrays.asList(1, 2), FiltroCatalogo.pagina(l, 1, 2));
        assertEquals(Arrays.asList(3, 4), FiltroCatalogo.pagina(l, 2, 2));
        assertEquals(Arrays.asList(5), FiltroCatalogo.pagina(l, 3, 2));
        assertEquals(Arrays.asList(5), FiltroCatalogo.pagina(l, 99, 2), "página mayor: última");
        assertEquals(Arrays.asList(1, 2), FiltroCatalogo.pagina(l, 0, 2), "página menor: primera");
        assertTrue(FiltroCatalogo.pagina(Arrays.<Integer>asList(), 1, 2).isEmpty());
    }

    @Test
    void tiposDistintosOrdenados() {
        assertEquals(Arrays.asList("Desarrollo", "Ofimatica", "Operativo"), FiltroCatalogo.tipos(catalogo()));
        assertTrue(FiltroCatalogo.tipos(null).isEmpty());
    }
}
