package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.ReservasSalasDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.util.Database;

public class ReservasSalasDao {

	private Database db = new Database();
	private ActividadDao actividadDao = new ActividadDao();
	private SalasDao salasDao = new SalasDao();

	private String normalizarHora(LocalTime t) {
		return String.format("%02d:%02d", t.getHour(), t.getMinute());
	}

	public void crearReservaPorActividad(int idSala, int idActividad, LocalDate fechaReserva) {
		ActividadDto actividad = actividadDao.getActividadPorId(idActividad);
		if (actividad == null)
			throw new RuntimeException("No existe la actividad con id: " + idActividad);

		String horaInicio = normalizarHora(actividad.getHoraIni().toLocalTime());
		String horaFin = normalizarHora(actividad.getHoraFin().toLocalTime());

		String sql = "INSERT INTO ReservasSalas "
				+ "(idSala, idActividad, fechaIni, fechaFin, horaInicio, horaFin, estado, idSolicitante) "
				+ "VALUES (?, ?, ?, ?, ?, ?, 'reservado', NULL)";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, idSala);
			pst.setInt(2, idActividad);
			pst.setString(3, fechaReserva.toString());
			pst.setString(4, fechaReserva.toString());
			pst.setString(5, horaInicio);
			pst.setString(6, horaFin);
			pst.executeUpdate();
			salasDao.actualizarEstadoSala(idSala, "reservado");
		} catch (SQLException e) {
			throw new RuntimeException("Error al crear reserva: " + e.getMessage(), e);
		}
	}

	public void crearReservaPuntual(int idSala, LocalDate fechaIni, LocalDate fechaFin, LocalTime horaIni, LocalTime horaFin,
			String nombreActividad, int idActividad, String dniSolicitante) {
		String sql = "INSERT INTO ReservasSalas "
				+ "(idSala, idActividad, fechaIni, fechaFin, horaInicio, horaFin, idSolicitante, estado) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, 'reservado')";

		try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, idSala);
			ps.setInt(2, idActividad);
			ps.setString(3, fechaIni.toString());
			ps.setString(4, fechaFin.toString());
			ps.setString(5, normalizarHora(horaIni));
			ps.setString(6, normalizarHora(horaFin));
			ps.setString(7, dniSolicitante);
			ps.executeUpdate();
		} catch (Exception ex) {
			throw new RuntimeException("Error al crear reserva puntual: " + ex.getMessage(), ex);
		}
	}

	public void crearReservaPersonal(String dniSolicitante, int idSala, String fecha, String hora) {
		String hIni = hora.split("-")[0].trim();
		String hFin = hora.split("-")[1].trim();

		LocalTime horaInicio = LocalTime.parse(hIni);
		LocalTime horaFin = LocalTime.parse(hFin);

		String sql = "INSERT INTO ReservasSalas "
				+ "(idSala, fechaIni, fechaFin, horaInicio, horaFin, idSolicitante, estado) "
				+ "VALUES (?, ?, ?, ?, ?, ?, 'reservado')";

		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idSala);
			ps.setString(2, fecha);
			ps.setString(3, fecha);
			ps.setString(4, normalizarHora(horaInicio));
			ps.setString(5, normalizarHora(horaFin));
			ps.setString(6, dniSolicitante);
			ps.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Error al crear reserva personal: " + e.getMessage(), e);
		}
	}

	public void liberarSalaSiNoTieneReservasActivas(int idSala, String fechaActual, String horaActual) {
		String sql = "SELECT COUNT(*) AS num FROM ReservasSalas " + "WHERE idSala=? AND estado='reservado' AND "
				+ "(fechaIni > ? OR (fechaIni = ? AND horaFin > ?))";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, idSala);
			pst.setString(2, fechaActual);
			pst.setString(3, fechaActual);
			pst.setString(4, horaActual);

			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next() && rs.getInt("num") == 0) {
					salasDao.actualizarEstadoSala(idSala, "sin reservar");
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al liberar sala: " + e.getMessage(), e);
		}
	}

	public List<String> getHorasDisponibles(int idSala, LocalDate fecha) {
		List<String> disponibles = new ArrayList<>();
		for (int h = 8; h < 22; h++)
			disponibles.add(String.format("%02d:00-%02d:00", h, h + 1));

		String sql = "SELECT horaInicio, horaFin FROM ReservasSalas "
				+ "WHERE idSala = ? AND estado = 'reservado' AND ? BETWEEN fechaIni AND fechaFin";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, idSala);
			pst.setString(2, fecha.toString());

			try (ResultSet rs = pst.executeQuery()) {
				List<String> horasReservadas = new ArrayList<>();
				while (rs.next()) {
					int ini = Integer.parseInt(rs.getString("horaInicio").substring(0, 2));
					int fin = Integer.parseInt(rs.getString("horaFin").substring(0, 2));
					for (int i = ini; i < fin; i++)
						horasReservadas.add(String.format("%02d:00-%02d:00", i, i + 1));
				}
				disponibles.removeAll(horasReservadas);
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener horas disponibles: " + e.getMessage(), e);
		}

		return disponibles;
	}

	public boolean horasSeguidas(String id, int idSala, LocalDate fecha, int hora) {
		if (id == null || id.isEmpty())
			return false;

		String sql = "SELECT horaInicio, horaFin FROM ReservasSalas "
				+ "WHERE idSala = ? AND estado = 'reservado' AND ? BETWEEN fechaIni AND fechaFin "
				+ "AND idSolicitante = ?";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, idSala);
			pst.setString(2, fecha.toString());
			pst.setString(3, id);

			try (ResultSet rs = pst.executeQuery()) {
				while (rs.next()) {
					int ini = Integer.parseInt(rs.getString("horaInicio").substring(0, 2));
					int fin = Integer.parseInt(rs.getString("horaFin").substring(0, 2));
					if (hora == ini - 1 || hora == fin)
						return true;
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al comprobar horas contiguas: " + e.getMessage(), e);
		}

		return false;
	}

	public void cancelarReservaDelDia(int idReserva, LocalDate fecha, String motivoExtra) {
		String sqlIdAct = "SELECT idActividad, idSolicitante FROM ReservasSalas WHERE idReservaSala = ?";
		try (Connection conn = db.getConnection()) {
			int idActividad;
			String dniSolicitante;

			try (PreparedStatement pst = conn.prepareStatement(sqlIdAct)) {
				pst.setInt(1, idReserva);
				ResultSet rs = pst.executeQuery();
				if (!rs.next())
					throw new RuntimeException("No existe la reserva con ese ID.");
				idActividad = rs.getInt("idActividad");
				dniSolicitante = rs.getString("idSolicitante");
			}

			String sqlCancel = "INSERT INTO CancelacionesActividad (idActividad, fecha, motivo) VALUES (?, ?, ?)";
			try (PreparedStatement pst = conn.prepareStatement(sqlCancel)) {
				pst.setInt(1, idActividad);
				pst.setString(2, fecha.toString());
				pst.setString(3, motivoExtra != null ? motivoExtra : "Cancelación puntual");
				pst.executeUpdate();
			}

			SolicitanteDao solicitanteDao = new SolicitanteDao();
			List<SolicitanteDto> matriculados = new ArrayList<>();

			if (dniSolicitante != null && !"ADMIN".equals(dniSolicitante)) {
				SolicitanteDto s = solicitanteDao.findByDni(dniSolicitante);
				if (s != null)
					matriculados.add(s);
			} else {
				String sqlMat = "SELECT s.* FROM Solicitantes s "
						+ "JOIN Matriculas m ON m.dniSolicitante = s.dniSolicitantes "
						+ "WHERE m.idActividad = ? AND m.estado='activo'";
				try (PreparedStatement pst = conn.prepareStatement(sqlMat)) {
					pst.setInt(1, idActividad);
					ResultSet rs = pst.executeQuery();
					while (rs.next())
						matriculados.add(solicitanteDao.mapSolicitante(rs));
				}
			}

			String mensaje = "Se ha cancelado la actividad del día " + fecha + ".";
			String sqlAviso = "INSERT INTO Avisos "
					+ "(dniSolicitante, telefono, idActividad, tipoAviso, fechaAfectada, mensaje) "
					+ "VALUES (?, ?, ?, 'CANCELACION_DIA', ?, ?)";
			for (SolicitanteDto s : matriculados) {
				String telefono = s.getTelefono() != null ? s.getTelefono() : "SIN TELEFONO";
				try (PreparedStatement pst = conn.prepareStatement(sqlAviso)) {
					pst.setString(1, s.getDniSolicitantes());
					pst.setString(2, telefono);
					pst.setInt(3, idActividad);
					pst.setString(4, fecha.toString());
					pst.setString(5, mensaje);
					pst.executeUpdate();
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al cancelar día puntual: " + e.getMessage(), e);
		}
	}

	public void cancelarReservaDelDiaPorMovimiento(int idReserva, LocalDate fechaOriginal, LocalDate nuevaFecha,
			String motivoExtra) {
		String sqlIdAct = "SELECT idActividad, idSolicitante FROM ReservasSalas WHERE idReservaSala = ?";
		try (Connection conn = db.getConnection()) {
			int idActividad;
			String dniSolicitante;

			try (PreparedStatement pst = conn.prepareStatement(sqlIdAct)) {
				pst.setInt(1, idReserva);
				ResultSet rs = pst.executeQuery();
				if (!rs.next())
					throw new RuntimeException("No existe la reserva con ese ID.");
				idActividad = rs.getInt("idActividad");
				dniSolicitante = rs.getString("idSolicitante");
			}

			String sqlCancel = "INSERT INTO CancelacionesActividad (idActividad, fecha, motivo) VALUES (?, ?, ?)";
			try (PreparedStatement pst = conn.prepareStatement(sqlCancel)) {
				pst.setInt(1, idActividad);
				pst.setString(2, fechaOriginal.toString());
				pst.setString(3, motivoExtra != null ? motivoExtra : "Dia movido por administrador");
				pst.executeUpdate();
			}

			SolicitanteDao solicitanteDao = new SolicitanteDao();
			List<SolicitanteDto> matriculados = new ArrayList<>();

			if (dniSolicitante != null && !"ADMIN".equals(dniSolicitante)) {
				SolicitanteDto s = solicitanteDao.findByDni(dniSolicitante);
				if (s != null)
					matriculados.add(s);
			} else {
				String sqlMat = "SELECT s.* FROM Solicitantes s "
						+ "JOIN Matriculas m ON m.dniSolicitante = s.dniSolicitantes "
						+ "WHERE m.idActividad = ? AND m.estado='activo'";
				try (PreparedStatement pst = conn.prepareStatement(sqlMat)) {
					pst.setInt(1, idActividad);
					ResultSet rs = pst.executeQuery();
					while (rs.next())
						matriculados.add(solicitanteDao.mapSolicitante(rs));
				}
			}

			String mensaje = "Se ha movido la actividad del día " + fechaOriginal + " al día " + nuevaFecha + ".";
			String sqlAviso = "INSERT INTO Avisos "
					+ "(dniSolicitante, telefono, idActividad, tipoAviso, fechaAfectada, mensaje) "
					+ "VALUES (?, ?, ?, 'OTRO', ?, ?)";
			for (SolicitanteDto s : matriculados) {
				String telefono = s.getTelefono() != null ? s.getTelefono() : "SIN TELEFONO";
				try (PreparedStatement pst = conn.prepareStatement(sqlAviso)) {
					pst.setString(1, s.getDniSolicitantes());
					pst.setString(2, telefono);
					pst.setInt(3, idActividad);
					pst.setString(4, nuevaFecha.toString());
					pst.setString(5, mensaje);
					pst.executeUpdate();
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al registrar movimiento de día: " + e.getMessage(), e);
		}
	}

	public List<ReservasSalasDto> obtenerReservasPorFecha(LocalDate fecha) {
		List<ReservasSalasDto> lista = new ArrayList<>();
		String sql = "SELECT r.idReservaSala, r.idSala, s.nombre AS nombreSala, r.idActividad, "
				+ "CASE WHEN r.idActividad IS NULL THEN 'Reserva personal' "
				+ "     WHEN r.idActividad = 0 THEN 'Reserva entidad' "
				+ "     ELSE COALESCE(a.nombre, 'Reserva personal') END AS nombreActividad, "
				+ "r.fechaIni, r.fechaFin, r.horaInicio, r.horaFin, r.idSolicitante AS dniSolicitante, r.estado "
				+ "FROM ReservasSalas r " + "JOIN Salas s ON r.idSala = s.idSala "
				+ "LEFT JOIN Actividades a ON r.idActividad = a.idActividad " + "WHERE r.estado != 'cancelado' "
				+ "  AND ? BETWEEN r.fechaIni AND r.fechaFin "
				+ "  AND (r.idActividad IS NULL OR a.dias LIKE '%' || ? || '%') " + "  AND NOT EXISTS ( "
				+ "      SELECT 1 FROM CancelacionesActividad c " + "      WHERE c.idActividad = r.idActividad "
				+ "        AND c.fecha = ? " + ");";
		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			String diaSemana = fecha.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("es", "ES")).toLowerCase()
					.replace("á", "a").replace("é", "e").replace("í", "i").replace("ó", "o").replace("ú", "u");
			pst.setString(1, fecha.toString());
			pst.setString(2, diaSemana);
			pst.setString(3, fecha.toString());
			try (ResultSet rs = pst.executeQuery()) {
				while (rs.next()) {
					lista.add(new ReservasSalasDto(rs.getInt("idReservaSala"), rs.getInt("idSala"),
							rs.getString("nombreSala"), rs.getInt("idActividad"), rs.getString("nombreActividad"),
							LocalDate.parse(rs.getString("fechaIni")), LocalDate.parse(rs.getString("fechaFin")),
							LocalTime.parse(rs.getString("horaInicio")), LocalTime.parse(rs.getString("horaFin")),
							rs.getString("dniSolicitante") == null ? "-" : rs.getString("dniSolicitante"),
							rs.getString("estado")));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener reservas: " + e.getMessage(), e);
		}
		return lista;
	}

	public List<ReservasSalasDto> obtenerReservasEntreFechas(LocalDate inicio, LocalDate fin) {
		List<ReservasSalasDto> lista = new ArrayList<>();
		String sql = "SELECT r.idReservaSala, r.idSala, s.nombre AS nombreSala, r.idActividad, "
				+ "CASE WHEN r.idActividad IS NULL THEN 'Reserva personal' "
				+ "     WHEN r.idActividad = 0 THEN 'Reserva entidad' "
				+ "     ELSE COALESCE(a.nombre, 'Reserva personal') END AS nombreActividad, "
				+ "r.fechaIni, r.fechaFin, r.horaInicio, r.horaFin, r.idSolicitante AS dniSolicitante, r.estado, a.dias "
				+ "FROM ReservasSalas r " + "JOIN Salas s ON r.idSala = s.idSala "
				+ "LEFT JOIN Actividades a ON r.idActividad = a.idActividad " + "WHERE r.estado != 'cancelado' "
				+ "  AND r.fechaFin >= ? AND r.fechaIni <= ? " + "ORDER BY r.fechaIni, r.horaInicio";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setString(1, inicio.toString());
			pst.setString(2, fin.toString());

			try (ResultSet rs = pst.executeQuery()) {
				while (rs.next()) {
					String diasStr = rs.getString("dias");
					LocalDate fechaIni = LocalDate.parse(rs.getString("fechaIni"));
					LocalDate fechaFin = LocalDate.parse(rs.getString("fechaFin"));

					for (LocalDate fecha = fechaIni.isBefore(inicio) ? inicio : fechaIni; !fecha.isAfter(fechaFin)
							&& !fecha.isAfter(fin); fecha = fecha.plusDays(1)) {

						boolean incluir = fechaIni.equals(fechaFin) || rs.getInt("idActividad") == 0;

						if (!incluir && diasStr != null && !diasStr.isEmpty()) {
							DayOfWeek dayOfWeek = fecha.getDayOfWeek();
							String nombreDia = dayOfWeek.getDisplayName(TextStyle.FULL, Locale.of("es", "ES"))
									.toLowerCase().replace("á", "a").replace("é", "e").replace("í", "i")
									.replace("ó", "o").replace("ú", "u");
							for (String d : diasStr.split(",")) {
								if (d.trim().equalsIgnoreCase(nombreDia)) {
									incluir = true;
									break;
								}
							}
						}

						String sqlCancel = "SELECT 1 FROM CancelacionesActividad WHERE idActividad = ? AND fecha = ?";
						try (PreparedStatement pstCancel = conn.prepareStatement(sqlCancel)) {
							pstCancel.setInt(1, rs.getInt("idActividad"));
							pstCancel.setString(2, fecha.toString());
							try (ResultSet rsCancel = pstCancel.executeQuery()) {
								if (rsCancel.next())
									incluir = false;
							}
						}

						if (incluir) {
							lista.add(new ReservasSalasDto(rs.getInt("idReservaSala"), rs.getInt("idSala"),
									rs.getString("nombreSala"), rs.getInt("idActividad"),
									rs.getString("nombreActividad"), fecha, fecha,
									LocalTime.parse(rs.getString("horaInicio")),
									LocalTime.parse(rs.getString("horaFin")),
									rs.getString("dniSolicitante") == null ? "-" : rs.getString("dniSolicitante"),
									rs.getString("estado")));
						}
					}
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener reservas entre fechas: " + e.getMessage(), e);
		}
		return lista;
	}

	public List<ConflictoHorario> obtenerConflictosSala(int idSala, LocalDate fecha, LocalTime horaIni,
			LocalTime horaFin) {
		List<ConflictoHorario> lista = new ArrayList<>();

		String diaSemana = fecha.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("es", "ES")).toLowerCase()
				.replace("á", "a").replace("é", "e").replace("í", "i").replace("ó", "o").replace("ú", "u");

		String sql = "SELECT r.idActividad, r.idSolicitante, r.horaInicio, r.horaFin "
				+ "FROM ReservasSalas r "
				+ "LEFT JOIN Actividades a ON r.idActividad = a.idActividad "
				+ "WHERE r.idSala = ? AND r.estado = 'reservado' "
				+ "AND r.fechaIni <= ? AND r.fechaFin >= ? "
				+ "AND NOT (r.horaFin <= ? OR r.horaInicio >= ?) "
				+ "AND (r.idActividad IS NULL OR a.dias IS NULL OR a.dias = '' "
				+ "     OR instr(lower(replace(replace(replace(replace(replace(a.dias,'á','a'),'é','e'),'í','i'),'ó','o'),'ú','u')), ?) > 0) "
				+ "AND NOT EXISTS (SELECT 1 FROM CancelacionesActividad c WHERE c.idActividad = r.idActividad AND c.fecha = ?)";

		try (Connection c = db.getConnection(); PreparedStatement pst = c.prepareStatement(sql)) {
			pst.setInt(1, idSala);
			pst.setString(2, fecha.toString());
			pst.setString(3, fecha.toString());
			pst.setString(4, horaIni.toString());
			pst.setString(5, horaFin.toString());
			pst.setString(6, diaSemana);
			pst.setString(7, fecha.toString());

			try (ResultSet rs = pst.executeQuery()) {
				while (rs.next()) {
					Object idActObj = rs.getObject("idActividad");
					String label;
					if (idActObj == null) {
						label = "Reserva personal";
					} else {
						int idAct = rs.getInt("idActividad");
						label = (idAct == 0) ? "Reserva entidad" : actividadDao.findById(idAct).getNombre();
					}
					String hi = rs.getString("horaInicio");
					String hf = rs.getString("horaFin");

					LocalTime ini = normalizarHora(hi);
					LocalTime fin = normalizarHora(hf);
					lista.add(new ConflictoHorario(label, fecha.toString(), ini, fin));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener conflictos: " + e.getMessage(), e);
		}

		return lista;
	}

	private LocalTime normalizarHora(String h) {
		// Si ya tiene segundos, se devuelve directamente
	    if (h.matches("\\d{2}:\\d{2}:\\d{2}")) {
	        return LocalTime.parse(h);
	    }
	    // Si solo tiene HH:MM → añadir segundos
	    if (h.matches("\\d{2}:\\d{2}")) {
	        return LocalTime.parse(h + ":00");
	    }
	    throw new IllegalArgumentException("Hora no válida: " + h);
	}

}
