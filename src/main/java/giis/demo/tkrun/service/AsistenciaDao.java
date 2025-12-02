package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import giis.demo.util.Database;

public class AsistenciaDao {

	private Database db = new Database();

	public void registrarAsistencia(int idActividad, String dniSolicitante, LocalDate fecha, boolean presente) {
		String sqlCheck = "SELECT COUNT(*) FROM Asistencias WHERE idActividad=? AND dniSolicitante=? AND fecha=?";
		String sqlInsert = "INSERT INTO Asistencias (idActividad, dniSolicitante, fecha, presente) VALUES (?,?,?,?)";
		String sqlUpdate = "UPDATE Asistencias SET presente=? WHERE idActividad=? AND dniSolicitante=? AND fecha=?";
		
		try (Connection cn = db.getConnection(); 
				PreparedStatement check = cn.prepareStatement(sqlCheck)){
			check.setInt(1, idActividad);
			check.setString(2, dniSolicitante);
	        check.setString(3, fecha.toString());
	        
	        ResultSet rs = check.executeQuery();
	        rs.next();
	        boolean existe = rs.getInt(1) > 0;
	        
	        if(!existe) {
	        	try(PreparedStatement ps = cn.prepareStatement(sqlInsert)) {
	        		ps.setInt(1, idActividad);
					ps.setString(2, dniSolicitante);
					ps.setString(3, fecha.toString());
					ps.setInt(4, presente ? 1 : 0);
					ps.executeUpdate();
	        	}
	        }
	        else {
	        	try(PreparedStatement ps = cn.prepareStatement(sqlUpdate)) {
	        		ps.setInt(4, presente ? 1 : 0);
					ps.setInt(2, idActividad);
					ps.setString(3, dniSolicitante);
					ps.setString(4, fecha.toString());
					ps.executeUpdate();
	        	}
	        }
		} catch (SQLException e) {
	        e.printStackTrace();
	    }
		
	}

	public List<String> getAsistentes(int idActividad, LocalDate fecha) {
		List<String> lista = new ArrayList<>();

		String sql = "SELECT dniSolicitante FROM Asistencias WHERE idActividad=? AND fecha=? AND presente=1";
		try (Connection c = db.getConnection(); 
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idActividad);
			ps.setString(2, fecha.toString());
			try (ResultSet rs = ps.executeQuery()) {
				while(rs.next()) {
					lista.add(rs.getString("dniSolicitante"));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error comprobando duplicado de matrícula", e);
		}
		return lista;
	}
	
	public int contarAsistencias(String dniSolicitante, int idActividad) {
		String sql = "SELECT COUNT(*) FROM Asistencias WHERE dniSolicitante=? AND idActividad=? AND presente=1";
		try (Connection c = db.getConnection(); 
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, dniSolicitante);
			ps.setInt(2, idActividad);
			try (ResultSet rs = ps.executeQuery()) {
				if(rs.next()) {
					return rs.getInt(1);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return 0;
	}
	
	public int tiempoAsistidoTrimestre(String dniSolicitante, int idTrimestre) {
	    String sql = 
	        "SELECT SUM(a.duracion) AS totalMinutos " +
	        "FROM Asistencias asi " +
	        "JOIN Actividades a ON asi.idActividad = a.idActividad " +
	        "JOIN Trimestre t ON a.idTrimestre = t.idTrimestre " +
	        "WHERE asi.dniSolicitante = ? " +
	        "AND asi.presente = 1 " +
	        "AND t.idTrimestre = ?";

	    try (Connection c = db.getConnection();
	         PreparedStatement ps = c.prepareStatement(sql)) {

	        ps.setString(1, dniSolicitante);
	        ps.setInt(2, idTrimestre);

	        ResultSet rs = ps.executeQuery();
	        if (rs.next()) {
	            return rs.getInt("totalMinutos");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return 0;
	}

}
