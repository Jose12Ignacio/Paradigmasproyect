package ordenamiento;

import modelo.CombinacionHorario;

/** Criterio 2: menos horas hueco entre clases de un mismo día. */
public class MenosHuecos extends CriterioPorMetrica {

    public MenosHuecos() {
        super("Menos huecos entre clases");
    }

    @Override
    protected double metrica(CombinacionHorario combinacion) {
        return MetricasHorario.minutosDeHueco(combinacion);
    }
}
