package modelo;

import java.util.List;

public abstract class CombinacionHorario {
    private final String id;
    private final List<curso> cursos;

    public CombinacionHorario(String id, List<curso> cursos) {
        this.id = id;
        this.cursos = cursos;
    }

    public String Id() {
        return id;
    }

    public List<curso> Cursos() {
        return cursos;
    }

    public abstract boolean esValida();
    public abstract String getEstadoDetalle();

    @Override
    public String toString() {
        return id + " — " + getEstadoDetalle();
    }

    public static class Valida extends CombinacionHorario {
        public Valida(String id, List<curso> cursos) {
            super(id, cursos);
        }

        @Override
        public boolean esValida() {
            return true;
        }

        @Override
        public String getEstadoDetalle() {
            return "Válida (" + Cursos().size() + " cursos)";
        }
    }

    public static class Rechazada extends CombinacionHorario {
        private final String razonRechazo;

        public Rechazada(String id, List<curso> cursos, String razonRechazo) {
            super(id, cursos);
            this.razonRechazo = razonRechazo;
        }

        public String getRazonRechazo() {
            return razonRechazo;
        }

        @Override
        public boolean esValida() {
            return false;
        }

        @Override
        public String getEstadoDetalle() {
            return "Rechazada (" + razonRechazo + ")";
        }
    }
}