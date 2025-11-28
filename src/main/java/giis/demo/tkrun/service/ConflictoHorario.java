package giis.demo.tkrun.service;

import java.sql.Time;

public class ConflictoHorario {
	public String actividad;
	public String dias;
	public Time horaIni;
	public Time horaFin;

	public ConflictoHorario(String actividad, String dias, Time ini, Time fin) {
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

	public Time getHoraIni() {
		return horaIni;
	}

	public Time getHoraFin() {
		return horaFin;
	}
}