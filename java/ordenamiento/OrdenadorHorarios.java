package ordenamiento;

import java.util.ArrayList;
import java.util.List;
import modelo.CombinacionHorario;

/**
 * Contexto del patrón Strategy.
 *
 * Guarda el criterio activo y ordena con él. El criterio se puede cambiar en
 * tiempo de ejecución con setCriterio(...), sin tocar el resto del programa.
 */
public class OrdenadorHorarios {

    private CriterioOrdenamiento criterio;

    public OrdenadorHorarios(CriterioOrdenamiento criterio) {
        this.criterio = validar(criterio);
    }

    public CriterioOrdenamiento getCriterio() {
        return criterio;
    }

    public void setCriterio(CriterioOrdenamiento criterio) {
        this.criterio = validar(criterio);
    }

    private static CriterioOrdenamiento validar(CriterioOrdenamiento criterio) {
        if (criterio == null) {
            throw new IllegalArgumentException("El criterio de ordenamiento no puede ser nulo");
        }
        return criterio;
    }

    /**
     * Devuelve una lista NUEVA ordenada con el criterio activo.
     * La lista recibida no se modifica.
     */
    public List<CombinacionHorario> ordenar(List<CombinacionHorario> combinaciones) {
        List<CombinacionHorario> copia = new ArrayList<>(combinaciones);
        copia.sort(criterio);
        return copia;
    }
}
