package ordenamiento;

import java.util.Comparator;
import modelo.CombinacionHorario;

/**
 * Estrategia de ordenamiento (patrón Strategy).
 *
 * Cada implementación decide cómo se comparan dos combinaciones de horario.
 * Extiende Comparator para poder usarse directamente con List.sort(...).
 */
public interface CriterioOrdenamiento extends Comparator<CombinacionHorario> {

    /** Nombre que se muestra al usuario (por ejemplo, en el selector de la interfaz). */
    String getNombre();
}
