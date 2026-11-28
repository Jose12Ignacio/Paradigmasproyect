package modelo;

import java.util.List;

public class Curso {
    private final String codigo;
    private final String nombre;
    private final int grupo;
    private final List<BloqueHorario> horario;

    public Curso(String codigo, String nombre, int grupo, List<BloqueHorario> horario) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.grupo = grupo;
        this.horario = horario;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getGrupo() {
        return grupo;
    }

    public List<BloqueHorario> getHorario() {
        return horario;
    }
}