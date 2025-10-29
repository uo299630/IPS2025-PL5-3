package giis.demo.tkrun.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import giis.demo.tkrun.model.TrimestreDTO;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.TrimestreDao;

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
    private ActividadDao adao = new ActividadDao();
    private JTable tablaTrimestres;
    private DefaultTableModel modeloTabla;
    private JTextField txtNombreTrimestre;


    public VentanaPlanificarTrimestre() {
        setTitle("Configurar Trimestre");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel lblTitulo = new JLabel("Planificar nuevo trimestre", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

     // === PANEL FORMULARIO ===
        JPanel panelForm = new JPanel(new GridLayout(9, 2, 10, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Datos del trimestre"));

        // Nombre del trimestre
        panelForm.add(new JLabel("Nombre del trimestre:"));
        txtNombreTrimestre = new JTextField();
        panelForm.add(txtNombreTrimestre);

        // Fechas de actividades
        panelForm.add(new JLabel("Fecha inicio actividades:"));
        txtFechaIni = new JTextField();
        panelForm.add(txtFechaIni);

        panelForm.add(new JLabel("Fecha fin actividades:"));
        txtFechaFin = new JTextField();
        panelForm.add(txtFechaFin);

        // Matrícula personal Universidad
        panelForm.add(new JLabel("Inicio matrícula personal Uni:"));
        txtIniMatUni = new JTextField();
        panelForm.add(txtIniMatUni);

        panelForm.add(new JLabel("Fin matrícula personal Uni:"));
        txtFinMatUni = new JTextField();
        panelForm.add(txtFinMatUni);

        // Matrícula familiares
        panelForm.add(new JLabel("Inicio matrícula familiares:"));
        txtIniMatFam = new JTextField();
        panelForm.add(txtIniMatFam);

        panelForm.add(new JLabel("Fin matrícula familiares:"));
        txtFinMatFam = new JTextField();
        panelForm.add(txtFinMatFam);

        // Matrícula público general
        panelForm.add(new JLabel("Inicio matrícula público general:"));
        txtIniMatPub = new JTextField();
        panelForm.add(txtIniMatPub);

        panelForm.add(new JLabel("Fin matrícula público general:"));
        txtFinMatPub = new JTextField();
        panelForm.add(txtFinMatPub);

        // === TABLA ===
        String[] datos = new String[]{"ID", "Nombre", "Inicio", "Fin", "Estado", "Actividad"};
        int columnas = 0;
        DefaultTableModel modeloNoEditable = new DefaultTableModel(datos, columnas) {
			private static final long serialVersionUID = 1L;

			@Override
            public boolean isCellEditable(int row, int column) {
                return false; // Ninguna celda editable
            }
        };
        modeloTabla = modeloNoEditable;
        tablaTrimestres = new JTable(modeloTabla);
        tablaTrimestres.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollTabla = new JScrollPane(tablaTrimestres);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Trimestres existentes"));

        // === PANEL CENTRAL (formulario + tabla) ===
        JPanel panelCentral = new JPanel();
        panelCentral.setLayout(new BorderLayout(10, 10));
        panelCentral.add(panelForm, BorderLayout.NORTH);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);

        // === PANEL BOTONES (ABAJO) ===
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnGuardar = new JButton("Guardar trimestre");

        JButton btnNuevo = new JButton("Nuevo trimestre");
        JButton btnAbrirPlazo = new JButton("Abrir plazo libre");

        panelBotones.add(btnGuardar);

        panelBotones.add(btnNuevo);
        panelBotones.add(btnAbrirPlazo);
        add(panelBotones, BorderLayout.SOUTH);

        // === ACCIONES ===
        btnGuardar.addActionListener(e -> guardarTrimestre());

        btnNuevo.addActionListener(e -> limpiarFormulario());
        btnAbrirPlazo.addActionListener(e -> abrirPlazoLibre());

        cargarTrimestresEnTabla();
    }




    private void guardarTrimestre() {
        try {
            String nombre = txtNombreTrimestre.getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Debe ingresar un nombre para el trimestre.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            LocalDate fechaIni = LocalDate.parse(txtFechaIni.getText().trim());
            LocalDate fechaFin = LocalDate.parse(txtFechaFin.getText().trim());
            LocalDate iniMatUni = LocalDate.parse(txtIniMatUni.getText().trim());
            LocalDate finMatUni = LocalDate.parse(txtFinMatUni.getText().trim());
            LocalDate iniMatFam = LocalDate.parse(txtIniMatFam.getText().trim());
            LocalDate finMatFam = LocalDate.parse(txtFinMatFam.getText().trim());
            LocalDate iniMatPub = LocalDate.parse(txtIniMatPub.getText().trim());
            LocalDate finMatPub = LocalDate.parse(txtFinMatPub.getText().trim());

            if (!validarFechasTrimestre(fechaIni, fechaFin,
                    iniMatUni, finMatUni,
                    iniMatFam, finMatFam,
                    iniMatPub, finMatPub)) {
                return;
            }

            dao.insertarTrimestre(nombre, fechaIni, fechaFin,
                    iniMatUni, finMatUni,
                    iniMatFam, finMatFam,
                    iniMatPub, finMatPub,
                    "activo");

            JOptionPane.showMessageDialog(this,
                    "Trimestre '" + nombre + "' guardado correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);

            cargarTrimestresEnTabla();

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Formato de fecha incorrecto. Use el formato YYYY-MM-DD (ejemplo: 2025-01-15).",
                    "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }



    /**
     * Valida que las fechas del trimestre sean coherentes:
     * - El trimestre tiene inicio < fin
     * - Todas las matrículas terminan antes del inicio de actividades
     * - Los plazos de matrícula son consecutivos y en orden
     */
    private boolean validarFechasTrimestre(LocalDate fechaIni, LocalDate fechaFin,
                                           LocalDate iniMatUni, LocalDate finMatUni,
                                           LocalDate iniMatFam, LocalDate finMatFam,
                                           LocalDate iniMatPub, LocalDate finMatPub) {

        // Comprobar que el trimestre tenga fechas válidas
        if (!fechaIni.isBefore(fechaFin)) {
            JOptionPane.showMessageDialog(this,
                    "La fecha de inicio del trimestre debe ser anterior a la fecha de fin.",
                    "Error de fechas", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Comprobar que todas las matrículas terminan antes del inicio del trimestre
        if (!finMatPub.isBefore(fechaIni)) {
            JOptionPane.showMessageDialog(this,
                    "Las matrículas deben finalizar antes del inicio de actividades (" + fechaIni + ").",
                    "Error de fechas", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validar orden y continuidad entre los plazos
        if (!(iniMatUni.isBefore(finMatUni) &&
              finMatUni.plusDays(1).isEqual(iniMatFam) &&
              iniMatFam.isBefore(finMatFam) &&
              finMatFam.plusDays(1).isEqual(iniMatPub) &&
              iniMatPub.isBefore(finMatPub))) {

            JOptionPane.showMessageDialog(this,
                    "Las fechas de matrícula deben ser consecutivas y en orden:\n" +
                    "Universitarios → Familiares → Público general\n" +
                    "Ejemplo: finMatUni + 1 día = iniMatFam, finMatFam + 1 día = iniMatPub",
                    "Error de fechas", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true; // Todas las validaciones superadas
    }

    
    private void abrirPlazoLibre() {
    	//Hacer que se muestre si el plazo esta libre o no
    	int selectedRow = tablaTrimestres.getSelectedRow();
    	if (selectedRow != -1) {
    	    int idTrimestre = (int) modeloTabla.getValueAt(selectedRow, 0); // columna 0 = idTrimestre
    	    Object actividadObj = modeloTabla.getValueAt(selectedRow, 5);   // columna 4 = idActividad o "Sin actividades"
    	    
    	    if (actividadObj instanceof Integer) {
    	        int idActividad = (int) actividadObj;
    	        
    	        boolean libre = adao.hayPlazas(idActividad); // ahora pasamos el id del Trimestre
    	        if (libre) {
    	            adao.abrirPlazoLibreActividad(idActividad); // método nuevo
    	            cargarTrimestresEnTabla();
    	            JOptionPane.showMessageDialog(this, "Plazo libre abierto para la actividad " + idActividad + " del trimestre " + idTrimestre, "Éxito",
    	                    JOptionPane.INFORMATION_MESSAGE);
    	        } else {
    	            JOptionPane.showMessageDialog(this, "No hay hueco para esa actividad.", "Error",
    	                    JOptionPane.ERROR_MESSAGE);
    	        }
    	    } else {
    	        JOptionPane.showMessageDialog(this, "El trimestre seleccionado no tiene actividades válidas.", "Error",
    	                JOptionPane.ERROR_MESSAGE);
    	    }
    	} else {
    	    JOptionPane.showMessageDialog(this, "No se ha seleccionado ninguna fila.", "Error",
    	            JOptionPane.ERROR_MESSAGE);
    	}
    }
    private void cargarTrimestresEnTabla() {
        modeloTabla.setRowCount(0);

        for (TrimestreDTO t : dao.getAllTrimestres()) {
            ArrayList<Integer> actividades = adao.getActividadesPorTrimestre(t.getId());

            if (actividades.isEmpty()) {
                // Si el trimestre no tiene actividades
                modeloTabla.addRow(new Object[]{
                    t.getId(),
                    t.getNombre(),                 
                    t.getFechaIni(),
                    t.getFechaFin(),
                    "inactivo",
                    "Sin actividades"
                });
            } else {
                // Si tiene actividades
                for (Integer idActividad : actividades) {
                    modeloTabla.addRow(new Object[]{
                        t.getId(),
                        t.getNombre(),             
                        t.getFechaIni(),
                        t.getFechaFin(),
                        adao.getEstadoActividad(idActividad),
                        idActividad
                    });
                }
            }
        }
    }

    
    private void limpiarFormulario() {
        txtFechaIni.setText("");
        txtFechaFin.setText("");
        txtIniMatUni.setText("");
        txtFinMatUni.setText("");
        txtIniMatFam.setText("");
        txtFinMatFam.setText("");
        txtIniMatPub.setText("");
        txtFinMatPub.setText("");
        //trimestreSeleccionado = -1;
        JOptionPane.showMessageDialog(this, "Formulario limpio. Listo para crear un nuevo trimestre.");
    }

}
