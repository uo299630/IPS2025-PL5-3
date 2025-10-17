package giis.demo.tkrun.model;

import java.time.LocalDate;

public class ListaEsperaDto {
	
	

	public String dniSolicitante;           
	    public Long idActividad;                
	    public LocalDate fechaInicioEspera;     
	    public Integer puesto;                  
	    public Estado estado = Estado.ACTIVO;   

	    public enum Estado { ACTIVO, BORRADO }
	    
	    
	    public ListaEsperaDto(String dniSolicitante, Long idActividad, LocalDate fechaInicioEspera, Integer puesto,
				Estado estado) {
			super();
			this.dniSolicitante = dniSolicitante;
			this.idActividad = idActividad;
			this.fechaInicioEspera = fechaInicioEspera;
			this.puesto = puesto;
			this.estado = estado;
		}


		public String getDniSolicitante() {
			return dniSolicitante;
		}


		public void setDniSolicitante(String dniSolicitante) {
			this.dniSolicitante = dniSolicitante;
		}


		public Long getIdActividad() {
			return idActividad;
		}


		public void setIdActividad(Long idActividad) {
			this.idActividad = idActividad;
		}


		public LocalDate getFechaInicioEspera() {
			return fechaInicioEspera;
		}


		public void setFechaInicioEspera(LocalDate fechaInicioEspera) {
			this.fechaInicioEspera = fechaInicioEspera;
		}


		public Integer getPuesto() {
			return puesto;
		}


		public void setPuesto(Integer puesto) {
			this.puesto = puesto;
		}


		public Estado getEstado() {
			return estado;
		}


		public void setEstado(Estado estado) {
			this.estado = estado;
		}
	    
	    
}
