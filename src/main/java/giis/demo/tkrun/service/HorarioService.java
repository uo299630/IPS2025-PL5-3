package giis.demo.tkrun.service;

import java.util.List;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.TrimestreDTO;

public class HorarioService {

	private ActividadDao adao = new ActividadDao();
	private TrimestreDao tdao = new TrimestreDao();

    public List<ActividadDto> getActividadesPorTrimestre(int trimestre) {
        return adao.listarActividadesTrimestre(trimestre);
    }
    
    public List<TrimestreDTO> getTodosTrimestres() {
        return tdao.getAllTrimestres();
    }
}
