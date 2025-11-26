package giis.demo.tkrun.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.ReservasSalasDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.util.Database;

public class ReservasSalasDao {

    private Database db = new Database();
    private ActividadDao actividadDao = new ActividadDao();
    private SalasDao salasDao = new SalasDao();

    public void crearReservaPorActividad(int idSala, int idActividad, LocalDate fechaReserva) {
        ActividadDto actividad = actividadDao.getActividadPorId(idActividad);
        if (actividad == null) throw new RuntimeException("No existe la actividad con id: " + idActividad);

        String horaInicio = String.valueOf(actividad.getHoraIni());
        String horaFin = String.valueOf(actividad.getHoraFin());

        String sql = "INSERT INTO ReservasSalas "
                + "(idSala, idActividad, fechaReserva, horaInicio, horaFin, estado, idSolicitante)"
                + " VALUES (?, ?, ?, ?, ?, 'reservado', NULL)";

        try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, idSala);
            pst.setInt(2, idActividad);
            pst.setString(3, fechaReserva.toString());
            pst.setString(4, horaInicio);
            pst.setString(5, horaFin);
            pst.executeUpdate();
            salasDao.actualizarEstadoSala(idSala, "reservado");
        } catch (SQLException e) {
            throw new RuntimeException("Error al crear reserva: " + e.getMessage(), e);
        }
    }

    public void liberarSalaSiNoTieneReservasActivas(int idSala, String fechaActual, String horaActual) {
        String sql = "SELECT COUNT(*) AS num FROM ReservasSalas "
                + "WHERE idSala=? AND estado='reservado' AND "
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

    public List<String> getHorasDisponibles(int idSala, LocalDate fecha) {
        List<String> disponibles = new ArrayList<>();
        for (int h = 8; h < 22; h++) {
            disponibles.add(String.format("%02d:00-%02d:00", h, h + 1));
        }

        String sql = "SELECT horaInicio, horaFin FROM ReservasSalas "
                + "WHERE idSala = ? AND estado = 'reservado' AND ? BETWEEN fechaIni AND fechaFin";

        try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, idSala);
            pst.setString(2, fecha.toString());

            try (ResultSet rs = pst.executeQuery()) {
                List<String> horasReservadas = new ArrayList<>();
                while (rs.next()) {
                    int inicio = Integer.parseInt(rs.getString("horaInicio").split(":")[0]);
                    int fin = Integer.parseInt(rs.getString("horaFin").split(":")[0]);
                    for (int i = inicio; i < fin; i++) {
                        horasReservadas.add(String.format("%02d:00-%02d:00", i, i + 1));
                    }
                }
                disponibles.removeAll(horasReservadas);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener horas disponibles: " + e.getMessage(), e);
        }

        return disponibles;
    }

    public boolean horasSeguidas(String id, int idSala, LocalDate fecha, int hora) {
        if (id == null || id.isEmpty()) return false;

        String sql = "SELECT horaInicio, horaFin FROM ReservasSalas "
                + "WHERE idSala = ? AND estado = 'reservado' AND ? BETWEEN fechaIni AND fechaFin "
                + "AND idSolicitante = ?";

        try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, idSala);
            pst.setString(2, fecha.toString());
            pst.setString(3, id);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    int inicio = Integer.parseInt(rs.getString("horaInicio").split(":")[0]);
                    int fin = Integer.parseInt(rs.getString("horaFin").split(":")[0]);
                    if (hora == inicio - 1 || hora == fin) return true;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al comprobar horas contiguas: " + e.getMessage(), e);
        }

        return false;
    }

    public void crearReservaPersonal(String dniSolicitante, int idSala, String fecha, String hora) {
        String horaInicioStr = hora.split("-")[0];
        String horaFinStr = hora.split("-")[1];

        LocalTime horaInicio = LocalTime.parse(horaInicioStr.trim());
        LocalTime horaFin = LocalTime.parse(horaFinStr.trim());

        String sql = "INSERT INTO ReservasSalas "
                + "(idSala, fechaIni, fechaFin, horaInicio, horaFin, idSolicitante, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'reservado')";

        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idSala);
            ps.setString(2, fecha);
            ps.setString(3, fecha);
            ps.setString(4, horaInicio.toString());
            ps.setString(5, horaFin.toString());
            ps.setString(6, dniSolicitante);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al crear reserva personal: " + e.getMessage(), e);
        }
    }

    public void cancelarReservaDelDia(int idReserva, LocalDate fecha, String motivoExtra) {
        String sqlIdAct = "SELECT idActividad, idSolicitante FROM ReservasSalas WHERE idReservaSala = ?";
        try (Connection conn = db.getConnection()) {
            int idActividad;
            String dniSolicitante;

            try (PreparedStatement pst = conn.prepareStatement(sqlIdAct)) {
                pst.setInt(1, idReserva);
                ResultSet rs = pst.executeQuery();
                if (!rs.next()) throw new RuntimeException("No existe la reserva con ese ID.");
                idActividad = rs.getInt("idActividad");
                dniSolicitante = rs.getString("idSolicitante");
            }

            // Insertar cancelación puntual
            String sqlCancel = "INSERT INTO CancelacionesActividad (idActividad, fecha, motivo) VALUES (?, ?, ?)";
            try (PreparedStatement pst = conn.prepareStatement(sqlCancel)) {
                pst.setInt(1, idActividad);
                pst.setString(2, fecha.toString());
                pst.setString(3, motivoExtra != null ? motivoExtra : "Cancelación puntual");
                pst.executeUpdate();
            }

            // Avisos
            SolicitanteDao solicitanteDao = new SolicitanteDao();
            List<SolicitanteDto> matriculados = new ArrayList<>();

            if (dniSolicitante != null && !"ADMIN".equals(dniSolicitante)) {
                SolicitanteDto s = solicitanteDao.findByDni(dniSolicitante);
                if (s != null) matriculados.add(s);
            } else {
                String sqlMat = "SELECT s.* FROM Solicitantes s "
                        + "JOIN Matriculas m ON m.dniSolicitante = s.dniSolicitantes "
                        + "WHERE m.idActividad = ? AND m.estado='activo'";
                try (PreparedStatement pst = conn.prepareStatement(sqlMat)) {
                    pst.setInt(1, idActividad);
                    ResultSet rs = pst.executeQuery();
                    while (rs.next()) matriculados.add(solicitanteDao.mapSolicitante(rs));
                }
            }

            String mensaje = "Se ha cancelado la actividad del día " + fecha + ".";
            String sqlAviso = "INSERT INTO Avisos "
                    + "(dniSolicitante, telefono, idActividad, tipoAviso, fechaAfectada, mensaje) "
                    + "VALUES (?, ?, ?, 'CANCELACION_DIA', ?, ?)";
            for (SolicitanteDto s : matriculados) {
                String telefono = s.getTelefono() != null ? s.getTelefono() : "";
                try (PreparedStatement pst = conn.prepareStatement(sqlAviso)) {
                    pst.setString(1, s.getDniSolicitantes());
                    pst.setString(2, telefono);
                    pst.setInt(3, idActividad);
                    pst.setString(4, fecha.toString());
                    pst.setString(5, mensaje);
                    pst.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al cancelar día puntual: " + e.getMessage(), e);
        }
    }

    public List<ReservasSalasDto> obtenerReservasPorFecha(LocalDate fecha) {
        List<ReservasSalasDto> lista = new ArrayList<>();
        String sql = "SELECT r.idReservaSala, r.idSala, s.nombre AS nombreSala, r.idActividad, "
                + "COALESCE(a.nombre, 'Reserva personal') AS nombreActividad, "
                + "r.fechaIni, r.fechaFin, r.horaInicio, r.horaFin, r.idSolicitante AS dniSolicitante, r.estado "
                + "FROM ReservasSalas r "
                + "JOIN Salas s ON r.idSala = s.idSala "
                + "LEFT JOIN Actividades a ON r.idActividad = a.idActividad "
                + "WHERE r.estado != 'cancelado' "
                + "  AND ? BETWEEN r.fechaIni AND r.fechaFin "
                + "  AND (r.idActividad IS NULL OR a.dias LIKE '%' || ? || '%') "
                + "  AND NOT EXISTS ( "
                + "      SELECT 1 FROM CancelacionesActividad c "
                + "      WHERE c.idActividad = r.idActividad "
                + "        AND c.fecha = ? "
                + ");";
        try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            String diaSemana = fecha.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("es", "ES")).toLowerCase()
                    .replace("á","a").replace("é","e").replace("í","i").replace("ó","o").replace("ú","u");
            pst.setString(1, fecha.toString());
            pst.setString(2, diaSemana);
            pst.setString(3, fecha.toString());
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ReservasSalasDto(
                            rs.getInt("idReservaSala"),
                            rs.getInt("idSala"),
                            rs.getString("nombreSala"),
                            rs.getInt("idActividad"),
                            rs.getString("nombreActividad"),
                            LocalDate.parse(rs.getString("fechaIni")),
                            LocalDate.parse(rs.getString("fechaFin")),
                            LocalTime.parse(rs.getString("horaInicio")),
                            LocalTime.parse(rs.getString("horaFin")),
                            rs.getString("dniSolicitante") == null ? "-" : rs.getString("dniSolicitante"),
                            rs.getString("estado")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener reservas: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<ReservasSalasDto> obtenerReservasEntreFechas(LocalDate inicio, LocalDate fin) {
        List<ReservasSalasDto> lista = new ArrayList<>();
        String sql = "SELECT r.idReservaSala, r.idSala, s.nombre AS nombreSala, r.idActividad, "
                + "COALESCE(a.nombre, 'Reserva personal') AS nombreActividad, "
                + "r.fechaIni, r.fechaFin, r.horaInicio, r.horaFin, r.idSolicitante AS dniSolicitante, r.estado, a.dias "
                + "FROM ReservasSalas r "
                + "JOIN Salas s ON r.idSala = s.idSala "
                + "LEFT JOIN Actividades a ON r.idActividad = a.idActividad "
                + "WHERE r.estado != 'cancelado' "
                + "  AND r.fechaFin >= ? AND r.fechaIni <= ? "
                + "ORDER BY r.fechaIni, r.horaInicio";

        try (Connection conn = db.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, inicio.toString());
            pst.setString(2, fin.toString());

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    String diasStr = rs.getString("dias");
                    LocalDate fechaIni = LocalDate.parse(rs.getString("fechaIni"));
                    LocalDate fechaFin = LocalDate.parse(rs.getString("fechaFin"));

                    for (LocalDate fecha = fechaIni.isBefore(inicio) ? inicio : fechaIni;
                         !fecha.isAfter(fechaFin) && !fecha.isAfter(fin);
                         fecha = fecha.plusDays(1)) {

                        // Filtrar por días de la actividad
                        boolean incluir = (diasStr == null || diasStr.isEmpty());
                        if (!incluir) {
                            DayOfWeek dayOfWeek = fecha.getDayOfWeek();
                            String nombreDia = dayOfWeek.getDisplayName(TextStyle.FULL, Locale.of("es","ES")).toLowerCase()
                                    .replace("á","a").replace("é","e").replace("í","i")
                                    .replace("ó","o").replace("ú","u");
                            for (String d : diasStr.split(",")) {
                                if (d.trim().equalsIgnoreCase(nombreDia)) {
                                    incluir = true;
                                    break;
                                }
                            }
                        }

                        // NUEVO: comprobar si hay cancelación puntual en CancelacionesActividad
                        String sqlCancel = "SELECT 1 FROM CancelacionesActividad WHERE idActividad = ? AND fecha = ?";
                        try (PreparedStatement pstCancel = conn.prepareStatement(sqlCancel)) {
                            pstCancel.setInt(1, rs.getInt("idActividad"));
                            pstCancel.setString(2, fecha.toString());
                            try (ResultSet rsCancel = pstCancel.executeQuery()) {
                                if (rsCancel.next()) {
                                    incluir = false; // si hay cancelación, no incluir
                                }
                            }
                        }

                        if (incluir) {
                            lista.add(new ReservasSalasDto(
                                    rs.getInt("idReservaSala"),
                                    rs.getInt("idSala"),
                                    rs.getString("nombreSala"),
                                    rs.getInt("idActividad"),
                                    rs.getString("nombreActividad"),
                                    fecha,
                                    fecha,
                                    LocalTime.parse(rs.getString("horaInicio")),
                                    LocalTime.parse(rs.getString("horaFin")),
                                    rs.getString("dniSolicitante") == null ? "-" : rs.getString("dniSolicitante"),
                                    rs.getString("estado")
                            ));
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener reservas entre fechas: " + e.getMessage(), e);
        }
        return lista;
    }

}
