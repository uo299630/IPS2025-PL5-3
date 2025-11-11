package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import giis.demo.util.Database;

public class InstalacionesDao {
	private Database db = new Database();

	/**
	 * Devuelve un mapa con las instalaciones disponibles: nombre -> idInstalaciones
	 */
	public Map<String, Integer> obtenerInstalacionesDisponibles() {
		Map<String, Integer> mapa = new HashMap<>();
		String sql = "SELECT idInstalaciones FROM Instalaciones WHERE estado = 'sin reservar'";

		try (Connection conn = db.getConnection();
				PreparedStatement pst = conn.prepareStatement(sql);
				ResultSet rs = pst.executeQuery()) {

			while (rs.next()) {
				mapa.put(rs.getString("nombre"), rs.getInt("idInstalaciones"));
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener instalaciones: " + e.getMessage());
		}
		return mapa;
	}

	/**
	 * Guarda una nueva reserva en la base de datos.
	 */
	public void guardarEnBaseDeDatos(int idSala, int idActividad, String fechaInicioStr, String fechaFinStr,
			String horaIniStr, String horaFinStr) {
		try (Connection con = db.getConnection()) {

// 🔹 Aseguramos formato HH:mm:ss
			if (horaIniStr.length() == 5)
				horaIniStr += ":00";
			if (horaFinStr.length() == 5)
				horaFinStr += ":00";

			LocalDate fechaInicio = LocalDate.parse(fechaInicioStr);
			LocalDate fechaFin = LocalDate.parse(fechaFinStr);
			Time horaIni = Time.valueOf(horaIniStr);
			Time horaFin = Time.valueOf(horaFinStr);

			PreparedStatement pst = con.prepareStatement(
					"INSERT INTO reservassalas (idSala, idActividad, fechaIni, fechaFin, horaInicio, horaFin, estado) "
							+ "VALUES (?, ?, ?, ?, ?, ?, 'reservado')");

			pst.setInt(1, idSala);
			pst.setInt(2, idActividad);
			pst.setDate(3, Date.valueOf(fechaInicio));
			pst.setDate(4, Date.valueOf(fechaFin));
			pst.setTime(5, horaIni);
			pst.setTime(6, horaFin);

			pst.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String[] getInstalacionesId() {
		ArrayList<String> lista = new ArrayList<>();
		String sql = "SELECT idInstalaciones FROM Instalaciones";

		try (Connection conn = db.getConnection();
				PreparedStatement pst = conn.prepareStatement(sql);
				ResultSet rs = pst.executeQuery()) {

			while (rs.next()) {
				lista.add(String.valueOf(rs.getInt("idInstalaciones")));
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener instalaciones disponibles: " + e.getMessage(), e);
		}

		return lista.toArray(new String[0]);
	}

	public String getDinero(Object selectedItem) {
		if (selectedItem == null) {
			return "0";
		}

		String idStr = selectedItem.toString().trim();
		if (idStr.isEmpty()) {
			return "0";
		}

		int id = Integer.parseInt(idStr);
		String sql = "SELECT precio FROM instalaciones WHERE idInstalaciones = ?";
		String dinero = "0";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

			pst.setInt(1, id);
			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					dinero = String.valueOf(rs.getDouble("precio"));
				}
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener precio de la instalación: " + e.getMessage(), e);
		}

		return dinero;
	}

	public boolean existeReserva(int idSala, String fechaInicioStr, String fechaFinStr, String horaIniStr,
			String horaFinStr) {
		try (Connection con = db.getConnection()) {

// 🔹 Aseguramos formato con segundos
			if (horaIniStr.length() == 5)
				horaIniStr += ":00";
			if (horaFinStr.length() == 5)
				horaFinStr += ":00";

			LocalDate fechaInicio = LocalDate.parse(fechaInicioStr);
			LocalDate fechaFin = LocalDate.parse(fechaFinStr);
			Time horaIni = Time.valueOf(horaIniStr);
			Time horaFin = Time.valueOf(horaFinStr);

			PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM reservassalas WHERE idSala = ? AND "
					+ "((fechaIni <= ? AND fechaFin >= ?) " + "AND (horaInicio < ? AND horaFin > ?))");

			pst.setInt(1, idSala);
			pst.setDate(2, Date.valueOf(fechaFin));
			pst.setDate(3, Date.valueOf(fechaInicio));
			pst.setTime(4, horaFin);
			pst.setTime(5, horaIni);

			ResultSet rs = pst.executeQuery();
			rs.next();
			return rs.getInt(1) > 0;

		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	public List<String> listarInstalacionesDisponibles() {
		List<String> lista = new ArrayList<>();
		String sql = "SELECT s.nombre, i.idInstalaciones " + "FROM Salas s "
				+ "JOIN Instalaciones i ON s.idInstalaciones = i.idInstalaciones " + "WHERE i.estado = 'sin reservar'";

		try (Connection conn = db.getConnection();
				PreparedStatement pst = conn.prepareStatement(sql);
				ResultSet rs = pst.executeQuery()) {

			while (rs.next()) {
				String nombre = rs.getString("nombre");
				int id = rs.getInt("idInstalaciones");
				lista.add(nombre + ";" + id);
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error al listar instalaciones disponibles: " + e.getMessage(), e);
		}

		return lista;
	}

	/**
	 * Devuelve el precio de una instalación dado su id
	 */
	public double getPrecioById(int idInstalacion) {
		String sql = "SELECT precio FROM Instalaciones WHERE idInstalaciones = ?";
		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

			pst.setInt(1, idInstalacion);
			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					return rs.getDouble("precio");
				} else {
					throw new RuntimeException("Instalacion no encontrada: " + idInstalacion);
				}
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener precio: " + e.getMessage(), e);
		}
	}

}