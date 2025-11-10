package giis.demo.tkrun.service;

import java.time.LocalDate;
import java.util.List;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MatriculaDto;

public class MatriculaService {
	private MatriculaDao mdao = new MatriculaDao();
	private ActividadDao adao = new ActividadDao();
	private ListaDeEsperaDao ldao = new ListaDeEsperaDao();

	public String matricular(String idSolicitante, int idActividad) {
		ActividadDto act = adao.findById(idActividad);
		if (act == null) {
			return "no_activo";
		}
		LocalDate hoy = LocalDate.now();
		if (mdao.yaMatriculado(idSolicitante, idActividad)) {
			return "matriculado";
		}
		if (!adao.hayPlazas(idActividad) || ldao.tienePersonas(idActividad)) {
			return "lleno";
		}
		LocalDate finPlazo;

		if (act.getTipo().equals("Aire libre")) {

			finPlazo = act.getFechaIni().minusDays(10);
		} else {
			finPlazo = act.getFechaFin();
		}

		if (hoy.isAfter(finPlazo)) {
			return "fuera_plazo";
		}

		return "correct";
	}

	public void crearMatricula(String idSolicitante, int idActividad) {
		ActividadDto act = adao.findById(idActividad);
		mdao.crearMatricula(idSolicitante, idActividad, act.getPrecio());
	}

	public List<Object[]> getActividadesMatriculadas(String dniSolicitante) {
		return mdao.getActividadesMatriculadas(dniSolicitante);
	}

	public void registrarMatricula(int idActividad, String dniSolicitantes) {
		MatriculaDto dto = mdao.getMatricula(idActividad, dniSolicitantes);
		ActividadDto act = adao.findById(idActividad);
		dto.setFechaIni(LocalDate.now());
		dto.setFechaFin(act.getFechaFin());
		dto.setEstadoActSolicitante("admitida");

		mdao.updateMatricula(dniSolicitantes, idActividad, dto);
	}

}
