package modelo;

import java.util.List;

public class Grupo {
    private final Curso curso;
    private final int numeroGrupo;
    private final List<BloqueHorario> bloques;

    public Grupo(Curso curso, int numeroGrupo, List<BloqueHorario> bloques) {
        this.curso = curso;
        this.numeroGrupo = numeroGrupo;
        this.bloques = bloques;
    }

    public Curso getCurso() {
        return curso;
    }

    public int getNumeroGrupo() {
        return numeroGrupo;
    }

    public List<BloqueHorario> getBloques() {
        return bloques;
    }
}