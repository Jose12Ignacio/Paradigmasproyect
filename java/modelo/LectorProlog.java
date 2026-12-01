package modelo;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LectorProlog {

    private static class InfoCurso {
        String nombre;
        Map<Integer, List<BloqueHorario>> horariosPorGrupo = new HashMap<>();
    }

    public static List<CombinacionHorario> cargarDatos(String rutaResultadoProlog, String rutaCatalogoC) {
        List<CombinacionHorario> combinaciones = new ArrayList<>();
        Gson gson = new Gson();
        Map<String, InfoCurso> catalogoC = new HashMap<>();

        // 1. Leer catálogo de C
        try (FileReader reader = new FileReader(rutaCatalogoC)) {
            JsonObject catalogoJson = gson.fromJson(reader, JsonObject.class);
            JsonArray cursosArray = catalogoJson.getAsJsonArray("cursos");

            for (int i = 0; i < cursosArray.size(); i++) {
                JsonObject cursoJson = cursosArray.get(i).getAsJsonObject();
                InfoCurso info = new InfoCurso();
                info.nombre = cursoJson.get("nombre").getAsString();

                JsonArray gruposArray = cursoJson.getAsJsonArray("grupos");
                for (int j = 0; j < gruposArray.size(); j++) {
                    JsonObject grupoJson = gruposArray.get(j).getAsJsonObject();
                    int numGrupo = grupoJson.get("numero").getAsInt();
                    
                    List<BloqueHorario> bloques = new ArrayList<>();
                    JsonArray horariosArray = grupoJson.getAsJsonArray("horarios");
                    for (int k = 0; k < horariosArray.size(); k++) {
                        JsonObject h = horariosArray.get(k).getAsJsonObject();
                        String diaCompleto = traducirDia(h.get("dia").getAsString());
                        
                        // --- CÁLCULO EN MINUTOS DESDE MEDIANOCHE ---
                        String hiStr = h.get("hora_inicio").getAsString();
                        String hfStr = h.get("hora_fin").getAsString();
                        
                        String[] inicioParts = hiStr.split(":");
                        int hi = Integer.parseInt(inicioParts[0]) * 60 + Integer.parseInt(inicioParts[1]);
                        
                        String[] finParts = hfStr.split(":");
                        int hf = Integer.parseInt(finParts[0]) * 60 + Integer.parseInt(finParts[1]);
                        
                        bloques.add(new BloqueHorario(diaCompleto, hi, hf));
                    }
                    info.horariosPorGrupo.put(numGrupo, bloques);
                }
                catalogoC.put(cursoJson.get("codigo").getAsString(), info);
            }
        } catch (Exception e) {
            System.err.println("Error leyendo el catálogo de C: " + e.getMessage());
            return combinaciones;
        }

        // 2. Leer resultados de Prolog
        try (FileReader reader = new FileReader(rutaResultadoProlog)) {
            JsonObject prologJson = gson.fromJson(reader, JsonObject.class);
            JsonArray resultadosArray = prologJson.getAsJsonArray("resultados");

            for (int i = 0; i < resultadosArray.size(); i++) {
                JsonObject res = resultadosArray.get(i).getAsJsonObject();
                String id = res.get("id").getAsString();
                boolean cumple = res.get("cumple").getAsBoolean();
                JsonArray cursosArray = res.getAsJsonArray("cursos");
                
                // Usamos List<curso> como definió el compañero originalmente
                List<curso> cursosCombinacion = new ArrayList<>();

                for (int j = 0; j < cursosArray.size(); j++) {
                    JsonObject cursoJson = cursosArray.get(j).getAsJsonObject();
                    String codigo = cursoJson.get("curso").getAsString();
                    int numGrupo = cursoJson.get("grupo").getAsInt();

                    InfoCurso info = catalogoC.get(codigo);
                    if (info != null) {
                        List<BloqueHorario> horarios = info.horariosPorGrupo.getOrDefault(numGrupo, new ArrayList<>());
                        // Instanciamos el curso con los 4 parámetros
                        cursosCombinacion.add(new curso(codigo, info.nombre, numGrupo, horarios));
                    }
                }

                if (cumple) {
                    combinaciones.add(new CombinacionHorario.Valida(id, cursosCombinacion));
                } else {
                    String razon = res.get("razon").getAsString();
                    combinaciones.add(new CombinacionHorario.Rechazada(id, cursosCombinacion, razon));
                }
            }
        } catch (Exception e) {
            System.err.println("Error leyendo los resultados de Prolog: " + e.getMessage());
        }

        return combinaciones;
    }

    private static String traducirDia(String diaAbrev) {
        return switch (diaAbrev.toUpperCase()) {
            case "L" -> "Lunes";
            case "K" -> "Martes";
            case "M" -> "Miércoles";
            case "J" -> "Jueves";
            case "V" -> "Viernes";
            case "S" -> "Sábado";
            default -> diaAbrev;
        };
    }
}