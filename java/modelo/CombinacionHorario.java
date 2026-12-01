package modelo;

import java.util.List;

public abstract class CombinacionHorario {
    private final String id;
    private final List<Grupo> grupos;

    public CombinacionHorario(String id, List<Grupo> grupos) {
        this.id = id;
        this.grupos = grupos;
    }

    public String getId() { return id; }
    public List<Grupo> getGrupos() { return grupos; }

    public abstract boolean esValida();
    public abstract String getEstadoDetalle();

    @Override
    public String toString() {
        return id + " — " + getEstadoDetalle();
    }

    public static class Valida extends CombinacionHorario {
        public Valida(String id, List<Grupo> grupos) { super(id, grupos); }
        @Override public boolean esValida() { return true; }
        @Override public String getEstadoDetalle() { return "Válida (" + getGrupos().size() + " cursos)"; }
    }

    public static class Rechazada extends CombinacionHorario {
        private final String razonRechazo;
        public Rechazada(String id, List<Grupo> grupos, String razonRechazo) {
            super(id, grupos);
            this.razonRechazo = razonRechazo;
        }
        public String getRazonRechazo() { return razonRechazo; }
        @Override public boolean esValida() { return false; }
        @Override public String getEstadoDetalle() { return "Rechazada (" + razonRechazo + ")"; }
    }
}