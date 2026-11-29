package modelo;

public class BloqueHorario {
    private final String dia;
    private final int horaInicio;
    private final int horaFin;

    public BloqueHorario(String dia, int horaInicio, int horaFin) {
        this.dia = dia;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public String getDia() {
        return dia;
    }

    public int getHoraInicio() {
        return horaInicio;
    }

    public int getHoraFin() {
        return horaFin;
    }
}