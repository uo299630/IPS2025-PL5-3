  package giis.demo.tkrun;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Ventana para configurar un trimestre con todas las fechas.
 */
public class VentanaPlanificarTrimestre extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTextField txtFechaIni, txtFechaFin;
    private JTextField txtIniMatUni, txtFinMatUni;
    private JTextField txtIniMatFam, txtFinMatFam;
    private JTextField txtIniMatPub, txtFinMatPub;
    private TrimestreDao dao = new TrimestreDao();

    public VentanaPlanificarTrimestre() {
        setTitle("Configurar Trimestre");
        setSize(550, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("Planificar nuevo trimestre", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridLayout(10, 2, 10, 8));
        panelForm.setBorder(BorderFactory.createEmptyBorder(10, 50, 10, 50));

        // Fechas generales del trimestre
        panelForm.add(new JLabel("Fecha inicio actividades:"));
        txtFechaIni = new JTextField();
        panelForm.add(txtFechaIni);

        panelForm.add(new JLabel("Fecha fin actividades:"));
        txtFechaFin = new JTextField();
        panelForm.add(txtFechaFin);

        // Fechas matrícula personal Uni
        panelForm.add(new JLabel("Inicio matrícula personal Uni:"));
        txtIniMatUni = new JTextField();
        panelForm.add(txtIniMatUni);

        panelForm.add(new JLabel("Fin matrícula personal Uni:"));
        txtFinMatUni = new JTextField();
        panelForm.add(txtFinMatUni);

        // Fechas matrícula familiares
        panelForm.add(new JLabel("Inicio matrícula familiares:"));
        txtIniMatFam = new JTextField();
        panelForm.add(txtIniMatFam);

        panelForm.add(new JLabel("Fin matrícula familiares:"));
        txtFinMatFam = new JTextField();
        panelForm.add(txtFinMatFam);

        // Fechas matrícula público general
        panelForm.add(new JLabel("Inicio matrícula público general:"));
        txtIniMatPub = new JTextField();
        panelForm.add(txtIniMatPub);

        panelForm.add(new JLabel("Fin matrícula público general:"));
        txtFinMatPub = new JTextField();
        panelForm.add(txtFinMatPub);

        JButton btnGuardar = new JButton("Guardar trimestre");
        JButton btnAbrirPlazo = new JButton("Abrir plazo libre");

        btnGuardar.addActionListener(e -> guardarTrimestre());
        btnAbrirPlazo.addActionListener(e -> abrirPlazoLibre());

        panelForm.add(btnGuardar);
        panelForm.add(btnAbrirPlazo);

        add(panelForm, BorderLayout.CENTER);
    }

    private void guardarTrimestre() {
        try {
            LocalDate fechaIni = LocalDate.parse(txtFechaIni.getText().trim());
            LocalDate fechaFin = LocalDate.parse(txtFechaFin.getText().trim());
            LocalDate iniMatUni = LocalDate.parse(txtIniMatUni.getText().trim());
            LocalDate finMatUni = LocalDate.parse(txtFinMatUni.getText().trim());
            LocalDate iniMatFam = LocalDate.parse(txtIniMatFam.getText().trim());
            LocalDate finMatFam = LocalDate.parse(txtFinMatFam.getText().trim());
            LocalDate iniMatPub = LocalDate.parse(txtIniMatPub.getText().trim());
            LocalDate finMatPub = LocalDate.parse(txtFinMatPub.getText().trim());

            dao.insertarTrimestre(fechaIni, fechaFin,
                    iniMatUni, finMatUni,
                    iniMatFam, finMatFam,
                    iniMatPub, finMatPub,
                    "activo");

            JOptionPane.showMessageDialog(this, "Trimestre guardado correctamente.", "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto. Use YYYY-MM-DD.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirPlazoLibre() {
        int id = dao.obtenerUltimoTrimestreId();
        if (id != -1) {
            dao.abrirPlazoLibre(id);
            JOptionPane.showMessageDialog(this, "Plazo libre abierto para el trimestre " + id + ".", "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "No se encontró ningún trimestre activo.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
