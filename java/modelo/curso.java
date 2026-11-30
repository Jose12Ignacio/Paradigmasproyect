package modelo;

import java.util.List;
import com.google.gson.Gson;

public class curso {
    private final String codigo;
    private final String nombre;
    private final int grupo;
    private final List<BloqueHorario> horario;

    public curso(String codigo, String nombre, int grupo, List<BloqueHorario> horario) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.grupo = grupo;
        this.horario = horario;
    }

    public String Codigo() {
        return codigo;
    }

    public String Nombre() {
        return nombre;
    }

    public int Grupo() {
        return grupo;
    }

    public List<BloqueHorario> Horario() {
        return horario;
    }
}