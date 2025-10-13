package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.util.Database;

public class ActividadDao {

	private Database db = new Database();

	private static final java.time.format.DateTimeFormatter FMT = java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;

	
	 public List<ActividadDto> listarOfertaTrimestre(int idTrimestre) {
	        String sql =
	            "SELECT a.idActividad, a.nombre, a.plazasMin, a.plazasMax, " +
	            "       a.fechaIni, a.fechaFin, a.tipo, a.dniMonitores, " +
	            "       a.duracion, a.dias, a.responsable, a.anulada, a.estado, a.idTrimestre " +
	            "FROM Actividades a " +
	            "WHERE a.idTrimestre = ? " +
	            "  AND a.anulada = 0 " +
	            "  AND a.estado = 'activo' " +
	            "ORDER BY a.fechaIni, a.nombre";

	        List<ActividadDto> out = new ArrayList<ActividadDto>();
	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql)) {
	            ps.setInt(1, idTrimestre);
	            try (ResultSet rs = ps.executeQuery()) {
	                while (rs.next()) {
	                    out.add(mapActividad(rs));
	                }
	            }
	        } catch (SQLException e) {
	            throw new RuntimeException("listarOfertaTrimestre(" + idTrimestre + "): " + e.getMessage(), e);
	        }
	        return out;
	    }

	// Devuelve la actividad (activa y no anulada) o null si no existe/no está
	// disponible
	 public ActividadDto findById(int idActividad) {
	        String sql =
	            "SELECT a.idActividad, a.nombre, a.plazasMin, a.plazasMax, " +
	            "       a.fechaIni, a.fechaFin, a.tipo, a.dniMonitores, a.duracion, a.dias, " +
	            "       a.responsable, a.anulada, a.estado, a.idTrimestre " +
	            "FROM Actividades a " +
	            "WHERE a.idActividad = ? " +
	            "  AND a.anulada = 0 " +
	            "  AND a.estado = 'activo' " +
	            "LIMIT 1";
	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql)) {
	            ps.setInt(1, idActividad);
	            try (ResultSet rs = ps.executeQuery()) {
	                if (rs.next()) return mapActividad(rs);
	                return null;
	            }
	        } catch (SQLException e) {
	            throw new RuntimeException("findById(" + idActividad + "): " + e.getMessage(), e);
	        }
	    }

	// Cuenta matriculados activos en una actividad (ajuste el filtro estado si su
	// tabla no lo usa)
	public int contarMatriculados(int idActividad) {
		String sql = "SELECT COUNT(*) AS total FROM Matriculas WHERE idActividad = ? " + "AND estado = 'activo' ";
		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idActividad);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? rs.getInt("total") : 0;
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error contando matriculados de actividad id=" + idActividad, e);
		}
	}

	// Añada esto dentro de ActividadDao

	private ActividadDto mapActividad(ResultSet rs) {
		  try {
		        int idActividad = rs.getInt("idActividad");
		        String nombre = rs.getString("nombre");
		        int plazasMin = rs.getInt("plazasMin");
		        int plazasMax = rs.getInt("plazasMax");

		        // leer como String y parsear
		        LocalDate fechaIni = parseFecha(rs.getString("fechaIni"));
		        LocalDate fechaFin = parseFecha(rs.getString("fechaFin"));
		        
		      

		        String tipo = rs.getString("tipo");
		        String dniMonitores = rs.getString("dniMonitores");
		        String duracion = rs.getString("duracion");
		        String dias = rs.getString("dias");
		        String responsable = rs.getString("responsable");

		        boolean anulada = rs.getInt("anulada") == 1;
		        String estado = rs.getString("estado");
		        int idTrimestre = rs.getInt("idTrimestre");

		        return new ActividadDto(
		            idActividad, nombre, plazasMin, plazasMax,
		            fechaIni, fechaFin, tipo, dniMonitores,
		            duracion, dias, responsable, anulada, estado, idTrimestre
		        );
		    } catch (SQLException e) {
		        throw new RuntimeException("mapActividad(): " + e.getMessage(), e);
		    } catch (java.time.format.DateTimeParseException e) {
		        throw new RuntimeException("mapActividad(): fecha inválida (usar 'yyyy-MM-dd'). Detalle: " + e.getParsedString(), e);
		    }
	}
		  
		  private static LocalDate parseFecha(String s) {
			    if (s == null) return null;
			    String t = s.trim();
			    if (t.isEmpty()) return null;
			    return LocalDate.parse(t, FMT); // espera 'yyyy-MM-dd'
			}

}
