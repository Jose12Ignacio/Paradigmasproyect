package modelo;

import java.util.List;

public class Grupo {
    private final Curso curso;
    private final int numero;
    private final List<BloqueHorario> bloques;

    public Grupo(Curso curso, int numero, List<BloqueHorario> bloques) {
        this.curso = curso;
        this.numero = numero;
        this.bloques = bloques;
    }

    public Curso getCurso() {
        return curso;
    }

    public int getNumero() {
        return numero;
    }

    public List<BloqueHorario> getBloques() {
        return bloques;
    }
}