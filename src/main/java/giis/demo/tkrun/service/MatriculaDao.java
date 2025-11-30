package giis.demo.tkrun.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MatriculaDto;
import giis.demo.util.Database;

public class MatriculaDao {
    private final Database db = new Database();

    // ---------- Consultas básicas ----------

    public List<MatriculaDto> listarActivas() {
	final String sql = "SELECT idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado, estadoActSolicitante"
	    + " FROM Matriculas"
	    + " WHERE estado='activo' ORDER BY idMatricula";
	List<MatriculaDto> out = new ArrayList<>();
	try (Connection c = db.getConnection();
	    PreparedStatement ps = c.prepareStatement(sql);
	    ResultSet rs = ps.executeQuery()) {
	    while (rs.next()) {
		out.add(map(rs));
	    }
	} catch (SQLException e) {
	    throw new RuntimeException("Error listando matrículas activas", e);
	}
	return out;
    }

    public MatriculaDto findById(int idMatricula) {
	String sql = "SELECT idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado, estadoActSolicitante "
	    + "FROM Matriculas WHERE idMatricula=?";
	try (Connection c = db.getConnection();
	    PreparedStatement ps = c.prepareStatement(sql)) {
	    ps.setInt(1, idMatricula);
	    try (ResultSet rs = ps.executeQuery()) {
		if (!rs.next()) {
		    return null; // no existe
		}
		return map(rs);
	    }
	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error leyendo matrícula id=" + idMatricula, e);
	}
    }

    // Lista matrículas ACTIVAS de una actividad
    public List<MatriculaDto> listarPorActividadActivas(int idActividad) {
	String sql = "SELECT idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado, estadoActSolicitante "
	    + "FROM Matriculas WHERE idActividad=? AND estado='activo' "
	    + "ORDER BY fechaIni";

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
	    throw new RuntimeException(
		"Error listando matrículas de la actividad " + idActividad, e);
	}
	return out;
    }

    // Lista matrículas ACTIVAS de un solicitante
    public List<MatriculaDto> listarPorSolicitanteActivas(
	String dniSolicitante) {
	String sql = "SELECT idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado, estadoActSolicitante "
	    + "FROM Matriculas WHERE dniSolicitante=? AND estado='activo' "
	    + "ORDER BY fechaIni";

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
	    throw new RuntimeException(
		"Error listando matrículas del solicitante " + dniSolicitante,
		e);
	}
	return out;
    }

    // ¿El solicitante ya está matriculado ACTIVAMENTE en esa actividad?
    public boolean yaMatriculado(String dniSolicitante, int idActividad) {
	String sql = "SELECT 1 FROM Matriculas "
	    + "WHERE dniSolicitante=? AND idActividad=? AND estado='activo' "
	    + "LIMIT 1";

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
	    throw new RuntimeException(
		"Error comprobando duplicado de matrícula", e);
	}
    }

    // Cuenta matrículas ACTIVAS de una actividad (para plazas libres)
    public int contarActivasPorActividad(int idActividad) {
	String sql = "SELECT COUNT(*) AS total FROM Matriculas "
	    + "WHERE idActividad=? AND estado='activo'";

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
	    throw new RuntimeException(
		"Error contando matrículas activas de actividad " + idActividad,
		e);
	}
    }

    // ---------- Altas/Bajas ----------

    // Crea matrícula (alta) con CURRENT_DATE como fechaIni; devuelve id
    public int crearMatricula(String dniSolicitante, int idActividad,
	BigDecimal precio) {
	final String sql = "INSERT INTO Matriculas "
	    + "(dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado, estadoActSolicitante) "
	    + "SELECT ?, a.idActividad, ?, "
	    + "       CASE WHEN DATE('now') < a.fechaIni THEN a.fechaIni ELSE DATE('now') END AS fIni, "
	    + "       a.fechaFin, 'activo', 'admitida' " + "FROM Actividades a "
	    + "WHERE a.idActividad = ?";

	try (Connection c = db.getConnection();
	    PreparedStatement ps = c.prepareStatement(sql,
		Statement.RETURN_GENERATED_KEYS)) {

	    ps.setString(1, dniSolicitante);
	    ps.setBigDecimal(2, precio);
	    ps.setInt(3, idActividad);

	    int inserted = ps.executeUpdate();
	    if (inserted == 0) {
		throw new RuntimeException("No se encontró la actividad "
		    + idActividad + " para obtener sus fechas.");
	    }

	    try (ResultSet rs = ps.getGeneratedKeys()) {
		if (rs.next()) {
		    return rs.getInt(1);
		}
		return -1;
	    }

	} catch (SQLException e) {
	    throw new RuntimeException("Error creando matrícula", e);
	}
    }

    public boolean darDeBaja(int idMatricula) {
	final String sql = "UPDATE Matriculas "
	    + "SET estado='borrado', fechaFin=DATE('now') "
	    + "WHERE idMatricula=? AND estado='activo'";
	try (Connection c = db.getConnection();
	    PreparedStatement ps = c.prepareStatement(sql)) {
	    ps.setInt(1, idMatricula);
	    int updated = ps.executeUpdate();
	    return updated > 0;
	} catch (SQLException e) {
	    throw new RuntimeException("Error dando de baja la matrícula id="
		+ idMatricula + ": " + e.getMessage(), e);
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
	    throw new RuntimeException(
		"Leyendo idActividad de la matrícula " + idMatricula, e);
	}
    }

    public String obtenerActividadPorMatricula(int idMatricula) {
	String sql = "SELECT a.nombre FROM Actividades a "
	    + "JOIN Matriculas m ON a.idActividad = m.idActividad "
	    + "WHERE m.idMatricula = ?";
	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sql)) {
	    ps.setInt(1, idMatricula);
	    try (ResultSet rs = ps.executeQuery()) {
		if (rs.next()) {
		    return rs.getString("nombre"); // Retorna el nombre de la
						   // actividad
		}
	    }
	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error obteniendo actividad de matrícula", e);
	}
	return null;
    }

    // Precio de una matrícula concreta (para devolver o reciclar)
    public BigDecimal obtenerPrecioMatricula(int idMatricula) {
	final String sql = "SELECT precio FROM Matriculas WHERE idMatricula=?";
	try (Connection c = db.getConnection();
	    PreparedStatement ps = c.prepareStatement(sql)) {
	    ps.setInt(1, idMatricula);
	    try (ResultSet rs = ps.executeQuery()) {
		if (!rs.next()) {
		    return null;
		}
		return BigDecimal.valueOf(rs.getDouble("precio"));
	    }
	} catch (Exception e) {
	    throw new RuntimeException(
		"Leyendo precio de matrícula " + idMatricula, e);
	}
    }

    public List<ActividadDto> listarActividadesDeSolicitanteEnTrimestre_actividades(
	String dniSolicitante, int idTrimestre) {

	final String sql = "SELECT a.* " + "FROM Matriculas m "
	    + "JOIN Actividades a ON a.idActividad = m.idActividad "
	    + "WHERE m.dniSolicitante = ? AND a.idTrimestre = ? "
	    + "ORDER BY a.fechaIni, a.idActividad";

	List<ActividadDto> out = new ArrayList<>();
	try (Connection c = db.getConnection();
	    PreparedStatement ps = c.prepareStatement(sql)) {

	    ps.setString(1, dniSolicitante);
	    ps.setInt(2, idTrimestre);

	    try (ResultSet rs = ps.executeQuery()) {
		while (rs.next()) {
		    out.add(ActividadDao.mapActividad(rs));
		}
	    }
	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error listando actividades (solo actividades) del solicitante",
		e);
	}
	return out;
    }

    public int crearMatriculaConPeriodo(String dni, int idActividad,
	BigDecimal precio, LocalDate fechaIni, LocalDate fechaFin) {
	final String sql = "INSERT INTO Matriculas (dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado) "
	    + "VALUES (?, ?, ?, ?, ?, 'activo')";
	try (Connection c = db.getConnection();
	    PreparedStatement ps = c.prepareStatement(sql,
		Statement.RETURN_GENERATED_KEYS)) {
	    ps.setString(1, dni);
	    ps.setInt(2, idActividad);
	    ps.setBigDecimal(3, precio);
	    ps.setString(4, fechaIni.toString());
	    ps.setString(5, fechaFin.toString());
	    ps.executeUpdate();

	    try (ResultSet rs = ps.getGeneratedKeys()) {
		if (rs.next()) {
		    return rs.getInt(1);
		}
	    }
	    return -1;
	} catch (SQLException e) {
	    throw new RuntimeException("Error creando matrícula con periodo",
		e);
	}
    }

    public List<Object[]> getActividadesMatriculadas(String dniSolicitante) {
	List<Object[]> lista = new ArrayList<>();

	String sql = "SELECT a.idActividad, \r\n"
	    + "	               a.nombre AS nombreActividad,\r\n"
	    + "	               m.fechaIni, \r\n"
	    + "	               m.fechaFin,\r\n"
	    + "	               m.precio\r\n"
	    + "	        FROM Matriculas m\r\n"
	    + "	        JOIN Actividades a ON m.idActividad = a.idActividad\r\n"
	    + "	        WHERE m.dniSolicitante = ?\r\n"
	    + "	          AND m.estado = 'activo'\r\n"
	    + "	          AND m.estadoActSolicitante = 'matriculada'\r\n"
	    + "	        ORDER BY m.fechaIni"

	;

	try (Connection c = db.getConnection();
	    PreparedStatement ps = c.prepareStatement(sql)) {
	    ps.setString(1, dniSolicitante);

	    try (ResultSet rs = ps.executeQuery()) {
		while (rs.next()) {
		    String nombre = rs.getString("nombreActividad");
		    int id = rs.getInt("idActividad");

		    LocalDate fechaIni = LocalDate.parse(
			rs.getString("fechaIni"));
		    LocalDate fechaFin = LocalDate.parse(
			rs.getString("fechaFin"));

		    long diasRestantes = ChronoUnit.DAYS.between(
			LocalDate.now(), fechaFin);
		    if (diasRestantes < 0) {
			diasRestantes = 0;
		    }

		    lista.add(new Object[] { nombre, id, diasRestantes });
		}
	    }

	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error al obtener actividades pendientes de " + dniSolicitante,
		e);
	}

	return lista;
    }

    private MatriculaDto map(ResultSet rs) throws SQLException {
	int idMatricula = rs.getInt("idMatricula");
	String dniSolicitante = rs.getString("dniSolicitante");
	int idActividad = rs.getInt("idActividad");
	BigDecimal precio = rs.getBigDecimal("precio");

	LocalDate fechaIni = parseLocalDate(rs, "fechaIni");
	LocalDate fechaFin = parseLocalDate(rs, "fechaFin");

	String estado = rs.getString("estado");
	String estadoActSolicitante = rs.getString("estadoActSolicitante");

	return new MatriculaDto(idMatricula, dniSolicitante, idActividad,
	    precio, fechaIni, fechaFin, estado, estadoActSolicitante);
    }

    private LocalDate parseLocalDate(ResultSet rs, String col)
	throws SQLException {
	String s = rs.getString(col);
	if (s == null || s.isBlank()) {
	    return null;
	}
	if (s.length() >= 10) {
	    s = s.substring(0, 10);
	}
	try {
	    return LocalDate.parse(s);
	} catch (DateTimeParseException e) {
	    return null;
	}
    }

    public MatriculaDto getMatricula(int idActividad, String dniSolicitante) {
	String sql = "SELECT idMatricula, dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado, estadoActSolicitante\r\n"
	    + "        FROM Matriculas\r\n"
	    + "        WHERE dniSolicitante = ? AND idActividad = ?";

	try (Connection c = db.getConnection();
	    PreparedStatement ps = c.prepareStatement(sql)) {
	    ps.setString(1, dniSolicitante);
	    ps.setInt(2, idActividad);

	    try (ResultSet rs = ps.executeQuery()) {
		if (rs.next()) {
		    return map(rs);
		}
	    }
	} catch (SQLException e) {
	    throw new RuntimeException("Error al obtener matrícula de "
		+ dniSolicitante + " para actividad " + idActividad, e);
	}
	return null;
    }

    public void updateMatricula(String dniSolicitante, int idActividad,
	MatriculaDto dto) {
	String sql = "UPDATE Matriculas\r\n" + "        SET precio = ?,\r\n"
	    + "            fechaIni = ?,\r\n" + "            fechaFin = ?,\r\n"
	    + "            estado = ?,\r\n"
	    + "            estadoActSolicitante = ?\r\n"
	    + "        WHERE dniSolicitante = ? AND idActividad = ?";

	try (Connection c = db.getConnection();
	    PreparedStatement ps = c.prepareStatement(sql)) {
	    ps.setBigDecimal(1, dto.getPrecio());
	    ps.setString(2, dto.getFechaIni() != null ? dto.getFechaIni()
							   .toString()
		: null);
	    ps.setString(3, dto.getFechaFin() != null ? dto.getFechaFin()
							   .toString()
		: null);
	    ps.setString(4, dto.getEstado());
	    ps.setString(5, dto.getEstadoActSolicitante());
	    ps.setString(6, dniSolicitante);
	    ps.setInt(7, idActividad);

	    int filas = ps.executeUpdate();
	    if (filas == 0) {
		throw new RuntimeException(
		    "No se encontró matrícula para actualizar ("
			+ dniSolicitante + ", actividad " + idActividad + ")");
	    }

	} catch (SQLException e) {
	    throw new RuntimeException("Error al actualizar matrícula de "
		+ dniSolicitante + " en actividad " + idActividad, e);
	}
    }

    public void actualizarEstadoMatricula(String dniSolicitante,
	int idActividad, String nuevoEstado) {
	String sql = "UPDATE Matriculas SET estadoActSolicitante = ? WHERE dniSolicitante = ? AND idActividad = ?";

	try (Connection c = db.getConnection();
	    PreparedStatement ps = c.prepareStatement(sql)) {
	    ps.setString(1, nuevoEstado);
	    ps.setString(2, dniSolicitante);
	    ps.setInt(3, idActividad);
	    ps.executeUpdate();
	} catch (SQLException e) {
	    e.printStackTrace();
	}
    }

    public void registrarMotivoAnulacion(int idMatricula, String motivo) {
	String sql = "UPDATE Matriculas SET estadoActSolicitante='anulada', estado='borrado' WHERE idMatricula=?";
	try (Connection con = db.getConnection();
	    PreparedStatement ps = con.prepareStatement(sql)) {
	    ps.setInt(1, idMatricula);
	    ps.executeUpdate();
	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error al registrar motivo de anulación: " + e.getMessage(), e);
	}
    }

}
