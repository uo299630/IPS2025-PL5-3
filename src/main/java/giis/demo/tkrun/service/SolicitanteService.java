package giis.demo.tkrun.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.ListaEsperaDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.model.TrimestreDTO;

public class SolicitanteService {

	private List<ActividadDto> actividades;
	private List<TrimestreDTO> trimestres;

	private String idSolicitante;
	private HorarioService hs = new HorarioService();
	private MatriculaService ms = new MatriculaService();
	private ListaDeEsperaDao le = new ListaDeEsperaDao();
	private InstalacionesDao idao = new InstalacionesDao();
	private ReservasSalasDao rdao = new ReservasSalasDao();
	private SolicitanteDao sdao = new SolicitanteDao();
	private SalasDao sadao = new SalasDao();
	private String[] diasSemana = { "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sábados" };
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
		sb.append("===== Horario trimestre ").append(trimestre).append(getFechaIniTrimestre(trimestre))
				.append(" =====\n");
		for (String dia : diasSemana) {
			primera = true;
			for (ActividadDto a : actividades) {
				if (a.getDias().equals(dia)) {
					if (primera) {
						sb.append(dia).append(" :");
						primera = !primera;
					} else {
						sb.append(format);
					}
					;
					sb.append(a.getNombre()).append(",Id: ").append(a.getIdActividad()).append(",Fecha: ")
							.append(a.getFechaIni()).append(" - ").append(a.getFechaFin()).append("   Monitor: ")
							.append(a.getDniMonitores()).append("\n");
				}
			}
		}

		return sb.toString();

	}

	private String getFechaIniTrimestre(int trimestre) {
		StringBuilder sb = new StringBuilder();
		LocalDate i = trimestres.get(trimestre - 1).getFechaIni();
		LocalDate f = trimestres.get(trimestre - 1).getFechaFin();

		sb.append("  ").append(i).append(" - ").append(f);
		return sb.toString();

	}

	public Object[][] getActividadesParaTabla(int trimestre) {
		actividades = hs.getActividadesPorTrimestre(trimestre);
		setAllTrimestres();

		if (actividades.isEmpty()) {
			return new Object[0][0];
		}

		Object[][] data = new Object[14][7];
		for (int i = 0; i < 14; i++) {
			data[i][0] = String.format("%02d:00", i + 8);
		}

		for (ActividadDto actividad : actividades) {
			int colDia = getDiaColumna(actividad.getDias());
			if (colDia == -1 || actividad.getHoraIni() == null || actividad.getHoraFin() == null)
				continue;

			int horaInicio = actividad.getHoraIni().toLocalTime().getHour();
			int horaFin = actividad.getHoraFin().toLocalTime().getHour();

			for (int h = horaInicio; h < horaFin; h++) {
				int fila = h - 8;
				if (fila >= 0 && fila < 14) {
					if (data[fila][colDia] == null)
						data[fila][colDia] = actividad.getNombre() + " (ID:" + actividad.getIdActividad() + ")";
					else
						data[fila][colDia] += ", " + actividad.getNombre() + " (ID:" + actividad.getIdActividad() + ")";
				}
			}
		}

		return data;
	}

	private int getDiaColumna(String dia) {
		switch (dia) {
		case "Lunes":
			return 1;
		case "Martes":
			return 2;
		case "Miércoles":
			return 3;
		case "Jueves":
			return 4;
		case "Viernes":
			return 5;
		case "Sábado":
			return 6;
		default:
			return -1;
		}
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

	public void crearMatricula(int idActividad) {
		ms.crearMatricula(idSolicitante, idActividad);
	}

	public boolean apuntarListaDeEspera(String dni, int idActividad) {
		for (ListaEsperaDto list : le.listarPorActividad(idActividad)) {
			if (list.getDniSolicitante().equals(dni)) {
				return false;
			}
		}
		le.addSolicitanteListaEspera(dni, idActividad);
		return true;
	}

	public String getPuestoEspera(String idSolicitante, int idActividad) {
		return le.getPuesto(idSolicitante, idActividad);
	}

	public List<Object[]> getActividadesMatriculadas(String dniSolicitante) {
		return ms.getActividadesMatriculadas(dniSolicitante);
	}

	public void registrarMatricula(int idActividad, String dniSolicitantes) {
		ms.registrarMatricula(idActividad, dniSolicitantes);
	}

	public List<String> getFechasDisponibles() {
		List<String> list = new ArrayList<String>();
		for (int i = 0; i < 7; i++) {
			LocalDate fecha = LocalDate.now().plusDays(i);
			list.add(fecha.toString());
		}
		return list;
	}

	public List<String> getHorasDisponibles(String instalacion, String fecha) {
		String[] partes = instalacion.split(";");
		int idSala = Integer.parseInt(partes[1].trim());
		LocalDate fechaReserva = LocalDate.parse(fecha);
		return rdao.getHorasDisponibles(idSala, fechaReserva);

	}

	public String reservar(String dniSolicitantes, String instalacion, String fecha, String hora) {
		String[] partes = instalacion.split(";");
		int idSala = Integer.parseInt(partes[1].trim());
		LocalDate fechaReserva = LocalDate.parse(fecha);
		int horaInt = Integer.parseInt(hora.split(":")[0]);
		if (fechaReserva.equals(LocalDate.now())) {
			int horaActualInt = LocalTime.now().getHour();
			if (horaInt <= horaActualInt) {
				return "hora_pasada";
			}
		}
		if (rdao.horasSeguidas(dniSolicitantes, idSala, fechaReserva, horaInt)) {
			return "2horas_seguidas";
		}
		return "ok";

	}

	public List<String> getInstalacionesDisponibles() {
		return idao.listarInstalacionesDisponibles();
	}

	public double calculatePrecio(String instalacion, String dni) {
		String[] partes = instalacion.split(";");
		int idSala = Integer.parseInt(partes[1].trim());
		SolicitanteDto dto = sdao.findByDni(dni);
		int idInstalacion = sadao.getIdInstalacionBySala(idSala);
		double precioBase = idao.getPrecioById(idInstalacion);
		if (dto.isEsUniversitario()) {
			return precioBase;
		}
		if (dto.isTieneTarjeta()) {
			return precioBase * 1.1;
		}
		return precioBase * 1.2;

	}

	public void crearReserva(String dni, String instalacion, String fecha, String hora) {
		String[] partes = instalacion.split(";");
		int idSala = Integer.parseInt(partes[1].trim());
		rdao.crearReservaPersonal(dni, idSala, fecha, hora);
	}

}
