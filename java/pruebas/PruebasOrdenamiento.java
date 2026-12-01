package pruebas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import modelo.BloqueHorario;
import modelo.CombinacionHorario;
import modelo.curso;
import ordenamiento.CatalogoCriterios;
import ordenamiento.CriterioOrdenamiento;
import ordenamiento.InicioPromedioMasTemprano;
import ordenamiento.MenosClasesDespuesDe5pm;
import ordenamiento.MenosDiasPresenciales;
import ordenamiento.MenosHuecos;
import ordenamiento.MetricasHorario;
import ordenamiento.OrdenadorHorarios;

/**
 * Pruebas del paquete ordenamiento, sin librerias externas.
 * Desde la carpeta java/:
 *     javac -encoding UTF-8 -d out modelo/*.java ordenamiento/*.java pruebas/*.java
 *     java -cp out pruebas.PruebasOrdenamiento
 * Termina con codigo 1 si alguna prueba falla.
 */
public class PruebasOrdenamiento {

    private static int pruebas = 0;
    private static int fallos = 0;

    // ---- utilidades para armar datos (horas en minutos desde medianoche) ----

    private static int h(int hora, int minuto) {
        return hora * 60 + minuto;
    }

    private static BloqueHorario b(String dia, int inicio, int fin) {
        return new BloqueHorario(dia, inicio, fin);
    }

    private static curso c(String codigo, BloqueHorario... bloques) {
        return new curso(codigo, "Curso " + codigo, 1, Arrays.asList(bloques));
    }

    private static CombinacionHorario valida(String id, curso... cursos) {
        return new CombinacionHorario.Valida(id, Arrays.asList(cursos));
    }

    private static void verificar(boolean condicion, String descripcion) {
        pruebas++;
        if (!condicion) {
            fallos++;
            System.out.println("  FALLA: " + descripcion);
        }
    }

    private static List<String> ids(List<CombinacionHorario> lista) {
        List<String> ids = new ArrayList<>();
        for (CombinacionHorario x : lista) {
            ids.add(x.Id());
        }
        return ids;
    }

    // ---- datos: cada combinacion mide distinto en cada criterio ----

    // 1: L y K de 8:00 a 12:00 sin huecos            -> 2 dias, 0 hueco, inicio 480, 0 tarde
    private static final CombinacionHorario A = valida("1",
            c("X", b("L", h(8, 0), h(10, 0)), b("K", h(8, 0), h(10, 0))),
            c("Y", b("L", h(10, 0), h(12, 0)), b("K", h(10, 0), h(12, 0))));
    // 2: tres dias distintos, una clase cada uno       -> 3 dias, 0 hueco, inicio 480, 0 tarde
    private static final CombinacionHorario B = valida("2",
            c("X", b("L", h(8, 0), h(10, 0))),
            c("Y", b("M", h(8, 0), h(10, 0))),
            c("Z", b("J", h(8, 0), h(10, 0))));
    // 3: un solo dia con 4 horas de hueco               -> 1 dia, 240 hueco, inicio 420, 0 tarde
    private static final CombinacionHorario C = valida("3",
            c("X", b("L", h(7, 0), h(9, 0))),
            c("Y", b("L", h(13, 0), h(15, 0))));
    // 4: clases de noche                                -> 2 dias, 0 hueco, inicio 1050, 240 tarde
    private static final CombinacionHorario D = valida("4",
            c("X", b("L", h(17, 0), h(19, 0))),
            c("Y", b("K", h(18, 0), h(20, 0))));

    private static final List<CombinacionHorario> TODAS = Arrays.asList(D, B, C, A);

    public static void main(String[] args) {
        metricas();
        ordenPorCadaCriterio();
        empatesYDeterminismo();
        cambioDinamicoDeEstrategia();
        casosBorde();
        catalogo();

        System.out.println(pruebas + " verificaciones, " + fallos + " fallas");
        if (fallos > 0) {
            System.exit(1);
        }
    }

    private static void metricas() {
        System.out.println("Metricas");
        verificar(MetricasHorario.diasActivos(A) == 2, "dias activos de A = 2");
        verificar(MetricasHorario.diasActivos(B) == 3, "dias activos de B = 3");
        verificar(MetricasHorario.diasActivos(C) == 1, "dias activos de C = 1");
        verificar(MetricasHorario.minutosDeHueco(A) == 0, "hueco de A = 0 (clases seguidas)");
        verificar(MetricasHorario.minutosDeHueco(C) == 240, "hueco de C = 240");
        verificar(MetricasHorario.horaInicioPromedio(C) == 420.0, "inicio promedio de C = 7:00");
        verificar(MetricasHorario.horaInicioPromedio(A) == 480.0, "inicio promedio de A = 8:00");
        verificar(MetricasHorario.horaInicioPromedio(D) == 1050.0, "inicio promedio de D = 17:30");
        verificar(MetricasHorario.minutosDespuesDe(D, MetricasHorario.HORA_5PM) == 240, "D tiene 240 min despues de las 5 p.m.");
        verificar(MetricasHorario.minutosDespuesDe(A, MetricasHorario.HORA_5PM) == 0, "A no tiene clases despues de las 5 p.m.");
    }

    private static void ordenPorCadaCriterio() {
        System.out.println("Orden por cada criterio");
        verificar(ids(new OrdenadorHorarios(new MenosDiasPresenciales()).ordenar(TODAS)).equals(Arrays.asList("3", "1", "4", "2")),
                "menos dias: 3, 1, 4, 2 (empate 1 y 4 se desempata por id)");
        verificar(ids(new OrdenadorHorarios(new MenosHuecos()).ordenar(TODAS)).equals(Arrays.asList("1", "2", "4", "3")),
                "menos huecos: 1, 2, 4, 3");
        verificar(ids(new OrdenadorHorarios(new InicioPromedioMasTemprano()).ordenar(TODAS)).equals(Arrays.asList("3", "1", "2", "4")),
                "inicio mas temprano: 3, 1, 2, 4");
        verificar(ids(new OrdenadorHorarios(new MenosClasesDespuesDe5pm()).ordenar(TODAS)).equals(Arrays.asList("1", "2", "3", "4")),
                "menos clases despues de las 5 p.m.: 1, 2, 3, 4");
    }

    private static void empatesYDeterminismo() {
        System.out.println("Empates");
        // mismas metricas, ids "10" y "2": el orden numerico pone "2" antes que "10"
        CombinacionHorario diez = valida("10", c("X", b("L", h(8, 0), h(10, 0))));
        CombinacionHorario dos = valida("2", c("X", b("L", h(8, 0), h(10, 0))));
        List<CombinacionHorario> orden = new OrdenadorHorarios(new MenosDiasPresenciales()).ordenar(Arrays.asList(diez, dos));
        verificar(ids(orden).equals(Arrays.asList("2", "10")), "empate: id 2 antes que id 10 (orden numerico)");

        List<String> primera = ids(new OrdenadorHorarios(new MenosHuecos()).ordenar(TODAS));
        List<String> segunda = ids(new OrdenadorHorarios(new MenosHuecos()).ordenar(Arrays.asList(A, C, D, B)));
        verificar(primera.equals(segunda), "el resultado no depende del orden de entrada");
    }

    private static void cambioDinamicoDeEstrategia() {
        System.out.println("Patron Strategy");
        OrdenadorHorarios ordenador = new OrdenadorHorarios(new MenosDiasPresenciales());
        List<String> porDias = ids(ordenador.ordenar(TODAS));
        ordenador.setCriterio(new MenosHuecos());
        List<String> porHuecos = ids(ordenador.ordenar(TODAS));
        verificar(!porDias.equals(porHuecos), "al cambiar el criterio cambia el resultado");
        verificar(ordenador.getCriterio() instanceof MenosHuecos, "el contexto guarda el criterio nuevo");

        List<CombinacionHorario> entrada = new ArrayList<>(TODAS);
        List<CombinacionHorario> salida = ordenador.ordenar(entrada);
        verificar(entrada.equals(TODAS), "ordenar no modifica la lista recibida");
        verificar(salida != entrada, "ordenar devuelve una lista nueva");

        boolean lanzo = false;
        try {
            ordenador.setCriterio(null);
        } catch (IllegalArgumentException e) {
            lanzo = true;
        }
        verificar(lanzo, "un criterio nulo se rechaza");
    }

    private static void casosBorde() {
        System.out.println("Casos borde");
        // bloques traslapados el mismo dia: solo cuenta el hueco real de 11:00 a 12:00
        CombinacionHorario traslape = valida("t",
                c("X", b("L", h(8, 0), h(10, 0)), b("L", h(9, 0), h(11, 0))),
                c("Y", b("L", h(12, 0), h(13, 0))));
        verificar(MetricasHorario.minutosDeHueco(traslape) == 60, "bloques traslapados: hueco = 60");

        // un bloque que cruza las 5 p.m. solo cuenta lo que queda despues
        CombinacionHorario cruza = valida("c", c("X", b("L", h(16, 0), h(18, 0))));
        verificar(MetricasHorario.minutosDespuesDe(cruza, MetricasHorario.HORA_5PM) == 60, "bloque 16:00-18:00: 60 min despues de las 5 p.m.");

        // combinacion sin clases: metricas en cero y queda al final por hora de inicio
        CombinacionHorario vacia = valida("v");
        verificar(MetricasHorario.diasActivos(vacia) == 0, "sin clases: 0 dias");
        verificar(MetricasHorario.minutosDeHueco(vacia) == 0, "sin clases: 0 hueco");
        verificar(MetricasHorario.horaInicioPromedio(vacia) == Double.MAX_VALUE, "sin clases: inicio promedio maximo");
        List<CombinacionHorario> lista = new OrdenadorHorarios(new InicioPromedioMasTemprano()).ordenar(Arrays.asList(vacia, A));
        verificar(ids(lista).equals(Arrays.asList("1", "v")), "la combinacion sin clases queda al final");

        // curso sin horario (por ejemplo, sin grupos con horario) no rompe nada
        CombinacionHorario sinHorario = new CombinacionHorario.Valida("s",
                Arrays.asList(new curso("CI-0205", "Prueba de ingles", 1, null)));
        verificar(MetricasHorario.diasActivos(sinHorario) == 0, "curso con horario nulo: 0 dias");

        // las rechazadas tambien se ordenan (polimorfismo sobre CombinacionHorario)
        CombinacionHorario rechazada = new CombinacionHorario.Rechazada("r",
                Arrays.asList(c("X", b("L", h(7, 0), h(9, 0)))), "balance_carreras");
        List<CombinacionHorario> mezcla = new OrdenadorHorarios(new InicioPromedioMasTemprano()).ordenar(Arrays.asList(A, rechazada));
        verificar(ids(mezcla).equals(Arrays.asList("r", "1")), "validas y rechazadas se ordenan juntas");
    }

    private static void catalogo() {
        System.out.println("Catalogo de criterios");
        List<CriterioOrdenamiento> criterios = CatalogoCriterios.todos();
        verificar(criterios.size() == 4, "hay 4 criterios");
        List<String> nombres = new ArrayList<>();
        for (CriterioOrdenamiento k : criterios) {
            nombres.add(k.getNombre());
        }
        verificar(new java.util.HashSet<>(nombres).size() == 4, "los 4 nombres son distintos");
        verificar(criterios.get(0).toString().equals(criterios.get(0).getNombre()), "toString devuelve el nombre (para el selector)");
    }
}
