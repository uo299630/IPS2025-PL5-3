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
}
