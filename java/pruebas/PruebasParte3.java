import java.awt.EventQueue;
import java.util.List;
import modelo.BloqueHorario;
import modelo.CombinacionHorario;
import modelo.curso;
import vista.EstrategiaOrdenamiento;
import vista.VentanaPrincipal;

public class PruebasParte3 {

    private static int fallos = 0;
    private static int total = 0;

    private static void verificar(String nombrePrueba, boolean condicion) {
        total++;
        if (condicion) {
            System.out.println("[OK]   " + nombrePrueba);
        } else {
            fallos++;
            System.out.println("[FALLO] " + nombrePrueba);
        }
    }

    public static void main(String[] args) {
        pruebaEstrategiasOrdenamiento();
        pruebaCombinacionesValidasYRechazadas();
        pruebaVentanaPrincipal();

        System.out.println("\nResumen: " + (total - fallos) + "/" + total + " pruebas exitosas.");
        if (fallos > 0) {
            System.exit(1);
        }
    }

    private static void pruebaEstrategiasOrdenamiento() {
        curso cDias = new curso("CE1106", "Paradigmas", 1, List.of(
                new BloqueHorario("Lunes", 8, 10),
                new BloqueHorario("Martes", 8, 10)
        ));
        curso cHueco = new curso("MA2104", "Cálculo", 2, List.of(
                new BloqueHorario("Lunes", 11, 13),
                new BloqueHorario("Miércoles", 7, 9),
                new BloqueHorario("Viernes", 7, 9)
        ));
        curso cTarde = new curso("EL2207", "Electrónica", 3, List.of(
                new BloqueHorario("Jueves", 14, 16)
        ));
        curso cVacio = new curso("SE1101", "Ambiente", 1, List.of());

        // Comb 1: 2 días (Lun, Mar), 0 huecos, inicio prom 8.0, suma grupos = 1
        CombinacionHorario comb1 = new CombinacionHorario.Valida("COMB-1", List.of(cDias));
        // Comb 2: 3 días (Lun, Mié, Vie), 1 hueco el lunes (10-11), inicio prom 8.33, suma grupos = 2
        CombinacionHorario comb2 = new CombinacionHorario.Valida("COMB-2", List.of(cHueco));
        // Comb 3: 1 día (Jue), 0 huecos, inicio prom 14.0, suma grupos = 3
        CombinacionHorario comb3 = new CombinacionHorario.Valida("COMB-3", List.of(cTarde));
        // Comb 4: sin bloques horarios
        CombinacionHorario combSinBloques = new CombinacionHorario.Valida("COMB-VACIA", List.of(cVacio));

        List<CombinacionHorario> base = new java.util.ArrayList<>(List.of(comb3, comb2, comb1, combSinBloques));

        // 1. Menos días en el TEC
        List<CombinacionHorario> porDias = new java.util.ArrayList<>(base);
        porDias.sort(EstrategiaOrdenamiento.desdeNombre("Menos días en el TEC").comparador());
        verificar("Menos días: primero COMB-VACIA (0 días)", porDias.get(0).Id().equals("COMB-VACIA"));
        verificar("Menos días: segundo COMB-3 (1 día)", porDias.get(1).Id().equals("COMB-3"));
        verificar("Menos días: tercero COMB-1 (2 días)", porDias.get(2).Id().equals("COMB-1"));

        // 2. Menos huecos
        List<CombinacionHorario> porHuecos = new java.util.ArrayList<>(base);
        porHuecos.sort(EstrategiaOrdenamiento.desdeNombre("Menos huecos").comparador());
        verificar("Menos huecos: COMB-2 (1 hueco) queda al final de las válidas",
                porHuecos.get(3).Id().equals("COMB-2"));

        // 3. Hora promedio de inicio (menor a mayor)
        List<CombinacionHorario> porInicio = new java.util.ArrayList<>(base);
        porInicio.sort(EstrategiaOrdenamiento.desdeNombre("Hora promedio de inicio").comparador());
        verificar("Hora inicio: COMB-1 (8.0) antes que COMB-2 (8.33)",
                porInicio.indexOf(comb1) < porInicio.indexOf(comb2));
        verificar("Hora inicio: COMB-2 (8.33) antes que COMB-3 (14.0)",
                porInicio.indexOf(comb2) < porInicio.indexOf(comb3));

        // 4. Criterio del Grupo
        List<CombinacionHorario> porGrupo = new java.util.ArrayList<>(base);
        porGrupo.sort(EstrategiaOrdenamiento.desdeNombre("Criterio del Grupo").comparador());
        verificar("Criterio del Grupo: ordena ascendente por horas/grupo",
                porGrupo.get(0).Id().equals("COMB-VACIA") && porGrupo.get(1).Id().equals("COMB-1"));
    }

    private static void pruebaCombinacionesValidasYRechazadas() {
        curso c1 = new curso("CE1106", "Paradigmas", 1, List.of(new BloqueHorario("Lunes", 7, 9)));
        CombinacionHorario valida = new CombinacionHorario.Valida("V-01", List.of(c1));
        CombinacionHorario rechazada = new CombinacionHorario.Rechazada(
                "R-01", List.of(c1), "Choque de horario en lunes"
        );

        verificar("Combinación válida reporta esValida() == true", valida.esValida());
        verificar("Combinación rechazada reporta esValida() == false", !rechazada.esValida());
        verificar("Combinación rechazada conserva motivo en getEstadoDetalle()",
                rechazada.getEstadoDetalle().contains("Choque de horario en lunes"));
    }

    private static void pruebaVentanaPrincipal() {
        curso c1 = new curso("CE1106", "Paradigmas", 1, List.of(new BloqueHorario("Martes", 9, 11)));
        CombinacionHorario inicial = new CombinacionHorario.Valida("INIT-1", List.of(c1));
        CombinacionHorario actualizada = new CombinacionHorario.Rechazada("UPD-1", List.of(c1), "Sin cupo");

        try {
            EventQueue.invokeAndWait(() -> {
                VentanaPrincipal vp = new VentanaPrincipal(List.of(inicial));
                vp.actualizarCombinaciones(List.of(actualizada));
                vp.establecerYOrdenarCombinaciones(List.of(inicial, actualizada));
                vp.dispose();
            });
            verificar("VentanaPrincipal instancia y actualiza combinaciones sin excepción", true);
        } catch (Exception e) {
            verificar("VentanaPrincipal instancia y actualiza combinaciones sin excepción", false);
        }
    }
}