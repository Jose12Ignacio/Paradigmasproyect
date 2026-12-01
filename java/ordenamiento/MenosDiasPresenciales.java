package ordenamiento;

import modelo.CombinacionHorario;

/** Criterio 1: menos días presenciales en el TEC. */
public class MenosDiasPresenciales extends CriterioPorMetrica {

    public MenosDiasPresenciales() {
        super("Menos días en el TEC");
    }

    @Override
    protected double metrica(CombinacionHorario combinacion) {
        return MetricasHorario.diasActivos(combinacion);
    }
}
