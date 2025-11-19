package giis.demo.tkrun.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AvisoDto {

    public int idAviso;

    public String dniSolicitante;
    public String telefono;

    public int idActividad;

    // CAMBIO_GLOBAL, CANCELACION_DIA, OTRO
    public String tipoAviso;

    public LocalDateTime fechaAviso; // cuándo se generó el aviso
    public LocalDate fechaAfectada; // si es un día cancelado

    public String mensaje; // contenido del aviso

    public boolean notificado; // true = avisado, false = pendiente

    @Override
    public String toString() {
	return "AvisoDto{" + "idAviso=" + idAviso + ", dniSolicitante='"
	    + dniSolicitante + '\'' + ", telefono='" + telefono + '\''
	    + ", idActividad=" + idActividad + ", tipoAviso='" + tipoAviso
	    + '\'' + ", fechaAviso=" + fechaAviso + ", fechaAfectada="
	    + fechaAfectada + ", notificado=" + notificado + '}';
    }
}
