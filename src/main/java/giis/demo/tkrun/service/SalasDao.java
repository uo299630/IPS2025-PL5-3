package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import giis.demo.util.Database;

public class SalasDao {

	private Database db = new Database();

	// Devuelve los nombres de las salas asociadas a una instalación
	public String[] getNombreDeSalasPorId(int idInstalacion) {
		ArrayList<String> lista = new ArrayList<>();
		String sql = "SELECT nombre FROM Salas WHERE idInstalaciones = ?";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

			pst.setInt(1, idInstalacion);
			try (ResultSet rs = pst.executeQuery()) {
				while (rs.next()) {
					lista.add(rs.getString("nombre"));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener nombres de salas: " + e.getMessage(), e);
		}

		return lista.toArray(new String[0]);
	}

	// Devuelve las salas disponibles en una fecha y rango horario
	public ArrayList<Integer> getSalasDisponibles(String fecha, String horaInicio, String horaFin) {
		ArrayList<Integer> salasDisponibles = new ArrayList<>();

		String sql = "SELECT s.idSalaFROM Salas sWHERE s.estado = " + "'sin reservar'OR s.idSala NOT IN "
				+ "(SELECT r.idSala FROM ReservasSalas rWHERE r.fechaReserva = ?AND "
				+ "r.estado = 'reservado'AND ((r.horaInicio <= ? AND r.horaFin > ?)OR "
				+ "(r.horaInicio < ? AND r.horaFin >= ?)OR (r.horaInicio >= ? AND r.horaFin <= ?)))";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

			pst.setString(1, fecha);
			pst.setString(2, horaInicio);
			pst.setString(3, horaInicio);
			pst.setString(4, horaFin);
			pst.setString(5, horaFin);
			pst.setString(6, horaInicio);
			pst.setString(7, horaFin);

			try (ResultSet rs = pst.executeQuery()) {
				while (rs.next()) {
					salasDisponibles.add(rs.getInt("idSala"));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al consultar salas disponibles: " + e.getMessage(), e);
		}

		return salasDisponibles;
	}

	// Cambia el estado general de una sala (opcional)
	public void actualizarEstadoSala(int idSala, String estado) {
		String sql = "UPDATE Salas SET estado=? WHERE idSala=?";
		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setString(1, estado);
			pst.setInt(2, idSala);
			pst.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Error al actualizar estado de sala: " + e.getMessage(), e);
		}
	}

	public int getIdSalaPorNombre(String nombreSala) {
		String sql = "SELECT idsala FROM salas WHERE nombre = ?";
		try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, nombreSala);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getInt("idsala");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return -1; // no encontrada
	}

	public int getIdInstalacionBySala(int idSala) {
		String sql = "SELECT idInstalaciones FROM Salas WHERE idSala = ?";
		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, idSala);
			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("idInstalaciones");
				} else {
					throw new RuntimeException("Sala no encontrada: " + idSala);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener idInstalacion: " + e.getMessage(), e);
		}
	}

}
