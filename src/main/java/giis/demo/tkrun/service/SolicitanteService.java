package giis.demo.tkrun.service;

import java.time.LocalDate;
import java.util.List;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.TrimestreDTO;

public class SolicitanteService {
	
	private ActividadDao dao = new ActividadDao(); 

	
	private List<ActividadDto> actividades;
	private List<TrimestreDTO> trimestres;
	private String idSolicitante;
	 private HorarioService hs = new HorarioService();
	 private MatriculaService ms = new MatriculaService();
	 private String[] diasSemana= {"Lunes","Martes","Miercoles","Jueves","Viernes","Sábados"};
	 private String format = "         ";
	 private boolean primera;
	

    public void setActividades(List<ActividadDto> actividades) {
        this.actividades = actividades;
    }

	public String getActividades(int trimestre) {
		actividades = hs.getActividadesPorTrimestre(trimestre);
		setAllTrimestres();
		if (actividades.isEmpty()) {
            return "No hay actividades disponibles este trimestre.";
        }
		StringBuilder sb = new StringBuilder();
		sb.append("===== Horario trimestre ").append(trimestre).
		append(getFechaIniTrimestre(trimestre)).append(" =====\n");
		for(String dia :diasSemana) {
			primera = true;
			for(ActividadDto a : actividades) {
				if(a.getDias().equals(dia)) {
					if(primera) {
						sb.append(dia).append(" :");
						primera = !primera;
					}else {
						sb.append(format);
					}
					;
					sb.append(a.getNombre()).
					append(",Id: ").append(a.getIdActividad()).append(",Fecha: ").
					append(a.getFechaIni()).append(" - ").append(a.getFechaFin()).
					append("   Monitor: ").append(a.getDniMonitores()).
					append("\n");
				}
			}
		}
		
		return sb.toString();
		
	}
	
	private String getFechaIniTrimestre(int trimestre) {
		StringBuilder sb = new StringBuilder();
		LocalDate i = trimestres.get(trimestre-1).getFechaIni();
		LocalDate f = trimestres.get(trimestre-1).getFechaFin();
		
		sb.append("  ").append(i).append(" - ").append(f);
		return sb.toString();
		
	}

	public void setAllTrimestres() {
		trimestres = hs.getTodosTrimestres();
	}
	
	public void setSolicitante(String idSolicitante) {
		this.idSolicitante = idSolicitante;
	}

	public String matricular(int idActividad) {
		return ms.matricular(idSolicitante, idActividad);
	}

	public void pagarMatricula(int idActividad) {
		ms.pagarMatricula(idSolicitante, idActividad);
	}

}
