package giis.demo.tkrun.model;

import java.util.List;

public class MonitorDto {

	private String dniMonitores;
	private String nombre;
	private String apellido;
	private List<ActividadDto> actividadesQueImparte;
	private String estado;
	
	public MonitorDto() {}
	
	public MonitorDto(String dniMonitores, String nombre, String apellido, String estado) {
		super();
		this.dniMonitores = dniMonitores;
		this.nombre = nombre;
		this.apellido = apellido;
		this.estado = estado;
	}

	public String getDniMonitores() {
		return dniMonitores;
	}

	public void setDniMonitores(String dniMonitores) {
		this.dniMonitores = dniMonitores;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellido() {
		return apellido;
	}

	public void setApellido(String apellido) {
		this.apellido = apellido;
	}

	public List<ActividadDto> getActividadesQueImparte() {
		return actividadesQueImparte;
	}

	public void setActividadesQueImparte(List<ActividadDto> actividadesQueImparte) {
		this.actividadesQueImparte = actividadesQueImparte;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}
	
	public boolean isActivo() {
		return "activo".equals(estado);
	}
	
	public String toString() {
		return nombre + " " + apellido + " (" + dniMonitores + ")";
	}
}
