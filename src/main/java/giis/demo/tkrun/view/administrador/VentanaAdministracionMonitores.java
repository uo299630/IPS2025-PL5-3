package giis.demo.tkrun.view.administrador;

import java.sql.Time;
import java.util.List;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MonitorDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.MonitorDao;

public class VentanaAdministracionMonitores {
	private MonitorDao mdao = new MonitorDao();
	private ActividadDao adao = new ActividadDao();

	private boolean estaAsignado(Time horaIni, Time horaFin, String dias, String dni) {

		MonitorDto dto = mdao.findByDni(dni);
		List<ActividadDto> lista = dto.getActividadesQueImparte();

		if (lista.isEmpty())
			return false;

		for (ActividadDto d : lista) {
			// Comprobar si comparten al menos un día
			if (compartenDia(d.getDias(), dias)) {
				// Comprobar si los horarios se solapan
				boolean seSolapan = horaIni.before(d.getHoraFin()) && horaFin.after(d.getHoraIni());
				if (seSolapan) {
					return true;
				}
			}
		}
		return false;
	}

	private boolean compartenDia(String dias1, String dias2) {
		String[] arr1 = dias1.split(",");
		String[] arr2 = dias2.split(",");

		for (String d1 : arr1) {
			for (String d2 : arr2) {
				if (d1.trim().equalsIgnoreCase(d2.trim())) {
					return true;
				}
			}
		}
		return false;
	}
	
	private void asignarMonitorActividad(String dni, int idActividad) {
		mdao.asignarActividad(dni, idActividad);
	}
}
