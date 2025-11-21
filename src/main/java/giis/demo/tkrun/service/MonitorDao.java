package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MonitorDto;
import giis.demo.util.Database;

public class MonitorDao {

	Database db = new Database();

	public MonitorDto findByDni(String dni) {
		MonitorDto monitor = null;

		String sql = "SELECT * from Monitores WHERE dniMonitores = ? AND estado = 'activo'";
		try (Connection cn = db.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setString(1, dni);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					monitor = mapMonitor(rs);
				}
			}

			cargarActividadesMonitor(monitor);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return monitor;
	}

	private MonitorDto mapMonitor(ResultSet rs) throws SQLException {
		return new MonitorDto(rs.getString("dniMonitores"), rs.getString("nombre"), rs.getString("apellido"),
				rs.getString("estado"));
	}

	private void cargarActividadesMonitor(MonitorDto monitor) {
		if (monitor != null) {
			ActividadDao aDao = new ActividadDao();
			List<ActividadDto> actividades = aDao.getActividadesMonitor(monitor.getDniMonitores());
			monitor.setActividadesQueImparte(actividades);
		}
	}

	public void asignarActividad(String dni, int idActividad) {
		String sql = "update Actividades set dniMonitores = ? where idActividad = ?";
		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, dni);
			ps.setInt(2, idActividad);

			ps.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public List<String> getMonitoresActivos() {
		List<String> lista = new ArrayList<>();

		String sql = "SELECT * FROM Monitores WHERE estado='activo'";
		try (Connection cn = db.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(rs.getString("dniMonitores") + " - " + rs.getString("nombre"));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return lista;
	}

	public List<MonitorDto> findAll() {
		List<MonitorDto> lista = new ArrayList<>();

		String sql = "SELECT * FROM Monitores WHERE estado='activo'";
		try (Connection cn = db.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(mapMonitor(rs));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return lista;
	}
}
