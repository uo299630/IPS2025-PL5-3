package giis.demo.tkrun.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MatriculaDto {
	private int idMatricula;
	private String dniSolicitante;
	private int idActividad;
	private BigDecimal precio;
	private LocalDate fechaIni; // fecha de matrícula (alta)
	private LocalDate fechaFin; // fecha de baja (si la hay)
	private String estado;
	private String estadoActSolicitante;

	public MatriculaDto() {
	}

	public MatriculaDto(int idMatricula, String dniSolicitante, int idActividad, BigDecimal precio, LocalDate fechaIni,
			LocalDate fechaFin, String estado) {
		this.idMatricula = idMatricula;
		this.dniSolicitante = dniSolicitante;
		this.idActividad = idActividad;
		this.precio = precio;
		this.fechaIni = fechaIni;
		this.fechaFin = fechaFin;
		this.estado = estado;
		this.estadoActSolicitante = "admitido";
	}

	public MatriculaDto(int idMatricula, String dniSolicitante, int idActividad, BigDecimal precio, LocalDate fechaIni,
			LocalDate fechaFin, String estado, String estadoActSolicitante) {
		this.idMatricula = idMatricula;
		this.dniSolicitante = dniSolicitante;
		this.idActividad = idActividad;
		this.precio = precio;
		this.fechaIni = fechaIni;
		this.fechaFin = fechaFin;
		this.estado = estado;
		this.estadoActSolicitante = "estadoActSolicitante";
	}

	public int getIdMatricula() {
		return idMatricula;
	}

	public void setIdMatricula(int idMatricula) {
		this.idMatricula = idMatricula;
	}

	public String getDniSolicitante() {
		return dniSolicitante;
	}

	public void setDniSolicitante(String dniSolicitante) {
		this.dniSolicitante = dniSolicitante;
	}

	public int getIdActividad() {
		return idActividad;
	}

	public void setIdActividad(int idActividad) {
		this.idActividad = idActividad;
	}

	public BigDecimal getPrecio() {
		return precio;
	}

	public void setPrecio(BigDecimal precio) {
		this.precio = precio;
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

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public String getEstadoActSolicitante() {
		return estadoActSolicitante;
	}

	public void setEstadoActSolicitante(String estadoActSolicitante) {
		this.estadoActSolicitante = estadoActSolicitante;
	}

	@Override
	public String toString() {
		String fechaIniStr = (fechaIni != null) ? fechaIni.toString() : "";
		String fechaFinStr = (fechaFin != null) ? fechaFin.toString() : "";

		return String.format("%s | Actividad: %d | %s - %s",
				dniSolicitante != null ? dniSolicitante : "DNI desconocido", idActividad, fechaIniStr, fechaFinStr);
	}

}