package giis.demo.tkrun.service;

import java.sql.*;
import java.time.LocalDate;
import giis.demo.tkrun.model.ActividadDto;
import giis.demo.util.Database;

public class ReservasSalasDao {

    private Database db = new Database();
    private ActividadDao actividadDao = new ActividadDao();
    private SalasDao salasDao = new SalasDao();

    /**
     * Crea una reserva en base a una actividad (heredando su horaIni y horaFin)
     */
    public void crearReservaPorActividad(int idSala, int idActividad, LocalDate fechaReserva) {
        ActividadDto actividad = actividadDao.getActividadPorId(idActividad);
        if (actividad == null) {
            throw new RuntimeException("No existe la actividad con id: " + idActividad);
        }

        String horaInicio = actividad.getHoraIni();
        String horaFin = actividad.getHoraFin();

        String sql = "INSERT INTO ReservasSalas "
        		+ "(idSala, idActividad, fechaReserva, horaInicio, horaFin, estado)"
        		+ " VALUES (?, ?, ?, ?, ?, 'reservado')";

        try (Connection conn = db.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, idSala);
            pst.setInt(2, idActividad);
            pst.setString(3, fechaReserva.toString());
            pst.setString(4, horaInicio);
            pst.setString(5, horaFin);

            pst.executeUpdate();

            // Opcional: marcar sala como reservada
            salasDao.actualizarEstadoSala(idSala, "reservado");

        } catch (SQLException e) {
            throw new RuntimeException("Error al crear reserva: " + e.getMessage(), e);
        }
    }

    /**
     * Libera la sala si todas sus reservas finalizan
     */
    public void liberarSalaSiNoTieneReservasActivas(int idSala, String fechaActual, String horaActual) {
        String sql ="SELECT COUNT(*) AS num FROM ReservasSalas "
        		+ "WHERE idSala=? AND estado='reservado'AND "
        		+ "(fechaReserva > ? OR (fechaReserva = ? AND horaFin > ?))";

        try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, idSala);
            pst.setString(2, fechaActual);
            pst.setString(3, fechaActual);
            pst.setString(4, horaActual);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next() && rs.getInt("num") == 0) {
                    salasDao.actualizarEstadoSala(idSala, "sin reservar");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al liberar sala: " + e.getMessage(), e);
        }
    }
}
