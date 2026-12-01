package ordenamiento;

import modelo.CombinacionHorario;

/**
 * Criterio 4 (propio): menos clases después de las 5:00 p.m.
 * Se mide en minutos de clase posteriores a esa hora, así un bloque que cruza
 * las 5:00 p.m. solo cuenta la parte que queda después.
 */
public class MenosClasesDespuesDe5pm extends CriterioPorMetrica {

    public MenosClasesDespuesDe5pm() {
        super("Menos clases después de las 5:00 p.m.");
    }

    @Override
    protected double metrica(CombinacionHorario combinacion) {
        return MetricasHorario.minutosDespuesDe(combinacion, MetricasHorario.HORA_5PM);
    }
}
