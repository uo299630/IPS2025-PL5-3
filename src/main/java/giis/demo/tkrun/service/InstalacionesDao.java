package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import giis.demo.util.Database;

public class InstalacionesDao {
    private Database db = new Database();

    /**
     * Devuelve un mapa con las instalaciones disponibles:
     * nombre -> idInstalaciones
     */
    public Map<String, Integer> obtenerInstalacionesDisponibles() {
        Map<String, Integer> mapa = new HashMap<>();
        String sql = "SELECT idInstalaciones FROM Instalaciones WHERE estado = 'sin reservar'";

        try (Connection conn = db.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                mapa.put(rs.getString("nombre"), rs.getInt("idInstalaciones"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener instalaciones: " + e.getMessage());
        }
        return mapa;
    }

    /**
     * Guarda una nueva reserva en la base de datos.
     */
    public void guardarEnBaseDeDatos(int idInstalacion, int idActividad,
                                     String fechaIni, String fechaFin,
                                     String horaIni, String horaFin) {
        String sql = "UPDATE Instalaciones SET fechaIniReserva=?, fechaFinReserva=?, horaIniReserva=?, horaFinReserva=?, estado='reservado', idActividad=? WHERE idInstalaciones=?";
        try (Connection conn = db.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, fechaIni);
            pst.setString(2, fechaFin);
            pst.setString(3, horaIni);
            pst.setString(4, horaFin);
            pst.setInt(5, idActividad);
            pst.setInt(6, idInstalacion);
            pst.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar la reserva: " + e.getMessage());
        }
    }

    public String[] getInstalacionesId() {
        ArrayList<String> lista = new ArrayList<>();
        String sql = "SELECT idInstalaciones FROM Instalaciones WHERE estado = 'sin reservar'";

        try (Connection conn = db.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                lista.add(String.valueOf(rs.getInt("idInstalaciones")));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener instalaciones disponibles: " + e.getMessage(), e);
        }

        return lista.toArray(new String[0]);
    }
    public String getDinero(Object selectedItem) {
        if (selectedItem == null) {
            return "0";
        }

        String idStr = selectedItem.toString().trim();
        if (idStr.isEmpty()) {
            return "0";
        }

        int id = Integer.parseInt(idStr);
        String sql = "SELECT precio FROM instalaciones WHERE idInstalaciones = ?";
        String dinero = "0";

        try (Connection conn = db.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    dinero = String.valueOf(rs.getDouble("precio"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener precio de la instalación: " + e.getMessage(), e);
        }

        return dinero;
    }
    
    public boolean existeReserva(int idSala, String fechaIni, String fechaFin, String horaIni, String horaFin) {
        String sql = "SELECT COUNT(*) FROM ReservasSalas\r\n"
        		+ "WHERE idSala = ?\r\n"
        		+ "  AND estado = 'reservado'\r\n"
        		+ "  AND (\r\n"
        		+ "       (? BETWEEN fechaIni AND fechaFin)\r\n"
        		+ "    OR  (? BETWEEN fechaIni AND fechaFin)\r\n"
        		+ "    OR  (fechaIni BETWEEN ? AND ?)\r\n"
        		+ "  )\r\n"
        		+ "  AND (\r\n"
        		+ "       (? < horaFin AND ? > horaInicio)\r\n"
        		+ "  )";
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSala);
            ps.setString(2, fechaFin);
            ps.setString(3, fechaIni);
            ps.setString(4, horaFin);
            ps.setString(5, horaIni);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0; // true si hay colisión
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

}
