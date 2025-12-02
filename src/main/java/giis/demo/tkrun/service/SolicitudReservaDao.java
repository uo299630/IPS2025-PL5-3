package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import giis.demo.tkrun.model.SolicitudReservaDto;
import giis.demo.util.Database;

public class SolicitudReservaDao {

	Database db = new Database();
	
	public void insertarSolicitud(String dni, int idSala, LocalDate fechaIni, LocalDate fechaFin, LocalTime horaInicio, LocalTime horaFin) {
        String sql = "INSERT INTO SolicitudesReserva(dniSolicitante,idSala,fechaIni,fechaFin,horaInicio,horaFin) VALUES(?,?,?,?,?,?)";

        try (Connection c = db.getConnection(); PreparedStatement pst = c.prepareStatement(sql)) {
            pst.setString(1, dni);
            pst.setInt(2, idSala);
            pst.setString(3, fechaIni.toString());
            pst.setString(4, fechaFin.toString());
            pst.setString(5, horaInicio.toString());
            pst.setString(6, horaFin.toString());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar solicitud: " + e.getMessage(), e);
        }
    }
	
	public List<SolicitudReservaDto> getSolicitudesPendientes() {
        String sql = "SELECT s.*, sa.nombre AS nombreSala FROM SolicitudesReserva s JOIN Salas sa ON s.idSala = sa.idSala WHERE s.estado='pendiente'";
        List<SolicitudReservaDto> lista = new ArrayList<>();

        try (Connection c = db.getConnection(); PreparedStatement pst = c.prepareStatement(sql)) {
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                SolicitudReservaDto dto = new SolicitudReservaDto();
                dto.setIdSolicitud(rs.getInt("idSolicitud"));
                dto.setDniSolicitante(rs.getString("dniSolicitante"));
                dto.setIdSala(rs.getInt("idSala"));
                dto.setNombreSala(rs.getString("nombreSala"));
                dto.setFechaIni(LocalDate.parse(rs.getString("fechaIni")));
                dto.setFechaFin(LocalDate.parse(rs.getString("fechaFin")));
                dto.setHoraInicio(LocalTime.parse(rs.getString("horaInicio")));
                dto.setHoraFin(LocalTime.parse(rs.getString("horaFin")));
                lista.add(dto);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener solicitudes: " + e.getMessage(), e);
        }

        return lista;
    }

    public void actualizarEstado(int idSolicitud, String nuevoEstado) {
        String sql = "UPDATE SolicitudesReserva SET estado=? WHERE idSolicitud=?";
        try (Connection c = db.getConnection(); PreparedStatement pst = c.prepareStatement(sql)) {
            pst.setString(1, nuevoEstado);
            pst.setInt(2, idSolicitud);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando solicitud: " + e.getMessage(), e);
        }
    }
}
