package modelo;

import static org.junit.jupiter.api.Assertions.*;

import java.text.SimpleDateFormat;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * Pruebas de integración contra PostgreSQL (BD tiendasw en localhost).
 * Requisitos: ejecutar script/creacion.sql y script/llenado.sql.
 * Ejecutar con: mvn verify -Pintegracion
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BaseDatosIT {

    /** Clave usada para el alta de prueba (varchar(7)). */
    private static final String CLAVE_PRUEBA = "TST" + (System.currentTimeMillis() % 10000);

    @Test
    @Order(1)
    void loginDeAdministrador() throws Exception {
        Usuario u = new Usuario();
        u.setClave("admin");
        u.setPsswd("123456");
        assertTrue(u.buscarCvePwd());
    }

    @Test
    @Order(2)
    void loginDeCliente() throws Exception {
        Cliente c = new Cliente();
        c.setClave("opp026");
        c.setPsswd("123456");
        assertTrue(c.buscarCvePwd());
        assertEquals("Oscar", c.getNombreUsuario());
    }

    @Test
    @Order(3)
    void loginIncorrecto() throws Exception {
        Usuario u = new Usuario();
        u.setClave("admin");
        u.setPsswd("999999");
        assertFalse(u.buscarCvePwd());
        Cliente c = new Cliente();
        c.setClave("admin");
        c.setPsswd("123456");
        assertFalse(c.buscarCvePwd(), "admin no es cliente");
    }

    @Test
    @Order(4)
    void catalogoTraeArticulosActivos() throws Exception {
        Articulo[] lista = new Articulo().buscarTodos();
        assertNotNull(lista);
        assertTrue(lista.length > 0);
        for (Articulo a : lista) {
            assertEquals(0, a.getBajaLogica());
        }
    }

    @Test
    @Order(5)
    void buscarPorClave() throws Exception {
        Articulo a = new Articulo();
        a.setClave("SW00001");
        assertTrue(a.buscar());
        // Solo se comparan datos que la pantalla de edición no cambia (la clave),
        // para que la prueba no falle si se modificó el artículo al probar la app.
        assertEquals("SW00001", a.getClave());
        assertNotNull(a.getNombre());
        assertNotNull(a.getMarca());
    }

    @Test
    @Order(6)
    void altaModificacionYBajaLogica() throws Exception {
        Articulo a = new Articulo();
        a.setClave(CLAVE_PRUEBA);
        a.setNombre("Prueba");
        a.setMarca("Prueba");
        a.setFechaSalida(new SimpleDateFormat("yyyy-MM-dd").parse("2020-01-15"));
        a.setTipo("Prueba");
        a.setPrecio(100f);
        a.setExistencia(3);
        a.setRequisitosHW("N/D");
        a.setRequisitosSW("N/D");
        a.setDescripcion("Articulo de prueba de integracion");
        assertEquals(1, a.insertar());

        Articulo leido = new Articulo();
        leido.setClave(CLAVE_PRUEBA);
        assertTrue(leido.buscar());
        assertEquals(CLAVE_PRUEBA, leido.getImagen(), "sin imagen se usa la clave");

        leido.setPrecio(250f);
        assertEquals(1, leido.modificar());
        Articulo mod = new Articulo();
        mod.setClave(CLAVE_PRUEBA);
        assertTrue(mod.buscar());
        assertEquals(250f, mod.getPrecio());

        assertEquals(1, mod.eliminar());
        Articulo borrado = new Articulo();
        borrado.setClave(CLAVE_PRUEBA);
        assertFalse(borrado.buscar(), "la baja lógica lo oculta");
    }

    @Test
    @Order(7)
    void filtroSobreElCatalogoReal() throws Exception {
        Articulo[] todos = new Articulo().buscarTodos();
        java.util.List<Articulo> r = FiltroCatalogo.filtrar(todos, "sw00001", "", false);
        assertEquals(1, r.size());
        assertEquals("SW00001", r.get(0).getClave());
        assertFalse(FiltroCatalogo.tipos(todos).isEmpty());
    }
}
