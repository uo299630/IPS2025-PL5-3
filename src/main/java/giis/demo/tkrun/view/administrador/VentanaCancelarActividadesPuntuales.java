package giis.demo.tkrun.view.administrador;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingUtilities;

import giis.demo.tkrun.model.ReservasSalasDto;
import giis.demo.tkrun.service.ReservasSalasDao;

public class VentanaCancelarActividadesPuntuales extends JFrame {
    private static final long serialVersionUID = 1L;

    private JSpinner weekSpinner;
    private ReservasSalasDao dao = new ReservasSalasDao();

    public VentanaCancelarActividadesPuntuales() {
        setTitle("Cancelar Reservas - Calendario Semanal");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initComponents();
        loadSemana(LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
    }

    private void initComponents() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Seleccionar lunes de la semana:"));
        weekSpinner = new JSpinner(new SpinnerDateModel());
        weekSpinner.setEditor(new JSpinner.DateEditor(weekSpinner, "yyyy-MM-dd"));
        topPanel.add(weekSpinner);

        JButton btnCargar = new JButton("Cargar semana");
        btnCargar.addActionListener(e -> {
            LocalDate lunes = getFechaSeleccionada().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            loadSemana(lunes);
        });
        topPanel.add(btnCargar);

        panel.add(topPanel, BorderLayout.NORTH);
        getContentPane().add(panel);
    }

    private LocalDate getFechaSeleccionada() {
        return LocalDate.ofInstant(((java.util.Date) weekSpinner.getValue()).toInstant(),
                java.time.ZoneId.systemDefault());
    }

    private void loadSemana(LocalDate lunes) {
        getContentPane().removeAll();

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Seleccionar lunes de la semana:"));
        topPanel.add(weekSpinner);

        JButton btnCargar = new JButton("Cargar semana");
        btnCargar.addActionListener(e -> {
            LocalDate fecha = getFechaSeleccionada().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            loadSemana(fecha);
        });
        topPanel.add(btnCargar);

        panel.add(topPanel, BorderLayout.NORTH);

        // Obtener reservas
        LocalDate domingo = lunes.plusDays(6);
        List<ReservasSalasDto> reservas;
        try {
            reservas = dao.obtenerReservasEntreFechas(lunes, domingo);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar reservas: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int horaInicio = 8;
        int horaFin = 22;

        DayOfWeek[] diasSemana = DayOfWeek.values();
        JPanel gridPanel = new JPanel(new GridLayout(horaFin - horaInicio + 2, diasSemana.length + 1));

        gridPanel.add(new JLabel("Hora/Día", JLabel.CENTER));
        for (DayOfWeek dia : diasSemana)
            gridPanel.add(new JLabel(dia.toString(), JLabel.CENTER));

        // CREAR CELDAS
        for (int h = horaInicio; h <= horaFin; h++) {
            gridPanel.add(new JLabel(h + ":00", JLabel.CENTER));
            int aux = h;

            for (DayOfWeek dia : diasSemana) {
                JButton btn = new JButton();
                LocalDate fechaActual = lunes.plusDays(dia.getValue() - 1);

                // Buscar reserva correspondiente a esa hora
                ReservasSalasDto reservaHora = reservas.stream()
                        .filter(r -> r.getHoraInicio().getHour() <= aux
                                && r.getHoraFin().getHour() > aux
                                && (!fechaActual.isBefore(r.getFechaIni()) && !fechaActual.isAfter(r.getFechaFin())))
                        .findFirst()
                        .orElse(null);

                if (reservaHora != null) {
                    final ReservasSalasDto r = reservaHora;

                    btn.setText(r.getNombreActividad());

                    // 🎨 COLOR SEGÚN TIPO DE RESERVA
                    if (r.getIdActividad() != 0) {
                        btn.setBackground(new Color(135, 206, 250)); // Azul claro
                    } else if (r.getDniSolicitante() != null && !r.getDniSolicitante().equals("-")) {
                        btn.setBackground(new Color(144, 238, 144)); // Verde claro
                    } else {
                        btn.setBackground(new Color(255, 200, 120)); // Naranja claro
                    }

                    btn.addActionListener(e -> cancelarReserva(r, fechaActual));
                } else {
                    btn.setEnabled(false);
                }

                gridPanel.add(btn);
            }
        }

        JScrollPane scrollPane = new JScrollPane(gridPanel);
        panel.add(scrollPane, BorderLayout.CENTER);

        getContentPane().add(panel);
        revalidate();
        repaint();
    }

    private void cancelarReserva(ReservasSalasDto reserva, LocalDate fecha) {
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Desea cancelar la reserva del día " + fecha + " de la actividad "
                        + reserva.getNombreActividad() + "?",
                "Confirmar cancelación", JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            try {
                dao.cancelarReservaDelDia(reserva.getIdReservaSala(), fecha,
                        "Dia cancelado por movimiento de otra actividad");

                JOptionPane.showMessageDialog(this, "Reserva cancelada correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);

                loadSemana(fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al cancelar la reserva: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaCancelarActividadesPuntuales().setVisible(true));
    }
}
