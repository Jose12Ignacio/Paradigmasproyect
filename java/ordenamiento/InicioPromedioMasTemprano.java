package ordenamiento;

import modelo.CombinacionHorario;

/** Criterio 3: hora promedio de inicio más temprana (de menor a mayor). */
public class InicioPromedioMasTemprano extends CriterioPorMetrica {

    public InicioPromedioMasTemprano() {
        super("Hora de inicio más temprana");
    }

    @Override
    protected double metrica(CombinacionHorario combinacion) {
        return MetricasHorario.horaInicioPromedio(combinacion);
    }
}
