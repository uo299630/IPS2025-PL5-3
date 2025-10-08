package giis.demo.tkrun.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.MatriculaDto;
import giis.demo.util.Database;

public class MatriculaDao {
	 private final Database db = new Database();

	    // ---------- Consultas básicas ----------

	    // Devuelve la matrícula por id o null si no existe
	    public MatriculaDto findById(int idMatricula) {
	        String sql =
	            "SELECT idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado " +
	            "FROM Matriculas WHERE idMatricula=?";

	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql)) {

	            ps.setInt(1, idMatricula);

	            try (ResultSet rs = ps.executeQuery()) {
	                if (rs.next()) {
	                    return map(rs);
	                } else {
	                    return null;
	                }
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
	        String sql =
	            "INSERT INTO Matriculas (dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado) " +
	            "VALUES (?, ?, ?, CURRENT_DATE, NULL, 'activo')";

	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

	            ps.setString(1, dniSolicitante);
	            ps.setInt(2, idActividad);
	            ps.setBigDecimal(3, precio);
	            ps.executeUpdate();

	            try (ResultSet rs = ps.getGeneratedKeys()) {
	                if (rs.next()) {
	                    return rs.getInt(1);
	                } else {
	                    return -1;
	                }
	            }
	        } catch (SQLException e) {
	            throw new RuntimeException("Error creando matrícula", e);
	        }
	    }

	    // Marca la matrícula como "borrado" y pone fechaFin = CURRENT_DATE
	    public void darDeBaja(int idMatricula) {
	        String sql =
	            "UPDATE Matriculas SET estado='borrado', fechaFin=CURRENT_DATE " +
	            "WHERE idMatricula=? AND estado='activo'";

	        try (Connection c = db.getConnection();
	             PreparedStatement ps = c.prepareStatement(sql)) {

	            ps.setInt(1, idMatricula);
	            ps.executeUpdate();
	        } catch (SQLException e) {
	            throw new RuntimeException("Error dando de baja la matrícula id=" + idMatricula, e);
	        }
	    }
	    
	    private MatriculaDto map(ResultSet rs) throws SQLException {
	        int idMatricula = rs.getInt("idMatricula");
	        String dniSolicitante = rs.getString("dniSolicitante");
	        int idActividad = rs.getInt("idActividad");
	        BigDecimal precio = rs.getBigDecimal("precio");

	        java.sql.Date fIni = rs.getDate("fechaIni");
	        java.sql.Date fFin = rs.getDate("fechaFin");

	        LocalDate fechaIni = null;
	        if (fIni != null) {
	            fechaIni = fIni.toLocalDate();
	        }

	        LocalDate fechaFin = null;
	        if (fFin != null) {
	            fechaFin = fFin.toLocalDate();
	        }

	        String estado = rs.getString("estado");

	        return new MatriculaDto(idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado);
	    }
}
