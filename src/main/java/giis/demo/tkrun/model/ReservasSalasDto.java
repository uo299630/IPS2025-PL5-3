package giis.demo.tkrun.model;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO para representar una reserva de sala con información completa
 */
public class ReservasSalasDto {
    private int idReservaSala;
    private int idSala;
    private String nombreSala;
    private int idActividad;
    private String nombreActividad;
    private LocalDate fechaIni;
    private LocalDate fechaFin;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String dniSolicitante;
    private String estado;

    public ReservasSalasDto(int idReservaSala, int idSala, String nombreSala, int idActividad, String nombreActividad,
                             LocalDate fechaIni, LocalDate fechaFin, LocalTime horaInicio, LocalTime horaFin,
                             String dniSolicitante, String estado) {
        this.idReservaSala = idReservaSala;
        this.idSala = idSala;
        this.nombreSala = nombreSala;
        this.idActividad = idActividad;
        this.nombreActividad = nombreActividad;
        this.fechaIni = fechaIni;
        this.fechaFin = fechaFin;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.dniSolicitante = dniSolicitante;
        this.estado = estado;
    }

    // Getters y setters
    public int getIdReservaSala() {
        return idReservaSala;
    }

    public void setIdReservaSala(int idReservaSala) {
        this.idReservaSala = idReservaSala;
    }

    public int getIdSala() {
        return idSala;
    }

    public void setIdSala(int idSala) {
        this.idSala = idSala;
    }

    public String getNombreSala() {
        return nombreSala;
    }

    public void setNombreSala(String nombreSala) {
        this.nombreSala = nombreSala;
    }

    public int getIdActividad() {
        return idActividad;
    }

    public void setIdActividad(int idActividad) {
        this.idActividad = idActividad;
    }

    public String getNombreActividad() {
        return nombreActividad;
    }

    public void setNombreActividad(String nombreActividad) {
        this.nombreActividad = nombreActividad;
    }

    public LocalDate getFechaIni() {
        return fechaIni;
    }

    public void setFechaIni(LocalDate fechaIni) {
        this.fechaIni = fechaIni;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    public String getDniSolicitante() {
        return dniSolicitante;
    }

    public void setDniSolicitante(String dniSolicitante) {
        this.dniSolicitante = dniSolicitante;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "ReservasSalasDTO{" +
                "idReservaSala=" + idReservaSala +
                ", idSala=" + idSala +
                ", nombreSala='" + nombreSala + '\'' +
                ", idActividad=" + idActividad +
                ", nombreActividad='" + nombreActividad + '\'' +
                ", fechaIni=" + fechaIni +
                ", fechaFin=" + fechaFin +
                ", horaInicio=" + horaInicio +
                ", horaFin=" + horaFin +
                ", dniSolicitante='" + dniSolicitante + '\'' +
                ", estado='" + estado + '\'' +
                '}';
    }
}