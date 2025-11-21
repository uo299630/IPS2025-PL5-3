
package giis.demo.tkrun.model;

import java.math.BigDecimal;
import java.sql.Time;
import java.time.LocalDate;

public class ActividadDto {

	/**
	 * DTO plano para transportar datos de Actividades entre DAO/servicios/UI.
	 * 
	 */

	// Campos 1:1 con la tabla Actividades
	private int idActividad;
	private String nombre;
	private int plazasMin;
	private int plazasMax;
	private LocalDate fechaIni;
	private LocalDate fechaFin;
	private String tipo; // TEXT (nullable)
	private String dniMonitores; // TEXT (NOT NULL en schema)
	private String duracion; // TEXT (no Integer)
	private String dias; // TEXT
	private String responsable; // TEXT
	private boolean anulada; // 0/1 en BD → boolean en DTO
	private String estado; // 'activo'/'borrado'
	private int idTrimestre; // NOT NULL
	private BigDecimal precio;
	private Time horaIni;
	private Time horaFin;

	public ActividadDto() {
	}

	public ActividadDto(int idActividad, String nombre, int plazasMin, int plazasMax, LocalDate fechaIni,
			LocalDate fechaFin, String tipo, String dniMonitores, String duracion, String dias, String responsable,
			boolean anulada, String estado, int idTrimestre, BigDecimal precio, Time horaIni, Time horaFin) {
		this.idActividad = idActividad;
		this.nombre = nombre;
		this.plazasMin = plazasMin;
		this.plazasMax = plazasMax;
		this.fechaIni = fechaIni;
		this.fechaFin = fechaFin;
		this.tipo = tipo;
		this.dniMonitores = dniMonitores;
		this.duracion = duracion;
		this.dias = dias;
		this.responsable = responsable;
		this.anulada = anulada;
		this.estado = estado;
		this.idTrimestre = idTrimestre;
		this.precio = precio;
		this.horaFin = horaFin;
		this.horaIni = horaIni;
	}

	public int getIdActividad() {
		return idActividad;
	}

	public void setIdActividad(int idActividad) {
		this.idActividad = idActividad;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public int getPlazasMin() {
		return plazasMin;
	}

	public void setPlazasMin(int plazasMin) {
		this.plazasMin = plazasMin;
	}

	public int getPlazasMax() {
		return plazasMax;
	}

	public void setPlazasMax(int plazasMax) {
		this.plazasMax = plazasMax;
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

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getDniMonitores() {
		return dniMonitores;
	}

	public void setDniMonitores(String dniMonitores) {
		this.dniMonitores = dniMonitores;
	}

	public String getDuracion() {
		return duracion;
	}

	public void setDuracion(String duracion) {
		this.duracion = duracion;
	}

	public String getDias() {
		return dias;
	}

	public void setDias(String dias) {
		this.dias = dias;
	}

	public String getResponsable() {
		return responsable;
	}

	public void setResponsable(String responsable) {
		this.responsable = responsable;
	}

	public boolean isAnulada() {
		return anulada;
	}

	public void setAnulada(boolean anulada) {
		this.anulada = anulada;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public int getIdTrimestre() {
		return idTrimestre;
	}

	public void setIdTrimestre(int idTrimestre) {
		this.idTrimestre = idTrimestre;
	}

	public BigDecimal getPrecio() {
		return precio;
	}

	public void setPrecio(BigDecimal precio) {
		this.precio = precio;
	}

	public Time getHoraIni() {
		return horaIni;
	}

	public void setHoraIni(Time horaIni) {
		this.horaIni = horaIni;
	}

	public Time getHoraFin() {
		return horaFin;
	}

	public void setHoraFin(Time horaFin) {
		this.horaFin = horaFin;
	}

	public String toStringIdYNombre() {
		return idActividad + " - " + nombre;
	}
	
	public String toStringIdNombreDiaHoras() {
	    return "" + idActividad + " | " + nombre + " | " + dias + " | " + horaIni + " | " + horaFin;
	}

	@Override
	public String toString() {
		return "[idActividad=" + idActividad + ", nombre=" + nombre + ", plazasMin=" + plazasMin
				+ ", plazasMax=" + plazasMax + ", fechaIni=" + fechaIni + ", fechaFin=" + fechaFin + ", tipo=" + tipo
				+ ", dniMonitores=" + dniMonitores + ", duracion=" + duracion + ", dias=" + dias + ", responsable="
				+ responsable + ", anulada=" + anulada + ", estado=" + estado + ", idTrimestre=" + idTrimestre
				+ ", precio=" + precio + ", horaIni=" + horaIni + ", horaFin=" + horaFin + "]";
	}

	

}
