package giis.demo.tkrun.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.ActividadDisplayDto;
import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MatriculaDisplayDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.util.Database;

public class ActividadDao {

	private Database db = new Database();

	private static final java.time.format.DateTimeFormatter FMT = java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;

	public List<ActividadDto> listarOfertaTrimestre(int idTrimestre) {
		String sql = "SELECT * FROM Actividades " + "WHERE idTrimestre = ? " + "  AND anulada = 0 "
				+ "  AND estado = 'inactivo' " + "ORDER BY fechaIni, nombre";

		List<ActividadDto> out = new ArrayList<ActividadDto>();
		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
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

	public List<ActividadDto> listarActividadesTrimestre(int idTrimestre) {
		String sql = "SELECT a.idActividad, a.nombre, a.plazasMin, a.plazasMax, "
				+ "       a.fechaIni, a.fechaFin, a.tipo, a.dniMonitores, "
				+ "       a.duracion, a.dias, a.responsable, a.anulada, a.estado, a.idTrimestre, a.precio,"
				+ "		a.horaIni, a.horaFin " + "FROM Actividades a " + "WHERE a.idTrimestre = ? "
				+ "  AND a.anulada = 0 " + "  AND a.estado = 'activo' " + "ORDER BY a.fechaIni, a.nombre";

		List<ActividadDto> out = new ArrayList<ActividadDto>();
		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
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
		String sql = "SELECT a.idActividad, a.nombre, a.plazasMin, a.plazasMax, "
				+ "       a.fechaIni, a.fechaFin, a.tipo, a.dniMonitores, a.duracion, a.dias, "
				+ "       a.responsable, a.anulada, a.estado, a.idTrimestre, a.precio, a.horaIni,a.horaFin "
				+ "FROM Actividades a " + "WHERE a.idActividad = ? " + "  AND a.anulada = 0 "
				+ "  AND a.estado = 'activo' " + "LIMIT 1";
		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idActividad);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next())
					return mapActividad(rs);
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

	public List<ActividadDisplayDto> getActividades(String dni) {
		List<ActividadDisplayDto> lista = new ArrayList<>();

		String sql = "SELECT a.nombre AS nombreActividad, " + "		                   a.dias, "
				+ "		                   a.duracion, " + "		                   a.fechaIni, "
				+ "		                   a.fechaFin, "
				+ "		                   t.fechaIni AS fechaIniTrimestre, "
				+ "		                   t.fechaFin AS fechaFinTrimestre, "
				+ "		                   m.estadoActSolicitante AS estadoMatricula, "
				+ "		                   l.estado AS estadoLista, " + "		                   l.puesto "
				+ "		            FROM Actividades a "
				+ "		            LEFT JOIN Matriculas m ON m.idActividad = a.idActividad AND m.dniSolicitante = ? "
				+ "		            LEFT JOIN ListaEspera l ON l.idActividad = a.idActividad AND l.dniSolicitante = ? "
				+ "		            JOIN Trimestre t ON a.idTrimestre = t.idTrimestre "
				+ "		            WHERE m.dniSolicitante IS NOT NULL OR l.dniSolicitante IS NOT NULL "
				+ "		            ORDER BY t.fechaIni;";

		try (Connection cn = db.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setString(1, dni);
			ps.setString(2, dni);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(mapActividadSolicitante(rs));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return lista;
	}

	private ActividadDisplayDto mapActividadSolicitante(ResultSet rs) throws SQLException {
		String estadoMatricula = rs.getString("estadoMatricula");
		String estadoLista = rs.getString("estadoLista");
		int puestoLista = rs.getInt("puesto");
		String estado;

		if (estadoMatricula != null && !estadoMatricula.equals("borrado")) {
			estado = rs.getString("estadoMatricula");
		} else if (estadoLista != null && !estadoLista.equals("borrado")) {
			estado = "Lista de espera (puesto " + puestoLista + ")";
		} else {
			estado = "Desconocido";
		}

		return new ActividadDisplayDto(rs.getString("nombreActividad"), rs.getString("dias"), rs.getInt("duracion"),
				rs.getString("FechaIni"), rs.getString("FechaFin"), rs.getString("fechaIniTrimestre"),
				rs.getString("fechaFinTrimestre"), estado);
	}

	// Añada esto dentro de ActividadDao

	static ActividadDto mapActividad(ResultSet rs) {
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
			
			String horaIniStr = rs.getString("horaIni");
	        String horaFinStr = rs.getString("horaFin");
	        
	        Time horaIni = null;
	        Time horaFin = null;
			
	        if (horaIniStr != null && !horaIniStr.isBlank()) {
	            if (horaIniStr.length() == 5) { // formato HH:mm
	            	horaIniStr += ":00";
	            	horaIni = Time.valueOf(horaIniStr);
	            }
	            else {
	            	horaIni = new Time(Long.parseLong(horaIniStr));
	            }
	        }

	        if (horaFinStr != null && !horaFinStr.isBlank()) {
	            if (horaFinStr.length() == 5) { // formato HH:mm
	            	horaFinStr += ":00";
	            	horaFin = Time.valueOf(horaFinStr);
	            }
	            else {
	            	horaFin = new Time(Long.parseLong(horaFinStr));
	            }
	        }

			boolean anulada = rs.getInt("anulada") == 1;
			String estado = rs.getString("estado");
			int idTrimestre = rs.getInt("idTrimestre");
			BigDecimal precio = rs.getBigDecimal("precio");

			return new ActividadDto(idActividad, nombre, plazasMin, plazasMax, fechaIni, fechaFin, tipo, dniMonitores,
					duracion, dias, responsable, anulada, estado, idTrimestre, precio, horaIni, horaFin);
		} catch (SQLException e) {
			throw new RuntimeException("mapActividad(): " + e.getMessage(), e);
		} catch (java.time.format.DateTimeParseException e) {
			throw new RuntimeException(
					"mapActividad(): fecha inválida (usar 'yyyy-MM-dd'). Detalle: " + e.getParsedString(), e);
		}
	}

	private static LocalDate parseFecha(String s) {
		if (s == null)
			return null;
		String t = s.trim();
		if (t.isEmpty())
			return null;
		return LocalDate.parse(t, FMT); // espera 'yyyy-MM-dd'
	}

	public boolean hayPlazas(int idActividad) {
		String sql = " SELECT A.plazasMax, \r\n" + " (SELECT COUNT(*) \r\n" + " FROM Matriculas M \r\n"
				+ " WHERE M.idActividad = A.idActividad AND M.estado = 'activo') AS matriculados\r\n"
				+ " FROM Actividades A\r\n" + " WHERE A.idActividad = ?";

		try (Connection con = db.getConnection(); PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, idActividad);
			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					int plazasMax = rs.getInt("plazasMax");
					int matriculados = rs.getInt("matriculados");
					return (plazasMax - matriculados) > 0;
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	public ArrayList<Integer> getActividadesPorTrimestre(int idTrimestre) {
		ArrayList<Integer> actividades = new ArrayList<>();
		String query = "SELECT idActividad FROM Actividades WHERE idTrimestre = ? and estado != 'inactivo'";

		try (Connection con = db.getConnection(); PreparedStatement pst = con.prepareStatement(query)) {
			pst.setInt(1, idTrimestre);
			try (ResultSet rs = pst.executeQuery()) {
				while (rs.next()) {
					actividades.add(rs.getInt("idActividad"));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return actividades;
	}

	public void abrirPlazoLibreActividad(int idActividad) {
		String sql = "UPDATE Actividades SET estado='plazo_libre' WHERE idActividad=?";
		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, idActividad);
			pst.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public String getEstadoActividad(int idActividad) {
		String estado = null;
		String sql = "SELECT estado FROM Actividades WHERE idActividad = ?";
		try (Connection con = db.getConnection(); PreparedStatement pst = con.prepareStatement(sql)) {
			pst.setInt(1, idActividad);
			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					estado = rs.getString("estado");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return estado;
	}

	public void guardarEnBaseDeDatos(List<ActividadDto> aPublicar) {
		String sql = "update actividades set idTrimestre = ?, estado = 'activo' where idActividad = ?";

		for (ActividadDto dto : aPublicar) {
			int idTrimestre = dto.getIdTrimestre();
			int idActividad = dto.getIdActividad();
			try (Connection con = db.getConnection(); PreparedStatement pst = con.prepareStatement(sql)) {
				pst.setInt(1, idTrimestre);
				pst.setInt(2, idActividad);
				pst.executeUpdate();
			} catch (SQLException e) {
				e.printStackTrace();
			}

		}
	}

	public String[] getActividadesId() {
		ArrayList<String> lista = new ArrayList<>();
		String sql = "SELECT idActividad FROM Actividades WHERE anulada=0 AND estado='activo'";

		try (Connection conn = db.getConnection();
				PreparedStatement pst = conn.prepareStatement(sql);
				ResultSet rs = pst.executeQuery()) {

			while (rs.next()) {
				lista.add(String.valueOf(rs.getInt("idActividad")));
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener IDs de actividades: " + e.getMessage(), e);
		}

		return lista.toArray(new String[0]);
	}

	public List<ActividadDto> getActividadesMonitor(String dniMonitor) {
		List<ActividadDto> lista = new ArrayList<>();

		String sql = "SELECT * FROM Actividades WHERE dniMonitores = ? AND anulada = 0 AND estado = 'activo'";
		try (Connection cn = db.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setString(1, dniMonitor);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(mapActividad(rs));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return lista;
	}

	public List<MatriculaDisplayDto> getMatriculadosPorActividad(int idActividad) {
		List<MatriculaDisplayDto> lista = new ArrayList<>();
		SolicitanteDao sD = new SolicitanteDao();

		String sql = "SELECT s.*, m.estadoActSolicitante " + "FROM Matriculas m "
				+ "JOIN Solicitantes s ON s.dniSolicitantes = m.dniSolicitante "
				+ "WHERE m.idActividad = ? AND m.estado = 'activo'";

		try (Connection cn = db.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setInt(1, idActividad);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					SolicitanteDto solicitante = sD.mapSolicitante(rs);
					String estadoActSolicitante = rs.getString("estadoActSolicitante");

					lista.add(new MatriculaDisplayDto(solicitante, estadoActSolicitante));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return lista;
	}

	public List<ActividadDto> getActividadesPorMonitorYTrimestre(String dniMonitor, int idTrimestre) {
		return getActividadesMonitor(dniMonitor).stream().filter(a -> a.getIdTrimestre() == idTrimestre).toList();
	}

	public ActividadDto getActividadPorId(int idActividad) {
		String sql = "SELECT * FROM Actividades WHERE idActividad=?";
		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
			pst.setInt(1, idActividad);
			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					return mapActividad(rs);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener actividad: " + e.getMessage(), e);
		}
		return null;
	}

	public List<ActividadDto> getAllActividades() {
		List<ActividadDto> actividades = new ArrayList<>();
		String sql = "SELECT idActividad, nombre, dias, horaIni, horaFin "
				+ "FROM Actividades WHERE anulada = 0 AND estado = 'activo'";

		try (Connection conn = db.getConnection();
				PreparedStatement pst = conn.prepareStatement(sql);
				ResultSet rs = pst.executeQuery()) {

			while (rs.next()) {
				ActividadDto a = new ActividadDto();
				a.setIdActividad(rs.getInt("idActividad"));
				a.setNombre(rs.getString("nombre"));
				a.setDias(rs.getString("dias"));
				String horaIniStr = rs.getString("horaIni");
				String horaFinStr = rs.getString("horaFin");
		        
		        Time horaIni = null;
		        Time horaFin = null;
				
		        if (horaIniStr != null && !horaIniStr.isBlank()) {
		            if (horaIniStr.length() == 5) { // formato HH:mm
		            	horaIniStr += ":00";
		            	horaIni = Time.valueOf(horaIniStr);
		            }
		            else {
		            	horaIni = new Time(Long.parseLong(horaIniStr));
		            }
		            a.setHoraIni(horaIni);
		        }

		        if (horaFinStr != null && !horaFinStr.isBlank()) {
		            if (horaFinStr.length() == 5) { // formato HH:mm
		            	horaFinStr += ":00";
		            	horaFin = Time.valueOf(horaFinStr);
		            }
		            else {
		            	horaFin = new Time(Long.parseLong(horaFinStr));
		            }
		            a.setHoraFin(horaFin);
		        }  
		        
				actividades.add(a);
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener todas las actividades: " + e.getMessage(), e);
		}

		return actividades;
	}

	public ActividadDto findByNombre(String nombre) {
		String sql = "SELECT idActividad, nombre, dias, horaIni, horaFin "
				+ "FROM Actividades WHERE nombre = ? AND anulada = 0 AND estado = 'activo' LIMIT 1";

		try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

			pst.setString(1, nombre);
			try (ResultSet rs = pst.executeQuery()) {
				if (rs.next()) {
					ActividadDto a = new ActividadDto();
					a.setIdActividad(rs.getInt("idActividad"));
					a.setNombre(rs.getString("nombre"));
					a.setDias(rs.getString("dias"));
					String horaIniStr = rs.getString("horaIni");
					String horaFinStr = rs.getString("horaFin");

					Time horaIni = null;
			        Time horaFin = null;
					
			        if (horaIniStr != null && !horaIniStr.isBlank()) {
			            if (horaIniStr.length() == 5) { // formato HH:mm
			            	horaIniStr += ":00";
			            	horaIni = Time.valueOf(horaIniStr);
			            }
			            else {
			            	horaIni = new Time(Long.parseLong(horaIniStr));
			            }
			            a.setHoraIni(horaIni);
			        }

			        if (horaFinStr != null && !horaFinStr.isBlank()) {
			            if (horaFinStr.length() == 5) { // formato HH:mm
			            	horaFinStr += ":00";
			            	horaFin = Time.valueOf(horaFinStr);
			            }
			            else {
			            	horaFin = new Time(Long.parseLong(horaFinStr));
			            }
			            a.setHoraFin(horaFin);
			        }  
					return a;
				}
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error al buscar actividad por nombre: " + e.getMessage(), e);
		}

		return null;
	}

	public int contarPlazasDisponibles(int idActividad) {
		final String sql = "SELECT (a.plazasMax - COUNT(m.idMatricula)) AS disponibles " + "FROM Actividades a "
				+ "LEFT JOIN Matriculas m ON a.idActividad = m.idActividad AND m.estado='activo' "
				+ "WHERE a.idActividad=? " + "GROUP BY a.plazasMax";

		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idActividad);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("disponibles");
				}
				return 0;
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error calculando plazas disponibles para actividad " + idActividad, e);
		}
	}

	public BigDecimal obtenerPrecioPorActividad(int idActividad) {
		final String sql = "SELECT precio FROM Actividades WHERE idActividad=?";
		try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idActividad);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getBigDecimal("precio");
				}
				return BigDecimal.ZERO;
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error obteniendo precio de la actividad " + idActividad, e);
		}
	}

	public List<ActividadDto> listarTodas() {
		final String sql = "SELECT idActividad, nombre FROM Actividades " + "WHERE anulada=0 AND estado='activo' "
				+ "ORDER BY idActividad";
		List<ActividadDto> out = new ArrayList<>();
		try (Connection c = db.getConnection();
				PreparedStatement ps = c.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				ActividadDto dto = new ActividadDto();
				dto.setIdActividad(rs.getInt("idActividad"));
				dto.setNombre(rs.getString("nombre"));
				out.add(dto);
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error listando todas las actividades", e);
		}
		return out;
	}
	
	public int getIdPorNombre(String nombreActividad) {
		String sql = "SELECT idActividad FROM Actividades WHERE nombre = ?";
		
		try (Connection c = db.getConnection(); 
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, nombreActividad);
			try(ResultSet rs = ps.executeQuery()){
				if(rs.next()) {
					return rs.getInt("idActividad");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return -1;
	}
	
	public void crearActividad(ActividadDto aD) {
		String sql ="INSERT INTO Actividades (nombre, plazasMin, plazasMax, fechaIni, fechaFin, tipo, dniMonitores, " 
				+ "duracion, dias, responsable, estado, idTrimestre, precio, horaIni, horaFin) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		
		try (Connection c = db.getConnection();
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, aD.getNombre());
			ps.setInt(2, aD.getPlazasMin());
			ps.setInt(3, aD.getPlazasMax());
			ps.setString(4, aD.getFechaIni().toString());
			ps.setString(5, aD.getFechaFin().toString());
			ps.setString(6, aD.getTipo());
			ps.setString(7, aD.getDniMonitores());
			ps.setInt(8, Integer.parseInt(aD.getDuracion()));
			ps.setString(9, aD.getDias());
			ps.setString(10, aD.getResponsable());
			ps.setString(11, aD.getEstado());
			ps.setInt(12, aD.getIdTrimestre());
			ps.setBigDecimal(13, aD.getPrecio());
			ps.setTime(14, aD.getHoraIni());
			ps.setTime(15, aD.getHoraFin());
			
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
	            if (rs.next()) {
	                int idActividad = rs.getInt(1);
	                aD.setIdActividad(idActividad);
	            }
	        }
		} catch (SQLException e) {
			e.printStackTrace();
			throw new RuntimeException("Error al insertar actividad " + e.getMessage());
		}
	}
	
	public List<ActividadDto> getActividadesCancelables() {
		String sql = "SELECT * FROM Actividades WHERE estado='activo' AND anulada=0";
        List<ActividadDto> actividades = new ArrayList<>();

        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ActividadDto a = new ActividadDto();
                a.setIdActividad(rs.getInt("idActividad"));
                a.setNombre(rs.getString("nombre"));
                a.setPlazasMin(rs.getInt("plazasMin"));
                a.setPlazasMax(rs.getInt("plazasMax"));
                a.setFechaIni(parseFecha(rs.getString("fechaIni")));
                a.setFechaFin(parseFecha(rs.getString("fechaFin")));
                a.setPrecio(rs.getBigDecimal("precio"));
                a.setEstado(rs.getString("estado"));
                a.setAnulada(false);
                actividades.add(a);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return actividades;
	}
	
	public void cancelarActividad(int idActividad) {
		try (Connection c = db.getConnection()) {
			c.setAutoCommit(false);
			
			// Anula la actividad
			try(PreparedStatement ps = c.prepareStatement(
					"UPDATE Actividades SET anulada=1, estado='borrado' WHERE idActividad=?")){
				ps.setInt(1, idActividad);
				ps.executeUpdate();
			}
			
			// Anula las matriculas
			try(PreparedStatement ps = c.prepareStatement(
					"UPDATE Matriculas SET estado='borrado', estadoActSolicitante='anulada' WHERE idActividad=?")){
				ps.setInt(1, idActividad);
				ps.executeUpdate();
			}
			
			// Libera la Instalacion
			try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE Instalaciones SET estado='sin reservar' WHERE idActividad=?")) {
                ps.setInt(1, idActividad);
                ps.executeUpdate();
            }
			
			// Libera la sala
			try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE Salas SET estado='sin reservar' WHERE idActividad=?")) {
                ps.setInt(1, idActividad);
                ps.executeUpdate();
            }
			
			// Anula la reserva de la sala
			try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE ReservasSalas SET estado='cancelado' WHERE idActividad=?")) {
                ps.setInt(1, idActividad);
                ps.executeUpdate();
            }
			
			c.commit();
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public List<ActividadDto> getAllActividadesSinMonitor() {
		List<ActividadDto> actividades = new ArrayList<>();
		String sql = "SELECT idActividad, nombre, dias, horaIni, horaFin "
	               + "FROM Actividades "
	               + "WHERE (dniMonitores = '' OR dniMonitores IS NULL) "
	               + "AND anulada = 0 AND estado = 'activo'";

		try (Connection conn = db.getConnection();
				PreparedStatement pst = conn.prepareStatement(sql);
				ResultSet rs = pst.executeQuery()) {

			while (rs.next()) {
				ActividadDto a = new ActividadDto();
				a.setIdActividad(rs.getInt("idActividad"));
				a.setNombre(rs.getString("nombre"));
				a.setDias(rs.getString("dias"));
				String horaIniStr = rs.getString("horaIni");
				String horaFinStr = rs.getString("horaFin");
		        
		        Time horaIni = null;
		        Time horaFin = null;
				
		        if (horaIniStr != null && !horaIniStr.isBlank()) {
		            if (horaIniStr.length() == 5) { // formato HH:mm
		            	horaIniStr += ":00";
		            	horaIni = Time.valueOf(horaIniStr);
		            }
		            else {
		            	horaIni = new Time(Long.parseLong(horaIniStr));
		            }
		            a.setHoraIni(horaIni);
		        }

		        if (horaFinStr != null && !horaFinStr.isBlank()) {
		            if (horaFinStr.length() == 5) { // formato HH:mm
		            	horaFinStr += ":00";
		            	horaFin = Time.valueOf(horaFinStr);
		            }
		            else {
		            	horaFin = new Time(Long.parseLong(horaFinStr));
		            }
		            a.setHoraFin(horaFin);
		        }  
		        
				actividades.add(a);
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error al obtener todas las actividades: " + e.getMessage(), e);
		}

		return actividades;
	}

}
