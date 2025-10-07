package giis.demo.tkrun;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import giis.demo.util.Database;

/**
 * DAO para la gestión de trimestres.
 */
public class TrimestreDao {
	private Database db = new Database();

    public void insertarTrimestre(LocalDate fechaIni, LocalDate fechaFin,
                                  LocalDate iniMatUni, LocalDate finMatUni,
                                  LocalDate iniMatFam, LocalDate finMatFam,
                                  LocalDate iniMatPub, LocalDate finMatPub,
                                  String estado) {

        String sql = "INSERT INTO Trimestre (" +
                "fechaIni, fechaFin, numeroActividades, estado, " +
                "fechaIniMatUni, fechaFinMatUni, fechaIniMatFam, fechaFinMatFam, fechaIniMatPub, fechaFinMatPub" +
                ") VALUES (?, ?, 0, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = db.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, fechaIni.toString());
            pst.setString(2, fechaFin.toString());
            pst.setString(3, estado);
            pst.setString(4, iniMatUni.toString());
            pst.setString(5, finMatUni.toString());
            pst.setString(6, iniMatFam.toString());
            pst.setString(7, finMatFam.toString());
            pst.setString(8, iniMatPub.toString());
            pst.setString(9, finMatPub.toString());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int obtenerUltimoTrimestreId() {
        String sql = "SELECT idTrimestre FROM Trimestre ORDER BY idTrimestre DESC LIMIT 1";
        try (Connection conn = db.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            if (rs.next())
                return rs.getInt("idTrimestre");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public void abrirPlazoLibre(int idTrimestre) {
        String sql = "UPDATE Trimestre SET estado='plazo_libre' WHERE idTrimestre=?";
        try (Connection conn = db.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, idTrimestre);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public List<TrimestreDTO> getAllTrimestres() {
        List<TrimestreDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM Trimestre WHERE fechaIni IS NOT NULL ORDER BY idTrimestre DESC";
        try (Connection conn = db.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                TrimestreDTO t = new TrimestreDTO();
                t.setId(rs.getInt("idTrimestre"));
                t.setFechaIni(parseDate(rs.getString("fechaIni")));
                t.setFechaFin(parseDate(rs.getString("fechaFin")));
                t.setIniMatUni(parseDate(rs.getString("fechaIniMatUni")));
                t.setFinMatUni(parseDate(rs.getString("fechaFinMatUni")));
                t.setIniMatFam(parseDate(rs.getString("fechaIniMatFam")));
                t.setFinMatFam(parseDate(rs.getString("fechaFinMatFam")));
                t.setIniMatPub(parseDate(rs.getString("fechaIniMatPub")));
                t.setFinMatPub(parseDate(rs.getString("fechaFinMatPub")));

                t.setEstado(rs.getString("estado"));
                lista.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public String getEstado(int id) {
    	String estado="";
    	String sql = "SELECT estado FROM Trimestre WHERE idTrimestre = ?";
    	try(Connection con = db.getConnection()){
    		PreparedStatement pst = con.prepareStatement(sql);
    		pst.setInt(1, id);
    		estado = pst.executeQuery().getString(1);
    	} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    	return estado;
    }

    // Actualiza los datos de un trimestre existente
    public void updateTrimestre(TrimestreDTO t) {
        String sql = "UPDATE Trimestre SET fechaIni=?, fechaFin=?, fechaIniMatUni=?, fechaFinMatUni=?, "
                   + "fechaIniMatFam=?, fechaFinMatFam=?, fechaIniMatPub=?, fechaFinMatPub=?, estado=? "
                   + "WHERE idTrimestre=?";
        try (Connection conn = db.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, t.getFechaIni().toString());
            pst.setString(2, t.getFechaFin().toString());
            pst.setString(3, t.getIniMatUni().toString());
            pst.setString(4, t.getFinMatUni().toString());
            pst.setString(5, t.getIniMatFam().toString());
            pst.setString(6, t.getFinMatFam().toString());
            pst.setString(7, t.getIniMatPub().toString());
            pst.setString(8, t.getFinMatPub().toString());
            pst.setString(9, t.getEstado());
            pst.setInt(10, t.getId());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public int getIdActividadPorTrimestre(int id) {
    	int devolver = -1;
    	String query = "SELECT A.idActividad\r\n"
    			+ "FROM Actividades A\r\n"
    			+ "WHERE A.idTrimestre = ?";
    	
    	try(Connection con = db.getConnection()){
    		PreparedStatement pst = con.prepareStatement(query);
    		pst.setInt(1,id);
    		devolver = pst.executeQuery().getInt(1);
    	}catch(SQLException e) {
    		e.printStackTrace();
    	}
    	return devolver;
    }
    
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        return LocalDate.parse(dateStr);
    }
    
//    /*Mover a actividad dao*/
//    public boolean hayPlazas(int idActividad) {
//        String sql = " SELECT A.plazasMax, \r\n"
//        		+ "                   (SELECT COUNT(*) \r\n"
//        		+ "                    FROM Matriculas M \r\n"
//        		+ "                    WHERE M.idActividad = A.idActividad AND M.estado = 'activo') AS matriculados\r\n"
//        		+ "            FROM Actividades A\r\n"
//        		+ "            WHERE A.idActividad = ?";
//
//        try (Connection con = db.getConnection();
//             PreparedStatement pst = con.prepareStatement(sql)) {
//            pst.setInt(1, idActividad);
//            try (ResultSet rs = pst.executeQuery()) {
//                if (rs.next()) {
//                    int plazasMax = rs.getInt("plazasMax");
//                    int matriculados = rs.getInt("matriculados");
//                    return (plazasMax - matriculados) > 0;
//                }
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return false;
//    }
//    
//    public ArrayList<Integer> getActividadesPorTrimestre(int idTrimestre) {
//        ArrayList<Integer> actividades = new ArrayList<>();
//        String query = "SELECT idActividad FROM Actividades WHERE idTrimestre = ?";
//        
//        try (Connection con = db.getConnection();
//             PreparedStatement pst = con.prepareStatement(query)) {
//            pst.setInt(1, idTrimestre);
//            try (ResultSet rs = pst.executeQuery()) {
//                while (rs.next()) {
//                    actividades.add(rs.getInt("idActividad"));
//                }
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return actividades;
//    }
//
//    public void abrirPlazoLibreActividad(int idActividad) {
//        String sql = "UPDATE Actividades SET estado='plazo_libre' WHERE idActividad=?";
//        try (Connection conn = db.getConnection();
//             PreparedStatement pst = conn.prepareStatement(sql)) {
//            pst.setInt(1, idActividad);
//            pst.executeUpdate();
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//    }
//    
//    public String getEstadoActividad(int idActividad) {
//        String estado = null;
//        String sql = "SELECT estado FROM Actividades WHERE idActividad = ?";
//        try (Connection con = db.getConnection();
//             PreparedStatement pst = con.prepareStatement(sql)) {
//            pst.setInt(1, idActividad);
//            try (ResultSet rs = pst.executeQuery()) {
//                if (rs.next()) {
//                    estado = rs.getString("estado");
//                }
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return estado;
//    }
}
