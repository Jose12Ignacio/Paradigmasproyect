package ordenamiento;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Lista de los criterios disponibles, en el orden en que deben aparecer en el
 * selector de la interfaz. Cada llamada crea instancias nuevas.
 */
public final class CatalogoCriterios {

    private CatalogoCriterios() {
    }

    public static List<CriterioOrdenamiento> todos() {
        return Collections.unmodifiableList(Arrays.<CriterioOrdenamiento>asList(
                new MenosDiasPresenciales(),
                new MenosHuecos(),
                new InicioPromedioMasTemprano(),
                new MenosClasesDespuesDe5pm()));
    }
}
