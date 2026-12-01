package ordenamiento;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import modelo.BloqueHorario;
import modelo.CombinacionHorario;
import modelo.curso;

/**
 * Métricas de una combinación de horario. Son funciones puras: no modifican el
 * modelo ni guardan estado.
 *
 * SUPUESTO: horaInicio y horaFin de BloqueHorario son MINUTOS DESDE MEDIANOCHE
 * (07:30 = 450), igual que en las etapas de C y Racket. Si el Adapter usara otra
 * unidad, solo hay que ajustar aquí (HORA_5PM y los cálculos de minutos).
 */
public final class MetricasHorario {

    /** 5:00 p.m. en minutos desde medianoche. */
    public static final int HORA_5PM = 17 * 60;

    private MetricasHorario() {
    }

    /** Todos los bloques de todos los cursos de la combinación (lista nueva). */
    public static List<BloqueHorario> bloquesDe(CombinacionHorario combinacion) {
        List<BloqueHorario> bloques = new ArrayList<>();
        if (combinacion.Cursos() == null) {
            return bloques;
        }
        for (curso c : combinacion.Cursos()) {
            if (c.Horario() != null) {
                bloques.addAll(c.Horario());
            }
        }
        return bloques;
    }

    /** Bloques agrupados por día (mapa y listas nuevos, en orden de día estable). */
    private static Map<String, List<BloqueHorario>> bloquesPorDia(CombinacionHorario combinacion) {
        Map<String, List<BloqueHorario>> porDia = new TreeMap<>();
        for (BloqueHorario b : bloquesDe(combinacion)) {
            porDia.computeIfAbsent(b.getDia(), d -> new ArrayList<>()).add(b);
        }
        return porDia;
    }

    /** Cantidad de días distintos en que hay al menos una clase. */
    public static int diasActivos(CombinacionHorario combinacion) {
        return bloquesPorDia(combinacion).size();
    }

    /**
     * Total de minutos libres entre clases de un mismo día, sumado en todos los
     * días. Solo cuenta el espacio entre bloques: lo anterior a la primera clase
     * y lo posterior a la última no es hueco. Si dos bloques se traslapan, no
     * produce hueco.
     */
    public static int minutosDeHueco(CombinacionHorario combinacion) {
        int total = 0;
        for (List<BloqueHorario> delDia : bloquesPorDia(combinacion).values()) {
            delDia.sort(Comparator.comparingInt(BloqueHorario::getHoraInicio));
            int finActual = delDia.get(0).getHoraFin();
            for (int i = 1; i < delDia.size(); i++) {
                BloqueHorario b = delDia.get(i);
                if (b.getHoraInicio() > finActual) {
                    total += b.getHoraInicio() - finActual;
                }
                finActual = Math.max(finActual, b.getHoraFin());
            }
        }
        return total;
    }

    /**
     * Promedio, entre los días con clases, de la hora de la PRIMERA clase del día
     * (en minutos desde medianoche). Una combinación sin clases devuelve
     * Double.MAX_VALUE, para que quede al final en un orden ascendente.
     */
    public static double horaInicioPromedio(CombinacionHorario combinacion) {
        Map<String, List<BloqueHorario>> porDia = bloquesPorDia(combinacion);
        if (porDia.isEmpty()) {
            return Double.MAX_VALUE;
        }
        double suma = 0;
        for (List<BloqueHorario> delDia : porDia.values()) {
            int primera = Integer.MAX_VALUE;
            for (BloqueHorario b : delDia) {
                primera = Math.min(primera, b.getHoraInicio());
            }
            suma += primera;
        }
        return suma / porDia.size();
    }

    /** Minutos de clase que ocurren después de la hora dada (por ejemplo HORA_5PM). */
    public static int minutosDespuesDe(CombinacionHorario combinacion, int hora) {
        int total = 0;
        for (BloqueHorario b : bloquesDe(combinacion)) {
            int desde = Math.max(b.getHoraInicio(), hora);
            if (b.getHoraFin() > desde) {
                total += b.getHoraFin() - desde;
            }
        }
        return total;
    }
}
