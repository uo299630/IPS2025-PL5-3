package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.util.Database;

public class SolicitanteDao {

	Database db = new Database();

	public List<SolicitanteDto> findAll() {

		List<SolicitanteDto> aux = new ArrayList<SolicitanteDto>();

		String sql = "Select * from Solicitantes s ORDER BY s.nombre ";

		try (Connection cn = db.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {

					aux.add(mapSolicitante(rs));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return aux;
	}

	public SolicitanteDto findByDni(String dni) {
		String sql = "SELECT * from Solicitantes WHERE dniSolicitantes = ? AND estado = 'activo'";
		try (Connection cn = db.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setString(1, dni);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapSolicitante(rs);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * Devuelve los solicitantes que tienen al menos una matrícula ACTIVA en el
	 * trimestre dado.
	 */
	public List<SolicitanteDto> listarPorTrimestre(int idTrimestre) {
		final String sql = "SELECT DISTINCT s.dniSolicitantes AS dni, s.nombre, s.apellido, "
				+ "       s.tieneTarjeta AS tarjeta, s.estado AS estado " + "FROM Solicitantes s "
				+ "JOIN Matriculas m  ON m.dniSolicitante = s.dniSolicitantes "
				+ "JOIN Actividades a ON a.idActividad   = m.idActividad "
				+ "WHERE a.idTrimestre = ? AND m.estado='activo' " + "ORDER BY s.apellido, s.nombre";

		List<SolicitanteDto> out = new ArrayList<>();
		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

			ps.setInt(1, idTrimestre);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					SolicitanteDto s = new SolicitanteDto(rs.getString("dni"), rs.getString("nombre"),
							rs.getString("apellido"), rs.getBoolean("tarjeta"), // mapea tieneTarjeta (0/1) a
							// boolean
							rs.getString("estado"));
					out.add(s);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error listando solicitantes del trimestre " + idTrimestre, e);
		}
		return out;
	}

	public SolicitanteDto mapSolicitante(ResultSet rs) throws SQLException {
		boolean tieneTarjeta = rs.getInt("tieneTarjeta") == 1;
		boolean esUniversitario = rs.getInt("esUniversitario") == 1;
<<<<<<< HEAD
		return new SolicitanteDto(rs.getString("dniSolicitantes"), rs.getString("nombre"), rs.getString("apellido"),
				tieneTarjeta, rs.getString("estado"), esUniversitario, rs.getString("telefono"));
=======
		boolean esEntidad = rs.getInt("esEntidad") == 1;
		return new SolicitanteDto(rs.getString("dniSolicitantes"), rs.getString("nombre"), rs.getString("apellido")
				, tieneTarjeta, esUniversitario, rs.getString("estado"), rs.getString("telefono"), rs.getString("correo")
				, rs.getString("contraseña"), esEntidad);
>>>>>>> refs/heads/32351
	}

	public boolean validarCredencialesCompletas(String idSolicitante, String correo, String password) {
		String sql = "SELECT COUNT(*) FROM Solicitantes WHERE dniSolicitantes = ? AND correo = ? AND contraseña = ?";

		try (Connection c = db.getConnection(); PreparedStatement pst = c.prepareStatement(sql)) {

			pst.setString(1, idSolicitante);
			pst.setString(2, correo);
			pst.setString(3, password);

			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1) > 0;
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error validando credenciales completas: " + e.getMessage(), e);
		}
		return false;
	}
}