package modelo.jbs;
import modelo.Articulo;
import modelo.FiltroCatalogo;
import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

/*
 * Fase 3: se agregan filtro y paginación.
 * El ámbito pasa de @RequestScoped a @ViewScoped para que el filtro y la página
 * se conserven entre postbacks de la misma pantalla; así los botones Modificar /
 * Eliminar de cada fila siempre corresponden al artículo que se está viendo.
 */
@Named("oConsArticulos")
@ViewScoped
public class ConsultaArticulos implements Serializable{
    private static final long serialVersionUID = 1L;
    
    private Articulo[] arrArticulo = null;

    /* Criterios de filtro y paginación */
    private String texto = "";
    private String tipo = "";
    private boolean soloDisponibles = false;
    private int pagina = 1;
    private int tamPagina = 5;
    private static final List<Integer> TAMANIOS = Arrays.asList(2, 5, 10);
    
    /** Todos los artículos activos (se consultan una vez por vista, igual que antes por petición). */
    private Articulo[] getTodos() {
        Articulo oArticulo = new Articulo();

        if(arrArticulo == null) {
            try{
                arrArticulo = (Articulo[])oArticulo.buscarTodos();
            } catch(Exception e){
                e.printStackTrace();
            }
        }
        return arrArticulo;
    }

    /** Solo para pruebas unitarias: evita ir a la base de datos. */
    void setTodos(Articulo[] arr) { this.arrArticulo = arr; }

    private List<Articulo> getFiltrados() {
        return FiltroCatalogo.filtrar(getTodos(), texto, tipo, soloDisponibles);
    }

    /** Artículos de la página actual (lo que muestra la tabla del catálogo). */
    public Articulo[] getLista() {
        if (getTodos() == null) {
            return null;
        }
        List<Articulo> filtrados = getFiltrados();
        pagina = FiltroCatalogo.ajustarPagina(pagina, filtrados.size(), tamPagina);
        return FiltroCatalogo.pagina(filtrados, pagina, tamPagina).toArray(new Articulo[0]);
    }

    /* Acciones (regresan null: se queda en la misma vista) */
    public String filtrar() { pagina = 1; return null; }
    public String limpiar() {
        texto = ""; tipo = ""; soloDisponibles = false; pagina = 1;
        return null;
    }
    public String primera() { pagina = 1; return null; }
    public String anterior() { pagina = FiltroCatalogo.ajustarPagina(pagina - 1, getTotal(), tamPagina); return null; }
    public String siguiente() { pagina = FiltroCatalogo.ajustarPagina(pagina + 1, getTotal(), tamPagina); return null; }
    public String ultima() { pagina = getTotalPaginas(); return null; }

    /* Datos para la vista */
    public int getTotal() { return getFiltrados().size(); }
    public int getTotalPaginas() { return FiltroCatalogo.totalPaginas(getTotal(), tamPagina); }
    public boolean isHayAnterior() { return pagina > 1; }
    public boolean isHaySiguiente() { return pagina < getTotalPaginas(); }
    public List<String> getTipos() { return FiltroCatalogo.tipos(getTodos()); }
    public List<Integer> getTamanios() { return TAMANIOS; }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto == null ? "" : texto; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo == null ? "" : tipo; }
    public boolean isSoloDisponibles() { return soloDisponibles; }
    public void setSoloDisponibles(boolean soloDisponibles) { this.soloDisponibles = soloDisponibles; }
    public int getPagina() { return pagina; }
    public void setPagina(int pagina) { this.pagina = pagina; }
    public int getTamPagina() { return tamPagina; }
    public void setTamPagina(int tamPagina) { this.tamPagina = TAMANIOS.contains(tamPagina) ? tamPagina : 5; }
}
