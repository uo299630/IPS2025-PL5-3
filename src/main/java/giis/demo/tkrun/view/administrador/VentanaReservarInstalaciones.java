package giis.demo.tkrun.view.administrador;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.InstalacionesDao;
import giis.demo.tkrun.service.SalasDao;

public class VentanaReservarInstalaciones extends JFrame {
    private static final long serialVersionUID = 1L;

    private JComboBox<String> comboBoxInstalacion;
    private JComboBox<String> comboBoxActividad;
    private JComboBox<String> comboBoxSala;
    private JTextField txtDia;
    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JButton btnReservar;

    private InstalacionesDao idao = new InstalacionesDao();
    private ActividadDao adao = new ActividadDao();
    private SalasDao sdao = new SalasDao();

    public VentanaReservarInstalaciones() {
        setTitle("Reservar Instalaciones");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 450);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Dimension fieldSize = new Dimension(180, 25);

        // Fila 1: Instalación
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Instalación disponible:"), gbc);

        gbc.gridx = 1;
        comboBoxInstalacion = new JComboBox<>(idao.getInstalacionesId());
        panel.add(comboBoxInstalacion, gbc);

        // Fila 2: Sala
        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Sala:"), gbc);

        gbc.gridx = 1;
        comboBoxSala = new JComboBox<>();
        panel.add(comboBoxSala, gbc);
        actualizarSalas();

        // Fila 3: Actividad
        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Actividad:"), gbc);

        gbc.gridx = 1;
        comboBoxActividad = new JComboBox<>();
        panel.add(comboBoxActividad, gbc);
        cargarActividadesPorNombre();

        // Fila 4: Día
        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Día:"), gbc);

        gbc.gridx = 1;
        txtDia = new JTextField();
        txtDia.setPreferredSize(fieldSize);
        txtDia.setEditable(false);
        panel.add(txtDia, gbc);
        mostrarDia();

        // Fila 5: Fecha inicio
        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Fecha inicio (YYYY-MM-DD):"), gbc);

        gbc.gridx = 1;
        txtFechaInicio = new JTextField();
        txtFechaInicio.setPreferredSize(fieldSize);
        panel.add(txtFechaInicio, gbc);

        // Fila 6: Fecha fin
        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Fecha fin (YYYY-MM-DD):"), gbc);

        gbc.gridx = 1;
        txtFechaFin = new JTextField();
        txtFechaFin.setPreferredSize(fieldSize);
        panel.add(txtFechaFin, gbc);

        // Fila 7: Botón Reservar
        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        btnReservar = new JButton("Reservar");
        panel.add(btnReservar, gbc);

        // Listeners
        comboBoxInstalacion.addActionListener(e -> actualizarSalas());
        comboBoxActividad.addActionListener(e -> mostrarDia());
        btnReservar.addActionListener(e -> guardarEnBaseDeDatos());

        add(panel);
    }

    private void actualizarSalas() {
        String idInstalacionStr = (String) comboBoxInstalacion.getSelectedItem();
        if (idInstalacionStr == null) return;
        int idInstalacion = Integer.parseInt(idInstalacionStr);
        String[] salas = sdao.getNombreDeSalasPorId(idInstalacion);
        comboBoxSala.setModel(new DefaultComboBoxModel<>(salas));
    }

    private void cargarActividadesPorNombre() {
        comboBoxActividad.removeAllItems();
        for (ActividadDto act : adao.getAllActividades()) {
            comboBoxActividad.addItem(act.getNombre());
        }
    }

    protected void mostrarDia() {
        try {
            String nombreActividad = (String) comboBoxActividad.getSelectedItem();
            if (nombreActividad == null || nombreActividad.trim().isEmpty()) {
                txtDia.setText("");
                return;
            }

            ActividadDto actividad = adao.findByNombre(nombreActividad);
            if (actividad != null) {
                txtDia.setText(actividad.getDias() != null ? actividad.getDias() : "No especificado");
            } else {
                txtDia.setText("No encontrada / inactiva");
            }

        } catch (Exception e) {
            txtDia.setText("Error al cargar día");
            e.printStackTrace();
        }
    }

    protected void guardarEnBaseDeDatos() {
        try {
            String idInstalacionStr = (String) comboBoxInstalacion.getSelectedItem();
            String nombreActividad = (String) comboBoxActividad.getSelectedItem();
            String nombreSala = (String) comboBoxSala.getSelectedItem();
            String fechaIni = txtFechaInicio.getText().trim();
            String fechaFin = txtFechaFin.getText().trim();

            if (idInstalacionStr == null || nombreActividad == null || nombreSala == null ||
                fechaIni.isEmpty() || fechaFin.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Por favor, complete todos los campos obligatorios.",
                        "Campos incompletos", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate ini = LocalDate.parse(fechaIni);
            LocalDate fin = LocalDate.parse(fechaFin);

            if (ini.isAfter(fin)) {
                JOptionPane.showMessageDialog(this,
                        "La fecha de inicio no puede ser posterior a la fecha de fin.",
                        "Error en fechas", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ActividadDto actividad = adao.findByNombre(nombreActividad);
            if (actividad == null) {
                JOptionPane.showMessageDialog(this,
                        "No se pudo encontrar la actividad seleccionada.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int idSala = sdao.getIdSalaPorNombre(nombreSala);

            boolean existe = idao.existeReserva(idSala, fechaIni, fechaFin,
                    actividad.getHoraIni(), actividad.getHoraFin());

            if (existe) {
                JOptionPane.showMessageDialog(this,
                        "La sala ya está reservada en ese horario.\nPor favor, elija otra sala o fecha.",
                        "Colisión detectada", JOptionPane.WARNING_MESSAGE);
                return;
            }

            idao.guardarEnBaseDeDatos(
                    Integer.parseInt(idInstalacionStr),
                    actividad.getIdActividad(),
                    fechaIni, fechaFin,
                    actividad.getHoraIni(), actividad.getHoraFin()
            );

            JOptionPane.showMessageDialog(this,
                    "Reserva guardada correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar en la base de datos: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaReservarInstalaciones ventana = new VentanaReservarInstalaciones();
            ventana.setVisible(true);
        });
    }
}
