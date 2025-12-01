package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.CorreoDto;
import giis.demo.tkrun.model.CorreoDto.CorreoEstado;
import giis.demo.util.Database;

public class CorreoDao {

	private Database db = new Database();

	public void createCorreo(String dniSolicitante, String asunto, String texto) {
		String sql = "INSERT INTO Correos (dniSolicitante, asunto, mensaje) VALUES (?, ?, ?)";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

			pst.setString(1, dniSolicitante);
			pst.setString(2, asunto);
			pst.setString(3, texto);

			pst.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("Error al crear el correo: " + e.getMessage(), e);
		}
	}

	public List<CorreoDto> getCorreos() {
		String sql = "SELECT idCorreo, dniSolicitante, asunto, mensaje, fechaEnvio, leido, estado "
				+ "FROM Correos ORDER BY fechaEnvio DESC";

		List<CorreoDto> lista = new ArrayList<>();

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

			try (ResultSet rs = pst.executeQuery()) {
				while (rs.next()) {
					boolean isLeido = rs.getInt("leido") == 1;
					String estadoStr = rs.getString("estado");
					CorreoEstado estadoEnum = CorreoEstado.valueOf(estadoStr.toUpperCase());
					CorreoDto correo = new CorreoDto(rs.getInt("idCorreo"), rs.getString("dniSolicitante"),
							rs.getString("asunto"), rs.getString("mensaje"), rs.getString("fechaEnvio"), isLeido,
							estadoEnum);

					lista.add(correo);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al leer los correos: " + e.getMessage(), e);
		}

		return lista;
	}

	public void marcarLeido(int idCorreo) {
		String sql = "UPDATE Correos SET leido = 1 WHERE idCorreo = ?";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, idCorreo);
			pst.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Error al marcar como leído el correo " + idCorreo + ": " + e.getMessage(), e);
		}
	}

	public void eliminarCorreo(int idCorreo) {
		String sql = "UPDATE Correos SET estado = 'borrado' WHERE idCorreo = ?";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, idCorreo);
			pst.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Error al eliminar el correo " + idCorreo + ": " + e.getMessage(), e);
		}
	}

	public CorreoDto getCorreoById(int idCorreo) {
		String sql = "SELECT idCorreo, dniSolicitante, asunto, mensaje, fechaEnvio, leido, estado "
				+ "FROM Correos WHERE idCorreo = ? ORDER BY fechaEnvio DESC";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, idCorreo);
			try (ResultSet rs = pst.executeQuery()) {

				if (rs.next()) {
					boolean isLeido = rs.getInt("leido") == 1;
					String estadoStr = rs.getString("estado");
					CorreoEstado estadoEnum = CorreoEstado.valueOf(estadoStr.toUpperCase());
					CorreoDto correo = new CorreoDto(rs.getInt("idCorreo"), rs.getString("dniSolicitante"),
							rs.getString("asunto"), rs.getString("mensaje"), rs.getString("fechaEnvio"), isLeido,
							estadoEnum);
					return correo;

				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al leer los correos: " + e.getMessage(), e);
		}

		return null;
	}
}