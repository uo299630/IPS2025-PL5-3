package giis.demo.tkrun.service;

import java.sql.Time;
import java.time.LocalTime;

public class ConflictoHorario {
	public String actividad;
	public String dias;
	public LocalTime horaIni;
	public LocalTime horaFin;

	public ConflictoHorario(String actividad, String dias, LocalTime ini, LocalTime fin) {
		this.actividad = actividad;
		this.dias = dias;
		this.horaIni = ini;
		this.horaFin = fin;
	}

	public String getActividad() {
		return actividad;
	}

	public String getDias() {
		return dias;
	}

	public LocalTime getHoraIni() {
		return horaIni;
	}

	public LocalTime getHoraFin() {
		return horaFin;
	}
}