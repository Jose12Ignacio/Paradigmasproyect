package vista;

import modelo.BloqueHorario;
import modelo.CombinacionHorario;
import modelo.curso;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface EstrategiaOrdenamiento {
    Comparator<CombinacionHorario> comparador();

    static EstrategiaOrdenamiento desdeNombre(String nombreCriterio) {
        if (nombreCriterio == null) {
            return new MenosDiasStrategy();
        }
        return switch (nombreCriterio) {
            case "Menos días en el TEC" -> new MenosDiasStrategy();
            case "Menos huecos" -> new MenosHuecosStrategy();
            case "Hora promedio de inicio" -> new HoraPromedioInicioStrategy();
            case "Criterio del Grupo" -> new CriterioGrupoStrategy();
            default -> new MenosDiasStrategy();
        };
    }

    class MenosDiasStrategy implements EstrategiaOrdenamiento {
        @Override
        public Comparator<CombinacionHorario> comparador() {
            return Comparator.comparingInt(EstrategiaOrdenamiento::contarDias)
                    .thenComparingInt(EstrategiaOrdenamiento::contarHuecos)
                    .thenComparing(CombinacionHorario::Id);
        }
    }

    class MenosHuecosStrategy implements EstrategiaOrdenamiento {
        @Override
        public Comparator<CombinacionHorario> comparador() {
            return Comparator.comparingInt(EstrategiaOrdenamiento::contarHuecos)
                    .thenComparingInt(EstrategiaOrdenamiento::contarDias)
                    .thenComparing(CombinacionHorario::Id);
        }
    }

    class HoraPromedioInicioStrategy implements EstrategiaOrdenamiento {
        @Override
        public Comparator<CombinacionHorario> comparador() {
            return Comparator.comparingDouble(EstrategiaOrdenamiento::horaPromedioInicio)
                    .thenComparingInt(EstrategiaOrdenamiento::contarHuecos)
                    .thenComparing(CombinacionHorario::Id);
        }
    }

    class CriterioGrupoStrategy implements EstrategiaOrdenamiento {
        @Override
        public Comparator<CombinacionHorario> comparador() {
            // Criterio base del grupo: menor total de horas semanales y luego menor suma de números de grupo
            return Comparator.comparingInt(EstrategiaOrdenamiento::totalHorasSemanales)
                    .thenComparingInt(EstrategiaOrdenamiento::sumaNumerosGrupo)
                    .thenComparing(CombinacionHorario::Id);
        }
    }

    private static int contarDias(CombinacionHorario comb) {
        Set<String> dias = new HashSet<>();
        for (curso c : comb.Cursos()) {
            for (BloqueHorario b : c.Horario()) {
                if (b.getDia() != null && !b.getDia().isBlank()) {
                    dias.add(b.getDia().trim().toLowerCase());
                }
            }
        }
        return dias.size();
    }

    private static int contarHuecos(CombinacionHorario comb) {
        Map<String, List<int[]>> rangosPorDia = new HashMap<>();
        for (curso c : comb.Cursos()) {
            for (BloqueHorario b : c.Horario()) {
                if (b.getDia() != null && b.getHoraFin() > b.getHoraInicio()) {
                    String dia = b.getDia().trim().toLowerCase();
                    rangosPorDia.computeIfAbsent(dia, k -> new java.util.ArrayList<>())
                            .add(new int[]{b.getHoraInicio(), b.getHoraFin()});
                }
            }
        }

        int huecosTotales = 0;
        for (List<int[]> bloques : rangosPorDia.values()) {
            int minHora = Integer.MAX_VALUE;
            int maxHora = Integer.MIN_VALUE;
            Set<Integer> horasConClase = new HashSet<>();

            for (int[] rango : bloques) {
                minHora = Math.min(minHora, rango[0]);
                maxHora = Math.max(maxHora, rango[1]);
                for (int h = rango[0]; h < rango[1]; h++) {
                    horasConClase.add(h);
                }
            }

            if (minHora < maxHora) {
                int ventanaHoras = maxHora - minHora;
                huecosTotales += Math.max(0, ventanaHoras - horasConClase.size());
            }
        }
        return huecosTotales;
    }

    private static double horaPromedioInicio(CombinacionHorario comb) {
        int sumaHorasInicio = 0;
        int cantidadBloques = 0;
        for (curso c : comb.Cursos()) {
            for (BloqueHorario b : c.Horario()) {
                sumaHorasInicio += b.getHoraInicio();
                cantidadBloques++;
            }
        }
        return cantidadBloques == 0 ? Double.MAX_VALUE : (double) sumaHorasInicio / cantidadBloques;
    }

    private static int totalHorasSemanales(CombinacionHorario comb) {
        int total = 0;
        for (curso c : comb.Cursos()) {
            for (BloqueHorario b : c.Horario()) {
                total += Math.max(0, b.getHoraFin() - b.getHoraInicio());
            }
        }
        return total;
    }

    private static int sumaNumerosGrupo(CombinacionHorario comb) {
        int suma = 0;
        for (curso c : comb.Cursos()) {
            suma += c.Grupo();
        }
        return suma;
    }
}