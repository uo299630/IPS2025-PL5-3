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
    //private int trimestreSeleccionado = -1;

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
        JPanel panelForm = new JPanel(new GridLayout(8, 2, 10, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Datos del trimestre"));

        panelForm.add(new JLabel("Fecha inicio actividades:"));
        txtFechaIni = new JTextField();
        panelForm.add(txtFechaIni);

        panelForm.add(new JLabel("Fecha fin actividades:"));
        txtFechaFin = new JTextField();
        panelForm.add(txtFechaFin);

        panelForm.add(new JLabel("Inicio matrícula personal Uni:"));
        txtIniMatUni = new JTextField();
        panelForm.add(txtIniMatUni);

        panelForm.add(new JLabel("Fin matrícula personal Uni:"));
        txtFinMatUni = new JTextField();
        panelForm.add(txtFinMatUni);

        panelForm.add(new JLabel("Inicio matrícula familiares:"));
        txtIniMatFam = new JTextField();
        panelForm.add(txtIniMatFam);

        panelForm.add(new JLabel("Fin matrícula familiares:"));
        txtFinMatFam = new JTextField();
        panelForm.add(txtFinMatFam);

        panelForm.add(new JLabel("Inicio matrícula público general:"));
        txtIniMatPub = new JTextField();
        panelForm.add(txtIniMatPub);

        panelForm.add(new JLabel("Fin matrícula público general:"));
        txtFinMatPub = new JTextField();
        panelForm.add(txtFinMatPub);

        // === TABLA ===
        String[] datos = new String[]{"ID", "Inicio", "Fin", "Estado", "Actividad"};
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
        


//        tablaTrimestres.addMouseListener(new MouseAdapter() {
//            public void mouseClicked(MouseEvent e) {
//                int fila = tablaTrimestres.getSelectedRow();
//                if (fila != -1) {
//                    trimestreSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
//                    cargarTrimestreEnFormulario(trimestreSeleccionado);
//                }
//            }
//        });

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
//        JButton btnActualizar = new JButton("Actualizar trimestre");
        JButton btnNuevo = new JButton("Nuevo trimestre");
        JButton btnAbrirPlazo = new JButton("Abrir plazo libre");

        panelBotones.add(btnGuardar);
//        panelBotones.add(btnActualizar);
        panelBotones.add(btnNuevo);
        panelBotones.add(btnAbrirPlazo);
        add(panelBotones, BorderLayout.SOUTH);

        // === ACCIONES ===
        btnGuardar.addActionListener(e -> guardarTrimestre());
//        btnActualizar.addActionListener(e -> actualizarTrimestre());
        btnNuevo.addActionListener(e -> limpiarFormulario());
        btnAbrirPlazo.addActionListener(e -> abrirPlazoLibre());

        cargarTrimestresEnTabla();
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
            	cargarTrimestresEnTabla();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto. Use YYYY-MM-DD.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirPlazoLibre() {
    	//Hacer que se muestre si el plazo esta libre o no
    	int selectedRow = tablaTrimestres.getSelectedRow();
    	if (selectedRow != -1) {
    	    int idTrimestre = (int) modeloTabla.getValueAt(selectedRow, 0); // columna 0 = idTrimestre
    	    Object actividadObj = modeloTabla.getValueAt(selectedRow, 4);   // columna 4 = idActividad o "Sin actividades"
    	    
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
                modeloTabla.addRow(new Object[]{
                    t.getId(), t.getFechaIni(), t.getFechaFin(), t.getEstado(), "Sin actividades"
                });
            } else {
                for (Integer idActividad : actividades) {
                    modeloTabla.addRow(new Object[]{
                        t.getId(), t.getFechaIni(), t.getFechaFin(), adao.getEstadoActividad(idActividad), idActividad
                    });
                }
            }
        }
    }

//    private void cargarTrimestreEnFormulario(int id) {
//        for (TrimestreDTO t : dao.getAllTrimestres()) {
//            if (t.getId() == id) {
//                txtFechaIni.setText(t.getFechaIni() != null ? t.getFechaIni().toString() : "");
//                txtFechaFin.setText(t.getFechaFin() != null ? t.getFechaFin().toString() : "");
//                txtIniMatUni.setText(t.getIniMatUni() != null ? t.getIniMatUni().toString() : "");
//                txtFinMatUni.setText(t.getFinMatUni() != null ? t.getFinMatUni().toString() : "");
//                txtIniMatFam.setText(t.getIniMatFam() != null ? t.getIniMatFam().toString() : "");
//                txtFinMatFam.setText(t.getFinMatFam() != null ? t.getFinMatFam().toString() : "");
//                txtIniMatPub.setText(t.getIniMatPub() != null ? t.getIniMatPub().toString() : "");
//                txtFinMatPub.setText(t.getFinMatPub() != null ? t.getFinMatPub().toString() : "");
//                break;
//            }
//        }
//    }

//    private void actualizarTrimestre() {
//        if (trimestreSeleccionado == -1) {
//            JOptionPane.showMessageDialog(this, "Seleccione un trimestre primero.");
//            return;
//        }
//        try {
//            TrimestreDTO t = new TrimestreDTO();
//            t.setId(trimestreSeleccionado);
//            t.setFechaIni(LocalDate.parse(txtFechaIni.getText().trim()));
//            t.setFechaFin(LocalDate.parse(txtFechaFin.getText().trim()));
//            t.setIniMatUni(LocalDate.parse(txtIniMatUni.getText().trim()));
//            t.setFinMatUni(LocalDate.parse(txtFinMatUni.getText().trim()));
//            t.setIniMatFam(LocalDate.parse(txtIniMatFam.getText().trim()));
//            t.setFinMatFam(LocalDate.parse(txtFinMatFam.getText().trim()));
//            t.setIniMatPub(LocalDate.parse(txtIniMatPub.getText().trim()));
//            t.setFinMatPub(LocalDate.parse(txtFinMatPub.getText().trim()));
//            
//            //Mirar como hacer para que consiga el estado actual
//            t.setEstado(dao.getEstado(trimestreSeleccionado));
//
//            dao.updateTrimestre(t);
//            JOptionPane.showMessageDialog(this, "Trimestre actualizado correctamente.");
//            cargarTrimestresEnTabla();
//        } catch (Exception ex) {
//            JOptionPane.showMessageDialog(this, "Error al actualizar trimestre: " + ex.getMessage());
//        }
//    }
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
