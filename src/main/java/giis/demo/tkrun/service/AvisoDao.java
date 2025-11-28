package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.AvisoDto;
import giis.demo.tkrun.model.MatriculaDto;
import giis.demo.util.Database;

public class AvisoDao {

    private Database db = new Database();

    // ============================================================
    // 1. INSERTAR AVISO PENDIENTE
    // ============================================================
    public void add(AvisoDto a) {

	String sql = "INSERT INTO Avisos "
	    + "(dniSolicitante, telefono, idActividad, tipoAviso, fechaAfectada, mensaje, notificado) "
	    + "VALUES (?,?,?,?,?,?,?)";

	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sql)) {

	    ps.setString(1, a.dniSolicitante);
	    ps.setString(2, a.telefono);
	    ps.setInt(3, a.idActividad);
	    ps.setString(4, a.tipoAviso);

	    if (a.fechaAfectada != null) {
		ps.setString(5, a.fechaAfectada.toString());
	    } else {
		ps.setNull(5, Types.VARCHAR);
	    }

	    ps.setString(6, a.mensaje);
	    ps.setBoolean(7, a.notificado);

	    ps.executeUpdate();

	} catch (SQLException e) {
	    throw new RuntimeException("Error insertando aviso", e);
	}
    }

    // ============================================================
    // 2. OBTENER AVISOS PENDIENTES POR ACTIVIDAD
    // ============================================================
    public List<AvisoDto> getPendientesByActividad(int idActividad) {

	List<AvisoDto> lista = new ArrayList<>();

	String sql = "SELECT * FROM Avisos WHERE idActividad=?";

	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sql)) {

	    ps.setInt(1, idActividad);

	    try (ResultSet rs = ps.executeQuery()) {
		while (rs.next()) {
		    lista.add(toDto(rs));
		}
	    }

	} catch (SQLException e) {
	    throw new RuntimeException("Error obteniendo avisos pendientes", e);
	}

	return lista;
    }

    public List<AvisoDto> getPendientesCancelacionActividad() {
	List<AvisoDto> lista = new ArrayList<>();

	// Modificamos la consulta para obtener solo los avisos de tipo
	// CANCELACION_ACTIVIDAD
	String sql = "SELECT * FROM Avisos WHERE tipoAviso = 'CANCELACION_ACTIVIDAD' AND notificado = 0"; // Filtro
	// por
	// tipoAviso

	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sql)) {

	    try (ResultSet rs = ps.executeQuery()) {
		while (rs.next()) {
		    lista.add(toDto(rs)); // Convierte el ResultSet a objetos
					  // AvisoDto
		}
	    }

	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error obteniendo avisos pendientes de cancelación de actividad",
		e);
	}

	return lista;
    }

    // ============================================================
    // 3. MARCAR AVISO COMO NOTIFICADO
    // ============================================================
    public void marcarNotificado(int idAviso) {

	String sql = "UPDATE Avisos SET notificado=1 WHERE idAviso=?";

	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sql)) {

	    ps.setInt(1, idAviso);
	    ps.executeUpdate();

	} catch (SQLException e) {
	    throw new RuntimeException("Error marcando aviso como notificado",
		e);
	}
    }

    public List<ActividadDto> getActividadesConAvisoPendiente() {

	List<ActividadDto> lista = new ArrayList<>();
	ActividadDao actividadDao = new ActividadDao(); // necesario para
							// mapActividad

	String sql = "SELECT DISTINCT a.* " + "FROM Actividades a "
	    + "JOIN Avisos v ON a.idActividad = v.idActividad "
	    + "WHERE v.notificado = 0";

	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sql);
	    ResultSet rs = ps.executeQuery()) {

	    while (rs.next()) {
		lista.add(ActividadDao.mapActividad(rs));
	    }

	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error obteniendo actividades con avisos pendientes", e);
	}

	return lista;
    }

    public void crearAvisoDesmatriculado(MatriculaDto m, String motivo) {

	// 1. Obtener teléfono del solicitante
	String telefono = null;

	String sqlTelefono = "SELECT telefono FROM Solicitantes WHERE dniSolicitantes=?";
	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sqlTelefono)) {

	    ps.setString(1, m.getDniSolicitante());
	    try (ResultSet rs = ps.executeQuery()) {
		if (rs.next()) {
		    telefono = rs.getString("telefono");
		}
	    }
	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error obteniendo teléfono del solicitante", e);
	}

	if (telefono == null || telefono.isBlank()) {
	    telefono = "(sin teléfono)";
	}

	// 2. Texto del aviso
	String mensaje = "Anulación de matrícula. Motivo: " + motivo
	    + ". Actividad ID: " + m.getIdActividad() + ". Solicitante: "
	    + m.getDniSolicitante();

	// 3. Insertar el aviso
	String sqlInsert = "INSERT INTO Avisos "
	    + "(dniSolicitante, telefono, idActividad, tipoAviso, fechaAfectada, mensaje, notificado) "
	    + "VALUES (?, ?, ?, 'DESMATRICULADO', DATE('now'), ?, 0)";

	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sqlInsert)) {

	    ps.setString(1, m.getDniSolicitante());
	    ps.setString(2, telefono);
	    ps.setInt(3, m.getIdActividad());
	    ps.setString(4, mensaje);

	    ps.executeUpdate();

	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error creando aviso de desmatriculación", e);
	}
    }

    // ============================================================
    // CONVERSOR ResultSet → AvisoDto
    // ============================================================
    private AvisoDto toDto(ResultSet rs) throws SQLException {

	AvisoDto a = new AvisoDto();

	a.idAviso = rs.getInt("idAviso");
	a.dniSolicitante = rs.getString("dniSolicitante");
	a.telefono = rs.getString("telefono");
	a.idActividad = rs.getInt("idActividad");
	a.tipoAviso = rs.getString("tipoAviso");

	String fechaAfectadaTxt = rs.getString("fechaAfectada");
	if (fechaAfectadaTxt != null) {
	    a.fechaAfectada = LocalDate.parse(fechaAfectadaTxt);
	}

	a.mensaje = rs.getString("mensaje");

	a.notificado = rs.getBoolean("notificado");

	return a;
    }

    public void crearAvisoCancelacionActividad(int idMatricula, String motivo) {
	// 1. Obtener la actividad y el teléfono del solicitante
	String telefono = null;
	int idActividad = 0;
	String mensaje = "Cancelación de actividad. Motivo: " + motivo
	    + ". Matrícula ID: " + idMatricula;

	String sqlActividad = "SELECT a.idActividad, s.telefono FROM Actividades a "
	    + "JOIN Matriculas m ON a.idActividad = m.idActividad "
	    + "JOIN Solicitantes s ON m.dniSolicitante = s.dniSolicitantes "
	    + "WHERE m.idMatricula = ?";

	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sqlActividad)) {

	    // Establecemos el parámetro idMatricula en la consulta
	    ps.setInt(1, idMatricula);

	    // Ejecutamos la consulta y obtenemos el resultado
	    try (ResultSet rs = ps.executeQuery()) {
		if (rs.next()) {
		    idActividad = rs.getInt("idActividad"); // Obtener
							    // idActividad
		    telefono = rs.getString("telefono"); // Obtener teléfono
		} else {
		    throw new RuntimeException(
			"No se encontraron datos para la matrícula con id "
			    + idMatricula);
		}
	    }

	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error obteniendo información de la actividad y solicitante",
		e);
	}

	// Si no se encuentra teléfono, lo asignamos como "(sin teléfono)"
	if (telefono == null) {
	    telefono = "(sin teléfono)";
	}

	// 2. Insertar el nuevo aviso con tipo 'CANCELACION_ACTIVIDAD'
	String sqlInsert = "INSERT INTO Avisos (dniSolicitante, telefono, idActividad, tipoAviso, fechaAfectada, mensaje, notificado) "
	    + "VALUES ((SELECT dniSolicitante FROM Matriculas WHERE idMatricula = ?), ?, ?, 'CANCELACION_ACTIVIDAD', DATE('now'), ?, 0)";

	try (Connection cn = db.getConnection();
	    PreparedStatement ps = cn.prepareStatement(sqlInsert)) {

	    // Establecemos los parámetros para la inserción
	    ps.setInt(1, idMatricula); // ID de la matrícula
	    ps.setString(2, telefono); // Teléfono
	    ps.setInt(3, idActividad); // ID de la actividad
	    ps.setString(4, mensaje); // Mensaje

	    // Ejecutamos la inserción en la base de datos
	    ps.executeUpdate();

	} catch (SQLException e) {
	    throw new RuntimeException(
		"Error creando aviso de cancelación de actividad", e);
	}
    }

}
