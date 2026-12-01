package ordenamiento;

import modelo.CombinacionHorario;

/**
 * Base de los criterios que ordenan de menor a mayor según un número
 * (la "métrica"). Cada criterio concreto solo define qué se mide.
 *
 * Si dos combinaciones empatan, se desempata por id (numérico cuando se puede),
 * así el orden siempre es el mismo para los mismos datos.
 */
public abstract class CriterioPorMetrica implements CriterioOrdenamiento {

    private final String nombre;

    protected CriterioPorMetrica(String nombre) {
        this.nombre = nombre;
    }

    /** Valor a minimizar: la combinación con el valor menor va primero. */
    protected abstract double metrica(CombinacionHorario combinacion);

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public int compare(CombinacionHorario a, CombinacionHorario b) {
        int resultado = Double.compare(metrica(a), metrica(b));
        return resultado != 0 ? resultado : compararIds(a.Id(), b.Id());
    }

    static int compararIds(String a, String b) {
        try {
            return Long.compare(Long.parseLong(a), Long.parseLong(b));
        } catch (NumberFormatException e) {
            return a.compareTo(b);
        }
    }

    /** Permite mostrar el criterio directamente en un selector (JComboBox, ChoiceBox). */
    @Override
    public String toString() {
        return nombre;
    }
}
