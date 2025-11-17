package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.util.Database;

public class ReservasSalasDao {

	private Database db = new Database();
	private ActividadDao actividadDao = new ActividadDao();
	private SalasDao salasDao = new SalasDao();

	/**
	 * Crea una reserva en base a una actividad (heredando su horaIni y horaFin)
	 */
	public void crearReservaPorActividad(int idSala, int idActividad, LocalDate fechaReserva) {
		ActividadDto actividad = actividadDao.getActividadPorId(idActividad);
		if (actividad == null) {
			throw new RuntimeException("No existe la actividad con id: " + idActividad);
		}

		String horaInicio = String.valueOf(actividad.getHoraIni());
		String horaFin = String.valueOf(actividad.getHoraFin());

		String sql = "INSERT INTO ReservasSalas "
				+ "(idSala, idActividad, fechaReserva, horaInicio, horaFin, estado, idSolicitante)"
				+ " VALUES (?, ?, ?, ?, ?, 'reservado', NULL)";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

			pst.setInt(1, idSala);
			pst.setInt(2, idActividad);
			pst.setString(3, fechaReserva.toString());
			pst.setString(4, horaInicio);
			pst.setString(5, horaFin);

			pst.executeUpdate();

			// Opcional: marcar sala como reservada
			salasDao.actualizarEstadoSala(idSala, "reservado");

		} catch (SQLException e) {
			throw new RuntimeException("Error al crear reserva: " + e.getMessage(), e);
		}
	}

	/**
	 * Libera la sala si todas sus reservas finalizan
	 */
	public void liberarSalaSiNoTieneReservasActivas(int idSala, String fechaActual, String horaActual) {
		String sql = "SELECT COUNT(*) AS num FROM ReservasSalas " + "WHERE idSala=? AND estado='reservado'AND "
				+ "(fechaReserva > ? OR (fechaReserva = ? AND horaFin > ?))";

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
		for (int h = 8; h < 22; h++) {
			disponibles.add(String.format("%02d:00-%02d:00", h, h + 1));
		}
		String sql = "SELECT horaInicio, horaFin \r\n" + "FROM ReservasSalas \r\n" + "WHERE idSala = ? \r\n"
				+ "  AND estado = 'reservado' \r\n" + "  AND ? BETWEEN fechaIni AND fechaFin;";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

			pst.setInt(1, idSala);
			pst.setString(2, fecha.toString());

			try (ResultSet rs = pst.executeQuery()) {
				List<String> horasReservadas = new ArrayList<>();
				while (rs.next()) {
					int inicio = Integer.parseInt(rs.getString("horaInicio").split(":")[0]);
					int fin = Integer.parseInt(rs.getString("horaFin").split(":")[0]);
					for (int i = inicio; i < fin; i++) {
						horasReservadas.add(String.format("%02d:00-%02d:00", i, i + 1));
					}
				}
				disponibles.removeAll(horasReservadas);
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener horas disponibles: " + e.getMessage(), e);
		}

		return disponibles;
	}

	public boolean horasSeguidas(String id, int idSala, LocalDate fecha, int hora) {
		String sql = "SELECT horaInicio, horaFin FROM ReservasSalas "
				+ "WHERE idSala = ? AND estado = 'reservado' AND ? BETWEEN fechaIni AND fechaFin "
				+ "AND idSolicitante = ?";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

			pst.setInt(1, idSala);
			pst.setString(2, fecha.toString());
			pst.setString(3, id);

			try (ResultSet rs = pst.executeQuery()) {
				while (rs.next()) {
					int inicio = Integer.parseInt(rs.getString("horaInicio").split(":")[0]);
					int fin = Integer.parseInt(rs.getString("horaFin").split(":")[0]);

					if (hora == inicio - 1 || hora == fin) {
						return true;
					}
				}
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error al comprobar horas contiguas: " + e.getMessage(), e);
		}

		return false;
	}

	public void crearReservaPersonal(String dniSolicitante, int idSala, String fecha, String hora) {
		String horaInicioStr = hora.split("-")[0];
		String horaFinStr = hora.split("-")[1];

		LocalTime horaInicio = LocalTime.parse(horaInicioStr.trim());
		LocalTime horaFin = LocalTime.parse(horaFinStr.trim());
		String sql = "INSERT INTO ReservasSalas "
				+ "(idSala, fechaIni, fechaFin, horaInicio, horaFin, idSolicitante, estado) "
				+ "VALUES (?, ?, ?, ?, ?, ?, 'reservado')";

		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

			ps.setInt(1, idSala);
			ps.setString(2, fecha);
			ps.setString(3, fecha);
			ps.setString(4, horaInicio.toString());
			ps.setString(5, horaFin.toString());
			ps.setString(6, dniSolicitante);

			ps.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
		}

	}
}
