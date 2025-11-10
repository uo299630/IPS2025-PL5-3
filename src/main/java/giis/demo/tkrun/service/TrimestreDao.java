
package giis.demo.tkrun.service;

import java.time.LocalDate;
import giis.demo.tkrun.model.TrimestreDTO;
import giis.demo.util.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO para la gestión de trimestres.
 */
public class TrimestreDao {
	private Database db = new Database();

	public void insertarTrimestre(String nombre, LocalDate fechaIni, LocalDate fechaFin, LocalDate iniMatUni,
			LocalDate finMatUni, LocalDate iniMatFam, LocalDate finMatFam, LocalDate iniMatPub, LocalDate finMatPub,
			String estado) {

		String sql = "INSERT INTO Trimestre (nombre, fechaIni, fechaFin, numeroActividades, estado, "
				+ "fechaIniMatUni, fechaFinMatUni, fechaIniMatFam, fechaFinMatFam, fechaIniMatPub, fechaFinMatPub) "
				+ "VALUES (?, ?, ?, 0, ?, ?, ?, ?, ?, ?, ?)";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

			pst.setString(1, nombre);
			pst.setString(2, fechaIni.toString());
			pst.setString(3, fechaFin.toString());
			pst.setString(4, estado);
			pst.setString(5, iniMatUni.toString());
			pst.setString(6, finMatUni.toString());
			pst.setString(7, iniMatFam.toString());
			pst.setString(8, finMatFam.toString());
			pst.setString(9, iniMatPub.toString());
			pst.setString(10, finMatPub.toString());
			pst.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public int obtenerUltimoTrimestreId() {
		String sql = "SELECT idTrimestre FROM Trimestre ORDER BY idTrimestre DESC LIMIT 1";
		try (Connection conn = db.getConnection();
				PreparedStatement pst = conn.prepareStatement(sql);
				ResultSet rs = pst.executeQuery()) {
			if (rs.next())
				return rs.getInt("idTrimestre");
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return -1;
	}

	public void abrirPlazoLibre(int idTrimestre) {
		String sql = "UPDATE Trimestre SET estado='plazo_libre' WHERE idTrimestre=?";
		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, idTrimestre);
			pst.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public java.util.List<TrimestreDTO> getAllTrimestres() {
		java.util.List<TrimestreDTO> lista = new java.util.ArrayList<>();
		String sql = "SELECT * FROM Trimestre WHERE fechaIni IS NOT NULL ORDER BY idTrimestre DESC";
		try (Connection conn = db.getConnection();
				PreparedStatement pst = conn.prepareStatement(sql);
				ResultSet rs = pst.executeQuery()) {

			while (rs.next()) {
				TrimestreDTO t = new TrimestreDTO();
				t.setId(rs.getInt("idTrimestre"));
				t.setNombre(rs.getString("nombre"));
				t.setFechaIni(parseDate(rs.getString("fechaIni")));
				t.setFechaFin(parseDate(rs.getString("fechaFin")));
				t.setIniMatUni(parseDate(rs.getString("fechaIniMatUni")));
				t.setFinMatUni(parseDate(rs.getString("fechaFinMatUni")));
				t.setIniMatFam(parseDate(rs.getString("fechaIniMatFam")));
				t.setFinMatFam(parseDate(rs.getString("fechaFinMatFam")));
				t.setIniMatPub(parseDate(rs.getString("fechaIniMatPub")));
				t.setFinMatPub(parseDate(rs.getString("fechaFinMatPub")));

				t.setEstado(rs.getString("estado"));
				lista.add(t);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return lista;
	}

	// Actualiza los datos de un trimestre existente
	public void updateTrimestre(TrimestreDTO t) {
		String sql = "UPDATE Trimestre SET fechaIni=?, fechaFin=?, fechaIniMatUni=?, fechaFinMatUni=?, "
				+ "fechaIniMatFam=?, fechaFinMatFam=?, fechaIniMatPub=?, fechaFinMatPub=?, estado=? "
				+ "WHERE idTrimestre=?";
		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setString(1, t.getFechaIni().toString());
			pst.setString(2, t.getFechaFin().toString());
			pst.setString(3, t.getIniMatUni().toString());
			pst.setString(4, t.getFinMatUni().toString());
			pst.setString(5, t.getIniMatFam().toString());
			pst.setString(6, t.getFinMatFam().toString());
			pst.setString(7, t.getIniMatPub().toString());
			pst.setString(8, t.getFinMatPub().toString());
			pst.setString(9, t.getEstado());
			pst.setInt(10, t.getId());
			pst.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private LocalDate parseDate(String dateStr) {
		if (dateStr == null || dateStr.trim().isEmpty())
			return null;
		return LocalDate.parse(dateStr);
	}
	
	public TrimestreDTO obtenerTrimestrePorId(int i) {
		String sql = "Select * from Trimestre where idTrimestre = ?";
		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, i);
			ResultSet rs = pst.executeQuery();
			if(rs.next()) {
				TrimestreDTO t = new TrimestreDTO();
				t.setId(rs.getInt("idTrimestre"));
				t.setNombre(rs.getString("nombre"));
				t.setFechaIni(parseDate(rs.getString("fechaIni")));
				t.setFechaFin(parseDate(rs.getString("fechaFin")));
				t.setIniMatUni(parseDate(rs.getString("fechaIniMatUni")));
				t.setFinMatUni(parseDate(rs.getString("fechaFinMatUni")));
				t.setIniMatFam(parseDate(rs.getString("fechaIniMatFam")));
				t.setFinMatFam(parseDate(rs.getString("fechaFinMatFam")));
				t.setIniMatPub(parseDate(rs.getString("fechaIniMatPub")));
				t.setFinMatPub(parseDate(rs.getString("fechaFinMatPub")));

				t.setEstado(rs.getString("estado"));
				return t;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
		
	}
	
	public int getTrimestreByFecha(LocalDate fecha) {
	    String sql = "SELECT idTrimestre, fechaIni, fechaFin FROM Trimestre WHERE estado='activo'";

	    try (Connection cn = db.getConnection();
	         PreparedStatement ps = cn.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {
	            // Leer como String y parsear a LocalDate
	            String fechaIniStr = rs.getString("fechaIni");
	            String fechaFinStr = rs.getString("fechaFin");

	            LocalDate fechaIni = (fechaIniStr != null) ? LocalDate.parse(fechaIniStr) : null;
	            LocalDate fechaFin = (fechaFinStr != null) ? LocalDate.parse(fechaFinStr) : null;

	            if (fechaIni != null && fechaFin != null) {
	                if ((fecha.isEqual(fechaIni) || fecha.isAfter(fechaIni)) &&
	                    (fecha.isEqual(fechaFin) || fecha.isBefore(fechaFin))) {
	                    return rs.getInt("idTrimestre");
	                }
	            }
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return -1; // No se encontró trimestre
	}

}
