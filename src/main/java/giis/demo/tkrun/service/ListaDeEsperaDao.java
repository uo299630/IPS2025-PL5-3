package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.ListaEsperaDto;
import giis.demo.util.Database;

public class ListaDeEsperaDao {

	private final Database db = new Database();

	/**
	 * Devuelve la lista de espera ACTIVA ordenada por actividad, puesto y fecha
	 */
	public List<ListaEsperaDto> getListaEspera() {
		String sql = "SELECT dniSolicitante, idActividad, fechaInicioEspera, puesto, estado " + "FROM ListaEspera "
				+ "WHERE estado='activo' " + "ORDER BY idActividad ASC, puesto ASC, fechaInicioEspera ASC";
		List<ListaEsperaDto> out = new ArrayList<>();
		try (Connection c = db.getConnection();
				PreparedStatement ps = c.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				String dni = rs.getString("dniSolicitante");
				Long idActividad = rs.getLong("idActividad");
				// fechaInicioEspera es NOT NULL en el schema
				LocalDate fecha = LocalDate.parse(rs.getString("fechaInicioEspera"));
				Integer puesto = rs.getInt("puesto");
				String estadoStr = rs.getString("estado");
				ListaEsperaDto.Estado estado = "borrado".equalsIgnoreCase(estadoStr) ? ListaEsperaDto.Estado.BORRADO
						: ListaEsperaDto.Estado.ACTIVO;

				out.add(new ListaEsperaDto(dni, idActividad, fecha, puesto, estado));
			}
			return out;
		} catch (Exception e) {
			throw new RuntimeException("Error leyendo lista de espera", e);
		}
	}

	// Baja precisa por DNI + Actividad
	public int darDeBajaEnListaEspera(String dni, int idActividad) {
		String sql = "UPDATE ListaEspera SET estado='borrado' "
				+ "WHERE dniSolicitante=? AND idActividad=? AND estado='activo'";
		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, dni);
			ps.setInt(2, idActividad);
			return ps.executeUpdate(); // filas afectadas
		} catch (Exception e) {
			throw new RuntimeException(
					"Error dando de baja en lista de espera para dni=" + dni + ", actividad=" + idActividad, e);
		}
	}

	/** Lista de espera ACTIVA de una actividad, ordenada por fecha y puesto */
	public List<ListaEsperaDto> listarPorActividad(int idActividad) {
		String sql = "SELECT dniSolicitante,idActividad,fechaInicioEspera,puesto,estado " + "FROM ListaEspera "
				+ "WHERE idActividad=? AND estado='activo' " + "ORDER BY fechaInicioEspera ASC, puesto ASC";
		List<ListaEsperaDto> out = new ArrayList<>();
		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idActividad);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					String dni = rs.getString("dniSolicitante");
					long idAct = rs.getLong("idActividad");
					LocalDate f = LocalDate.parse(rs.getString("fechaInicioEspera"));
					int puesto = rs.getInt("puesto");
					String est = rs.getString("estado");
					ListaEsperaDto.Estado estado = "borrado".equalsIgnoreCase(est) ? ListaEsperaDto.Estado.BORRADO
							: ListaEsperaDto.Estado.ACTIVO;

					out.add(new ListaEsperaDto(dni, idAct, f, puesto, estado));
				}
			}
		} catch (Exception e) {
			throw new RuntimeException("Error listando lista de espera por actividad " + idActividad, e);
		}
		return out;
	}

	public List<Integer> listarActividadesConListaEspera() {
		final String sql = "SELECT DISTINCT idActividad " + "FROM ListaEspera " + "WHERE estado='activo' "
				+ "ORDER BY idActividad";
		List<Integer> out = new ArrayList<>();
		try (Connection c = db.getConnection();
				PreparedStatement ps = c.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				out.add(rs.getInt("idActividad"));
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error listando actividades con lista de espera", e);
		}
		return out;
	}

	/**
	 * Metodo para apuntarse a la lista de espera
	 */

	public void addSolicitanteListaEspera(String idSolicitante, int idActividad) {
		String sql = "INSERT INTO ListaEspera(dniSolicitante, idActividad, fechaInicioEspera, puesto) "
				+ "VALUES (?, ?, CURRENT_DATE, " + "(SELECT COUNT(*) + 1 FROM ListaEspera WHERE idActividad = ?))";

		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

			ps.setString(1, idSolicitante);
			ps.setInt(2, idActividad);
			ps.setInt(3, idActividad);

			ps.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("Error añadiendo solicitante a lista de espera");
		}
	}

	public String getPuesto(String idSolicitante, int idActividad) {
		String sql = "SELECT puesto FROM ListaEspera "
				+ "WHERE dniSolicitante = ? AND idActividad = ? AND estado = 'activo'";

		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, idSolicitante);
			ps.setInt(2, idActividad);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					int puesto = rs.getInt("puesto");
					return String.valueOf(puesto);
				} else {
					return null;
				}
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error obteniendo puesto para solicitante ");
		}

	}

	public boolean tienePersonas(int idActividad) {
		String sql = "SELECT COUNT(*) FROM ListaEspera WHERE idActividad = ? AND estado = 'activo'";
		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idActividad);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

}