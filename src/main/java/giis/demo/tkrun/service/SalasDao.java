package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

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

	public ArrayList<Integer> getSalasDisponibles(String fecha, String horaInicio, String horaFin) {

		ArrayList<Integer> salasDisponibles = new ArrayList<>();

		String sql = "SELECT s.idSala FROM Salas s WHERE s.idSala NOT IN (SELECT r.idSala "
				+ "FROM ReservasSalas r WHERE r.estado = 'reservado' AND DATE(?) "
				+ "BETWEEN DATE(r.fechaIni) AND DATE(r.fechaFin) AND ("
				+ "(TIME(?) >= TIME(r.horaInicio) AND TIME(?) < TIME(r.horaFin)) "
				+ "OR (TIME(?) > TIME(r.horaInicio) AND TIME(?) <= TIME(r.horaFin))"
				+ "OR (TIME(r.horaInicio) >= TIME(?) AND TIME(r.horaFin) <= TIME(?))))";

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

	public List<String> getNombresSalas() {
		List<String> salas = new ArrayList<>();

		String sql = "SELECT nombre FROM salas";
		try (Connection cn = db.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					salas.add(rs.getString("nombre"));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return salas;
	}

	public String getActividadPorSala(int idSala, String fecha, String horaIni, String horaFin) {
	    // Ajustar hora con segundos si es necesario
	    if (horaIni.length() == 5) horaIni += ":00";
	    if (horaFin.length() == 5) horaFin += ":00";

	    String sql = "SELECT a.nombre " +
	                 "FROM ReservasSalas r " +
	                 "JOIN Actividades a ON r.idActividad = a.idActividad " +
	                 "WHERE r.idSala = ? " +
	                 "AND r.estado = 'reservado' " +
	                 "AND r.fechaIni <= ? AND r.fechaFin >= ? " +
	                 "AND r.horaInicio < ? AND r.horaFin > ? " + // 🔹 misma lógica que existeReserva
	                 "LIMIT 1";

	    try (Connection con = db.getConnection();
	         PreparedStatement pst = con.prepareStatement(sql)) {

	        pst.setInt(1, idSala);
	        pst.setDate(2, Date.valueOf(fecha));
	        pst.setDate(3, Date.valueOf(fecha));
	        pst.setTime(4, Time.valueOf(horaFin));
	        pst.setTime(5, Time.valueOf(horaIni));

	        try (ResultSet rs = pst.executeQuery()) {
	            if (rs.next()) {
	                return rs.getString("nombre");
	            }
	        }
	    } catch (SQLException e) {
	        throw new RuntimeException("Error al obtener la actividad por sala: " + e.getMessage(), e);
	    }
	    return null;
	}


	public ArrayList<Integer> getTodasLasSalas() {
		ArrayList<Integer> salas = new ArrayList<>();
		String sql = "SELECT idSala FROM Salas";

		try (Connection conn = db.getConnection();
				PreparedStatement pst = conn.prepareStatement(sql);
				ResultSet rs = pst.executeQuery()) {
			while (rs.next()) {
				salas.add(rs.getInt("idSala"));
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener todas las salas: " + e.getMessage(), e);
		}
		return salas;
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