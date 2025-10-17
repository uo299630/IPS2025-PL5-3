package giis.demo.tkrun.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import giis.demo.tkrun.model.ActividadDto;

public class MatriculaService {
	 private MatriculaDao mdao = new MatriculaDao();
	 private ActividadDao adao = new ActividadDao();
	 
	 public MatriculaService() {
		 mdao.mostrarMatriculas();
	 }

	public String matricular(String idSolicitante, int idActividad) {
		ActividadDto act = adao.findById(idActividad);
		if(act == null) {
			return "no_activo";
		}
		System.out.println("Intentando matricular: solicitante=" + idSolicitante + ", actividad=" + idActividad);
		LocalDate hoy = LocalDate.now();
		if(mdao.yaMatriculado(idSolicitante, idActividad)) {
			return "matriculado";
		}if(!adao.hayPlazas(idActividad)){
			return "lleno";
		}
		LocalDate finPlazo;
		System.out.print(act.getTipo());
		if(act.getTipo().equals("Aire libre")){
			
			finPlazo = act.getFechaIni().minusDays(10);
		}else {
			finPlazo = act.getFechaFin();
		}
		System.out.print(finPlazo);
		if (hoy.isAfter(finPlazo)) {
			return "fuera_plazo";
		}
		System.out.print(act.getPrecio());
		
		return "correct";
	}

	public void pagarMatricula(String idSolicitante, int idActividad) {
		ActividadDto act = adao.findById(idActividad);
		System.out.print(act.getPrecio());
		
		mdao.crearMatricula(idSolicitante, idActividad, act.getPrecio());
	}

	

	
	
}
