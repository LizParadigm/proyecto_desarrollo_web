package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

/**
 * Filtrado y paginación del catálogo (Fase 3).
 * Trabaja en memoria sobre el resultado de Articulo.buscarTodos(), así no se
 * modifica el acceso a datos heredado ni se agregan consultas SQL concatenadas.
 */
public final class FiltroCatalogo {

    private FiltroCatalogo() {
    }

    /**
     * Devuelve los artículos que cumplen todos los criterios.
     * @param articulos lista completa (puede ser null)
     * @param texto se busca, sin distinguir mayúsculas, en clave, nombre, marca y descripción; vacío = sin filtro
     * @param tipo categoría exacta; vacío = todas
     * @param soloDisponibles true = solo artículos publicados y con existencia (isDisponible)
     */
    public static List<Articulo> filtrar(Articulo[] articulos, String texto, String tipo, boolean soloDisponibles) {
        List<Articulo> ret = new ArrayList<Articulo>();
        if (articulos == null) {
            return ret;
        }
        String t = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        for (Articulo a : articulos) {
            if (!t.isEmpty() && !contiene(a, t)) {
                continue;
            }
            if (tipo != null && !tipo.isEmpty() && !tipo.equals(a.getTipo())) {
                continue;
            }
            if (soloDisponibles && !a.isDisponible()) {
                continue;
            }
            ret.add(a);
        }
        return ret;
    }

    private static boolean contiene(Articulo a, String t) {
        for (String campo : new String[] {a.getClave(), a.getNombre(), a.getMarca(), a.getDescripcion()}) {
            if (campo != null && campo.toLowerCase(Locale.ROOT).contains(t)) {
                return true;
            }
        }
        return false;
    }

    /** Número de páginas para un total de elementos; siempre al menos 1. */
    public static int totalPaginas(int total, int tamPagina) {
        if (tamPagina < 1 || total <= 0) {
            return 1;
        }
        return (total + tamPagina - 1) / tamPagina;
    }

    /** Ajusta una página al rango válido 1..totalPaginas. */
    public static int ajustarPagina(int pagina, int total, int tamPagina) {
        int max = totalPaginas(total, tamPagina);
        return Math.max(1, Math.min(pagina, max));
    }

    /** Devuelve los elementos de la página indicada (empieza en 1). */
    public static <T> List<T> pagina(List<T> lista, int pagina, int tamPagina) {
        if (lista == null || lista.isEmpty() || tamPagina < 1) {
            return Collections.emptyList();
        }
        int p = ajustarPagina(pagina, lista.size(), tamPagina);
        int desde = (p - 1) * tamPagina;
        int hasta = Math.min(desde + tamPagina, lista.size());
        return new ArrayList<T>(lista.subList(desde, hasta));
    }

    /** Categorías distintas, ordenadas, para el combo de filtro. */
    public static List<String> tipos(Articulo[] articulos) {
        TreeSet<String> set = new TreeSet<String>();
        if (articulos != null) {
            for (Articulo a : articulos) {
                if (a.getTipo() != null && !a.getTipo().isEmpty()) {
                    set.add(a.getTipo());
                }
            }
        }
        return new ArrayList<String>(set);
    }
}
