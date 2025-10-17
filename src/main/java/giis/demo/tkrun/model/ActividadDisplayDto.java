package giis.demo.tkrun.model;

public class ActividadDisplayDto {

	private String nombreActividad;
	private String dias;
	private int duracion;
	private String fechaIni;
	private String fechaFin;
	private String trimestreInicio;
	private String trimestreFin;
	private String estado;
	private double horasAsistidas;
	
	public ActividadDisplayDto(String nombreActividad, String dias, int duracion, String fechaIni, String fechaFin,
			String trimestreInicio, String trimestreFin, String estado, double horasAsistidas) {
		super();
		this.nombreActividad = nombreActividad;
		this.dias = dias;
		this.duracion = duracion;
		this.fechaIni = fechaIni;
		this.fechaFin = fechaFin;
		this.trimestreInicio = trimestreInicio;
		this.trimestreFin = trimestreFin;
		this.estado = estado;
		this.horasAsistidas = horasAsistidas;
	}
	public String getNombreActividad() {
		return nombreActividad;
	}
	public void setNombreActividad(String nombreActividad) {
		this.nombreActividad = nombreActividad;
	}
	public String getDias() {
		return dias;
	}
	public void setDias(String dias) {
		this.dias = dias;
	}
	public int getDuracion() {
		return duracion;
	}
	public void setDuracion(int duracion) {
		this.duracion = duracion;
	}
	public String getFechaIni() {
		return fechaIni;
	}
	public void setFechaIni(String fechaIni) {
		this.fechaIni = fechaIni;
	}
	public String getFechaFin() {
		return fechaFin;
	}
	public void setFechaFin(String fechaFin) {
		this.fechaFin = fechaFin;
	}
	public String getTrimestreInicio() {
		return trimestreInicio;
	}
	public void setTrimestreInicio(String trimestreInicio) {
		this.trimestreInicio = trimestreInicio;
	}
	public String getTrimestreFin() {
		return trimestreFin;
	}
	public void setTrimestreFin(String trimestreFin) {
		this.trimestreFin = trimestreFin;
	}
	public String getEstado() {
		return estado;
	}
	public void setEstado(String estado) {
		this.estado = estado;
	}
	public double getHorasAsistidas() {
		return horasAsistidas;
	}
	public void setHorasAsistidas(double horasAsistidas) {
		this.horasAsistidas = horasAsistidas;
	}
	
	
}
