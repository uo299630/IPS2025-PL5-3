package giis.demo.tkrun.view.administrador;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import giis.demo.tkrun.model.ReservasSalasDto;
import giis.demo.tkrun.service.ReservasSalasDao;



/**
 * Ventana para que el administrador cancele reservas de un día concreto
 */
public class VentanaCancelarActividadesPuntuales extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTable tableReservas;
    private DefaultTableModel tableModel;
    private JButton btnCancelar;
    private JSpinner dateSpinner;

    private ReservasSalasDao dao = new ReservasSalasDao(); // DAO con métodos para acceder a la base de datos

    public VentanaCancelarActividadesPuntuales() {
        setTitle("Cancelar Reservas de Actividades");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initComponents();
        loadReservas(LocalDate.now());
    }

    private void initComponents() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Panel superior para seleccionar fecha
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Seleccionar fecha:"));

        dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        topPanel.add(dateSpinner);

        JButton btnCargar = new JButton("Cargar reservas");
        btnCargar.addActionListener(e -> {
            LocalDate fecha = getFechaSeleccionada();
            loadReservas(fecha);
        });
        topPanel.add(btnCargar);

        panel.add(topPanel, BorderLayout.NORTH);

        // Tabla de reservas
        tableModel = new DefaultTableModel(new Object[]{"ID Reserva", "Actividad", "Sala", "Hora Inicio", "Hora Fin", "Solicitante"}, 0) {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableReservas = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableReservas);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Botón cancelar reserva del día
        btnCancelar = new JButton("Cancelar reserva del día");
        btnCancelar.addActionListener(e -> cancelarReservaSeleccionada());
        panel.add(btnCancelar, BorderLayout.SOUTH);

        getContentPane().add(panel);
    }

    private LocalDate getFechaSeleccionada() {
        return LocalDate.ofInstant(((java.util.Date) dateSpinner.getValue()).toInstant(), java.time.ZoneId.systemDefault());
    }

    private void loadReservas(LocalDate fecha) {
        tableModel.setRowCount(0); // Limpiar tabla
        try {
            List<ReservasSalasDto> reservas = dao.obtenerReservasPorFecha(fecha);
            for (ReservasSalasDto r : reservas) {
                tableModel.addRow(new Object[]{
                        r.getIdReservaSala(),
                        r.getNombreActividad(),
                        r.getNombreSala(),
                        r.getHoraInicio(),
                        r.getHoraFin(),
                        r.getDniSolicitante()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar reservas: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelarReservaSeleccionada() {
        int fila = tableReservas.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una reserva para cancelar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idReserva = (int) tableModel.getValueAt(fila, 0);
        String nombreActividad = (String) tableModel.getValueAt(fila, 1);
        LocalDate fecha = getFechaSeleccionada();

        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Desea cancelar la reserva del día " + fecha + " de la actividad " + nombreActividad + "?",
                "Confirmar cancelación",
                JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            try {
                dao.cancelarReservaDelDia(idReserva, fecha, "Dia cancelador por movimiento de otra actividad");
                JOptionPane.showMessageDialog(this, "Reserva cancelada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                loadReservas(fecha); // refrescar tabla
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al cancelar la reserva: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Para pruebas rápidas
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaCancelarActividadesPuntuales().setVisible(true));
    }
}
