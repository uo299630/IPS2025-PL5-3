package giis.demo.tkrun.service;

import java.time.LocalDate;

import giis.demo.tkrun.model.ActividadDto;

public class MatriculaService {
	 private MatriculaDao mdao = new MatriculaDao();
	 private ActividadDao adao = new ActividadDao();
	 

	public String matricular(String idSolicitante, int idActividad) {
		ActividadDto act = adao.findById(idActividad);
		if(act == null) {
			return "no_activo";
		}
		LocalDate hoy = LocalDate.now();
		if(mdao.yaMatriculado(idSolicitante, idActividad)) {
			return "matriculado";
		}if(!adao.hayPlazas(idActividad)){
			return "lleno";
		}
		LocalDate finPlazo;
		
		if(act.getTipo().equals("Aire libre")){
			
			finPlazo = act.getFechaIni().minusDays(10);
		}else {
			finPlazo = act.getFechaFin();
		}

		if (hoy.isAfter(finPlazo)) {
			return "fuera_plazo";
		}

		
		return "correct";
	}

	public void pagarMatricula(String idSolicitante, int idActividad) {
		ActividadDto act = adao.findById(idActividad);
		mdao.crearMatricula(idSolicitante, idActividad, act.getPrecio());
	}

	

	
	
}
