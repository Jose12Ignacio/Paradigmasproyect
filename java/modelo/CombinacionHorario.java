
package modelo;

import java.util.List;

public abstract class CombinacionHorario {
    private final String id;
    private final List<Curso> cursos;

    public CombinacionHorario(String id, List<Curso> cursos) {
        this.id = id;
        this.cursos = cursos;
    }

    public String getId() {
        return id;
    }

    public List<Curso> getCursos() {
        return cursos;
    }

    public abstract boolean esValida();
    public abstract String getEstadoDetalle();

    @Override
    public String toString() {
        return id + " — " + getEstadoDetalle();
    }
}

class CombinacionValida extends CombinacionHorario {
    public CombinacionValida(String id, List<Curso> cursos) {
        super(id, cursos);
    }

    @Override
    public boolean esValida() {
        return true;
    }

    @Override
    public String getEstadoDetalle() {
        return "Válida (" + getCursos().size() + " cursos)";
    }
}

class CombinacionRechazada extends CombinacionHorario {
    private final String razonRechazo;

    public CombinacionRechazada(String id, List<Curso> cursos, String razonRechazo) {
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