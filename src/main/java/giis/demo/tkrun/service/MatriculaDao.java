package giis.demo.tkrun.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.MatriculaDto;
import giis.demo.util.Database;

public class MatriculaDao {
	 private final Database db = new Database();

	    // ---------- Consultas básicas ----------


	 public List<MatriculaDto> listarActivas() {
		    final String sql = "SELECT idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado"
		    		+ " FROM Matriculas"
		    		+ " WHERE estado='activo' ORDER BY idMatricula";
		    List<MatriculaDto> out = new ArrayList<>();
		    try (Connection c = db.getConnection();
		         PreparedStatement ps = c.prepareStatement(sql);
		         ResultSet rs = ps.executeQuery()) {
		        while (rs.next()) out.add(map(rs));
		    } catch (SQLException e) {
		        throw new RuntimeException("Error listando matrículas activas", e);
		    }
		    return out;
		}
	 
	 
	 
	 public MatriculaDto findById(int idMatricula) {
	        String sql = "SELECT idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado " +
	                     "FROM Matriculas WHERE idMatricula=?";
	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql)) {
	            ps.setInt(1, idMatricula);
	            try (ResultSet rs = ps.executeQuery()) {
	                if (!rs.next()) return null; // ← no existe: devolvemos null
	                MatriculaDto m = new MatriculaDto();
	               m = map(rs);
	                return m;
	            }
	        } catch (SQLException e) {
	            throw new RuntimeException("Error leyendo matrícula id=" + idMatricula, e);
	        }
	    }

	    // Lista matrículas ACTIVAS de una actividad
	    public List<MatriculaDto> listarPorActividadActivas(int idActividad) {
	        String sql =
	            "SELECT idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado " +
	            "FROM Matriculas WHERE idActividad=? AND estado='activo' " +
	            "ORDER BY fechaIni";

	        List<MatriculaDto> out = new ArrayList<>();
	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql)) {

	            ps.setInt(1, idActividad);
	            try (ResultSet rs = ps.executeQuery()) {
	                while (rs.next()) {
	                    out.add(map(rs));
	                }
	            }
	        } catch (SQLException e) {
	            throw new RuntimeException("Error listando matrículas de la actividad " + idActividad, e);
	        }
	        return out;
	    }

	    // Lista matrículas ACTIVAS de un solicitante
	    public List<MatriculaDto> listarPorSolicitanteActivas(String dniSolicitante) {
	        String sql =
	            "SELECT idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado " +
	            "FROM Matriculas WHERE dniSolicitante=? AND estado='activo' " +
	            "ORDER BY fechaIni";

	        List<MatriculaDto> out = new ArrayList<>();
	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql)) {

	            ps.setString(1, dniSolicitante);
	            try (ResultSet rs = ps.executeQuery()) {
	                while (rs.next()) {
	                    out.add(map(rs));
	                }
	            }
	        } catch (SQLException e) {
	            throw new RuntimeException("Error listando matrículas del solicitante " + dniSolicitante, e);
	        }
	        return out;
	    }

	    // ¿El solicitante ya está matriculado ACTIVAMENTE en esa actividad?
	    public boolean yaMatriculado(String dniSolicitante, int idActividad) {
	        String sql =
	            "SELECT 1 FROM Matriculas " +
	            "WHERE dniSolicitante=? AND idActividad=? AND estado='activo' " +
	            "LIMIT 1";

	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql)) {

	            ps.setString(1, dniSolicitante);
	            ps.setInt(2, idActividad);

	            try (ResultSet rs = ps.executeQuery()) {
	                if (rs.next()) {
	                    return true;
	                } else {
	                    return false;
	                }
	            }
	        } catch (SQLException e) {
	            throw new RuntimeException("Error comprobando duplicado de matrícula", e);
	        }
	    }

	    // Cuenta matrículas ACTIVAS de una actividad (para plazas libres)
	    public int contarActivasPorActividad(int idActividad) {
	        String sql =
	            "SELECT COUNT(*) AS total FROM Matriculas " +
	            "WHERE idActividad=? AND estado='activo'";

	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql)) {

	            ps.setInt(1, idActividad);
	            try (ResultSet rs = ps.executeQuery()) {
	                if (rs.next()) {
	                    return rs.getInt("total");
	                } else {
	                    return 0;
	                }
	            }
	        } catch (SQLException e) {
	            throw new RuntimeException("Error contando matrículas activas de actividad " + idActividad, e);
	        }
	    }

	    // ---------- Altas/Bajas ----------

	    // Crea matrícula (alta) con CURRENT_DATE como fechaIni; devuelve id generado
	    public int crearMatricula(String dniSolicitante, int idActividad, BigDecimal precio) {
	        final String sql =
	            "INSERT INTO Matriculas (dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado) " +
	            "SELECT ?, a.idActividad, ?, " +
	            "       CASE WHEN DATE('now') < a.fechaIni THEN a.fechaIni ELSE DATE('now') END AS fIni, " +
	            "       a.fechaFin, 'activo' " +
	            "FROM Actividades a " +
	            "WHERE a.idActividad=?";

	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
	            ps.setString(1, dniSolicitante);
	            ps.setBigDecimal(2, precio);
	            ps.setInt(3, idActividad);

	            int inserted = ps.executeUpdate();
	            if (inserted == 0)
	                throw new RuntimeException("No se encontró la actividad " + idActividad + " para obtener sus fechas.");

	            try (ResultSet rs = ps.getGeneratedKeys()) {
	                return rs.next() ? rs.getInt(1) : -1;
	            }
	        } catch (SQLException e) {
	            throw new RuntimeException("Error creando matrícula", e);
	        }
	    }


	    public boolean darDeBaja(int idMatricula) {
	        final String sql =
	            "UPDATE Matriculas " +
	            "SET estado='borrado', fechaFin=DATE('now') " +
	            "WHERE idMatricula=? AND estado='activo'";
	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql)) {
	            ps.setInt(1, idMatricula);
	            int updated = ps.executeUpdate();
	            return updated > 0;
	        } catch (SQLException e) {
	            throw new RuntimeException("Error dando de baja la matrícula id=" + idMatricula + ": " + e.getMessage(), e);
	        }
	    }
	    
	   
	    
	    /** Devuelve el idActividad de una matrícula (null si no existe). */
	    public Integer obtenerIdActividadPorMatricula(int idMatricula) {
	        String sql = "SELECT idActividad FROM Matriculas WHERE idMatricula=?";
	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql)) {

	            ps.setInt(1, idMatricula);
	            try (ResultSet rs = ps.executeQuery()) {
	                if (rs.next()) {
	                    int id = rs.getInt("idActividad");
	                    return id;
	                }
	                return null; // no existe la matrícula
	            }
	        } catch (SQLException e) {
	            throw new RuntimeException("Leyendo idActividad de la matrícula " + idMatricula, e);
	        }
	    }
	    
	 // Precio de una matrícula concreta (para devolver o reciclar)
	    public BigDecimal obtenerPrecioMatricula(int idMatricula) {
	        final String sql = "SELECT precio FROM Matriculas WHERE idMatricula=?";
	        try (Connection c = db.getConnection();
	        		PreparedStatement ps = c.prepareStatement(sql)) {
	            ps.setInt(1, idMatricula);
	            try (ResultSet rs = ps.executeQuery()) {
	                if (!rs.next()) return null;
	                return BigDecimal.valueOf(rs.getDouble("precio"));
	            }
	        } catch (Exception e) {
	            throw new RuntimeException("Leyendo precio de matrícula " + idMatricula, e);
	        }
	    }

	    
	    private MatriculaDto map(ResultSet rs) throws SQLException {
	        int idMatricula     = rs.getInt("idMatricula");
	        String dniSolicitante = rs.getString("dniSolicitante");
	        int idActividad     = rs.getInt("idActividad");
	        BigDecimal precio   = rs.getBigDecimal("precio");

	        LocalDate fechaIni  = parseLocalDate(rs, "fechaIni");
	        LocalDate fechaFin  = parseLocalDate(rs, "fechaFin");

	        String estado       = rs.getString("estado");

	        return new MatriculaDto(idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado);
	    }
	    
	    private LocalDate parseLocalDate(ResultSet rs, String col) throws SQLException {
	        String s = rs.getString(col);          
	        if (s == null || s.isBlank()) return null;
	        if (s.length() >= 10) s = s.substring(0, 10); 
	        try {
	            return LocalDate.parse(s);         
	        } catch (DateTimeParseException e) {
	            return null;                        
	        }
	    }
	    
	    public void mostrarMatriculas() {
	        String sql = "SELECT idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado FROM Matriculas";

	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql);
	             ResultSet rs = ps.executeQuery()) {

	            System.out.println("\n=== LISTADO DE MATRICULAS ===");
	            while (rs.next()) {
	                System.out.printf("ID: %d | Solicitante: %s | Actividad: %d | Precio: %s | Estado: %s | Inicio: %s | Fin: %s%n",
	                        rs.getInt("idMatricula"),
	                        rs.getString("dniSolicitante"),
	                        rs.getInt("idActividad"),
	                        rs.getBigDecimal("precio"),
	                        rs.getString("estado"),
	                        rs.getString("fechaIni"),
	                        rs.getString("fechaFin"));
	            }
	            System.out.println("==============================\n");

	        } catch (SQLException e) {
	            throw new RuntimeException("Error mostrando matrículas", e);
	        }
	    }

}
