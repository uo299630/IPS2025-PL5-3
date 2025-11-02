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

public class VentanaReservarInstalaciones extends JFrame {
    private static final long serialVersionUID = 1L;

    private JComboBox<String> comboBoxInstalacion;
    private JComboBox<String> comboBoxActividad;
    private JTextField txtDia;
    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JTextField txtHoraInicio;
    private JTextField txtHoraFin;
    private JTextField txtPrecio;
    private JButton btnReservar;

    private InstalacionesDao idao = new InstalacionesDao();
    private ActividadDao adao = new ActividadDao();

    public VentanaReservarInstalaciones() {
        setTitle("Reservar Instalaciones");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(420, 520);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Dimension fieldSize = new Dimension(180, 25);

        // --- Fila 1: Instalación ---
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Instalación disponible:"), gbc);

        gbc.gridx = 1;
        comboBoxInstalacion = new JComboBox<>(idao.getInstalacionesId());
        panel.add(comboBoxInstalacion, gbc);

        // --- Fila 2: Actividad ---
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Actividad:"), gbc);

        gbc.gridx = 1;
        comboBoxActividad = new JComboBox<>(adao.getActividadesId());
        panel.add(comboBoxActividad, gbc);

        // --- Fila 3: Día ---
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Día:"), gbc);

        gbc.gridx = 1;
        txtDia = new JTextField();
        txtDia.setPreferredSize(fieldSize);
        txtDia.setEditable(false);
        panel.add(txtDia, gbc);
        mostrarDia();

        // --- Fila 4: Fecha inicio ---
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Fecha inicio (YYYY-MM-DD):"), gbc);

        gbc.gridx = 1;
        txtFechaInicio = new JTextField();
        txtFechaInicio.setPreferredSize(fieldSize);
        panel.add(txtFechaInicio, gbc);

        // --- Fila 5: Fecha fin ---
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Fecha fin (YYYY-MM-DD):"), gbc);

        gbc.gridx = 1;
        txtFechaFin = new JTextField();
        txtFechaFin.setPreferredSize(fieldSize);
        panel.add(txtFechaFin, gbc);

        // --- Fila 6: Hora inicio ---
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Hora inicio (HH:MM):"), gbc);

        gbc.gridx = 1;
        txtHoraInicio = new JTextField();
        txtHoraInicio.setPreferredSize(fieldSize);
        panel.add(txtHoraInicio, gbc);

        // --- Fila 7: Hora fin ---
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Hora fin (HH:MM):"), gbc);

        gbc.gridx = 1;
        txtHoraFin = new JTextField();
        txtHoraFin.setPreferredSize(fieldSize);
        panel.add(txtHoraFin, gbc);

        // --- Fila 8: Precio ---
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Precio (€):"), gbc);

        gbc.gridx = 1;
        txtPrecio = new JTextField();
        txtPrecio.setPreferredSize(fieldSize);
        txtPrecio.setEditable(false);
        txtPrecio.setText(idao.getDinero(comboBoxInstalacion.getSelectedItem()));
        panel.add(txtPrecio, gbc);

        // --- Fila 9: Botón Reservar ---
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        btnReservar = new JButton("Reservar");
        panel.add(btnReservar, gbc);

        // === ACTION LISTENERS ===

        // 🟣 Actualiza el precio cuando cambia la instalación
        comboBoxInstalacion.addActionListener(e -> {
            txtPrecio.setText(idao.getDinero(comboBoxInstalacion.getSelectedItem()));
        });

        // 🟢 Actualiza el día cuando cambia la actividad
        comboBoxActividad.addActionListener(e -> mostrarDia());

        // 🟠 Guarda la reserva
        btnReservar.addActionListener(e -> guardarEnBaseDeDatos());

        add(panel);
    }

    protected void mostrarDia() {
        try {
            String idActividadStr = (String) comboBoxActividad.getSelectedItem();
            if (idActividadStr == null || idActividadStr.trim().isEmpty()) {
                txtDia.setText("");
                return;
            }

            int idActividad = Integer.parseInt(idActividadStr);
            ActividadDto actividad = adao.findById(idActividad);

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
        String idInstalacionStr = (String) comboBoxInstalacion.getSelectedItem();
        String idActividadStr = (String) comboBoxActividad.getSelectedItem();
        String fechaIni = txtFechaInicio.getText().trim();
        String fechaFin = txtFechaFin.getText().trim();
        String horaIni = txtHoraInicio.getText().trim();
        String horaFin = txtHoraFin.getText().trim();
        String precioStr = txtPrecio.getText().trim();

        // Validaciones
        if (idInstalacionStr == null || idInstalacionStr.isEmpty() ||
            idActividadStr == null || idActividadStr.isEmpty() ||
            fechaIni.isEmpty() || fechaFin.isEmpty() ||
            horaIni.isEmpty() || horaFin.isEmpty() || precioStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, complete todos los campos obligatorios.",
                    "Campos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate ini, fin;
        try {
            ini = LocalDate.parse(fechaIni);
            fin = LocalDate.parse(fechaFin);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Las fechas deben tener formato YYYY-MM-DD.",
                    "Error en formato de fecha", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!horaIni.matches("^([01]?\\d|2[0-3]):[0-5]\\d$") ||
            !horaFin.matches("^([01]?\\d|2[0-3]):[0-5]\\d$")) {
            JOptionPane.showMessageDialog(this,
                    "Las horas deben tener formato HH:MM.",
                    "Error en formato de hora", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioStr);
            if (precio <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "El precio debe ser un número positivo.",
                    "Error en precio", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (ini.isAfter(fin)) {
            JOptionPane.showMessageDialog(this,
                    "La fecha de inicio no puede ser posterior a la fecha de fin.",
                    "Error en fechas", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Guardar
        try {
            int idActividad = Integer.parseInt(idActividadStr);
            int idInstalacion = Integer.parseInt(idInstalacionStr);

            idao.guardarEnBaseDeDatos(idInstalacion, idActividad, fechaIni, fechaFin, horaIni, horaFin, precio);
            comboBoxActividad.setModel(new DefaultComboBoxModel<>(adao.getActividadesId()));
            comboBoxInstalacion.setModel(new DefaultComboBoxModel<>(idao.getInstalacionesId()));
            JOptionPane.showMessageDialog(this,
                    "Reserva guardada correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar en la base de datos: " + ex.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        
        
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaReservarInstalaciones ventana = new VentanaReservarInstalaciones();
            ventana.setVisible(true);
        });
    }
}
