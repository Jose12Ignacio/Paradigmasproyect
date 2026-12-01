package modelo;

import java.util.List;

public class grupo {
    private final curso cursoAsignado;
    private final int numeroGrupo;
    private final List<BloqueHorario> bloques;

    public grupo(curso cursoAsignado, int numeroGrupo, List<BloqueHorario> bloques) {
        this.cursoAsignado = cursoAsignado;
        this.numeroGrupo = numeroGrupo;
        this.bloques = bloques;
    }

    public curso Curso() {
        return cursoAsignado;
    }

    public int NumeroGrupo() {
        return numeroGrupo;
    }

    public List<BloqueHorario> Bloques() {
        return bloques;
    }
}