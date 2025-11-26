package giis.demo.tkrun.view.administrador;

import java.awt.EventQueue;
import java.awt.Font;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.AvisoDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.AvisoDao;
import giis.demo.tkrun.service.SolicitanteDao;

public class VentanaNotificacionActividades extends JFrame {

    /** * Launch the application. */
    public static void main(String[] args) {
	EventQueue.invokeLater(new Runnable() {
	    @Override
	    public void run() {
		try {
		    VentanaNotificacionActividades frame = new VentanaNotificacionActividades();
		    frame.setVisible(true);
		} catch (Exception e) {
		    e.printStackTrace();
		}
	    }
	});
    }

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    private JComboBox<String> comboActividades;

    private JTable tablaSolicitantes;
    private DefaultTableModel modeloTabla;

    private JCheckBox chkSoloNoAvisados;

    private JButton btnAvisarTodos;
    private JButton btnAvisarSeleccion;
    private JButton btnVolver;

    // DAOs
    private AvisoDao avisoDao = new AvisoDao();
    private SolicitanteDao solicitanteDao = new SolicitanteDao();

    public VentanaNotificacionActividades() {

	setTitle("Notificaciones de cambios en actividades");
	setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
	setBounds(100, 100, 650, 750);

	contentPane = new JPanel();
	contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
	setContentPane(contentPane);
	contentPane.setLayout(null);

	JLabel lblTitulo = new JLabel(
	    "Notificaciones de cambios en actividades");
	lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
	lblTitulo.setBounds(80, 10, 450, 30);
	contentPane.add(lblTitulo);

	JLabel lblActividad = new JLabel("Actividad con cambios:");
	lblActividad.setBounds(20, 60, 200, 25);
	contentPane.add(lblActividad);

	comboActividades = new JComboBox<String>();
	comboActividades.setBounds(20, 85, 580, 30);
	contentPane.add(comboActividades);

	JLabel lblSolicitantes = new JLabel("Solicitantes afectados:");
	lblSolicitantes.setBounds(20, 170, 200, 25);
	contentPane.add(lblSolicitantes);

	modeloTabla = new DefaultTableModel(
		    new Object[][] {},
		    new String[] { "Nombre", "Teléfono", "Estado", "idAviso" }
		) {
		    private static final long serialVersionUID = 1L;

		    @Override
		    public boolean isCellEditable(int row, int column) {
		        return false;
		    }
		};

	tablaSolicitantes = new JTable(modeloTabla);
	tablaSolicitantes.setRowHeight(22);

	// Ocultar columna idAviso
	tablaSolicitantes.getColumnModel()
			 .getColumn(3)
			 .setMinWidth(0);
	tablaSolicitantes.getColumnModel()
			 .getColumn(3)
			 .setMaxWidth(0);
	tablaSolicitantes.getColumnModel()
			 .getColumn(3)
			 .setWidth(0);

	JScrollPane scrollTabla = new JScrollPane(tablaSolicitantes);
	scrollTabla.setBounds(20, 200, 580, 350);
	contentPane.add(scrollTabla);

	chkSoloNoAvisados = new JCheckBox("Mostrar solo no avisados");
	chkSoloNoAvisados.setBounds(20, 560, 250, 25);
	contentPane.add(chkSoloNoAvisados);

	btnAvisarTodos = new JButton("Avisar a todos");
	btnAvisarTodos.setBounds(20, 600, 160, 40);
	contentPane.add(btnAvisarTodos);

	btnAvisarSeleccion = new JButton("Avisar selección");
	btnAvisarSeleccion.setBounds(200, 600, 160, 40);
	contentPane.add(btnAvisarSeleccion);

	btnVolver = new JButton("Volver");
	btnVolver.setBounds(470, 600, 130, 40);
	contentPane.add(btnVolver);

	// Inicio funcionalidad
	cargarActividadesConAvisos();
	listeners();
    }

    // CARGAR ACTIVIDADES CON AVISOS PENDIENTES

    private void cargarActividadesConAvisos() {

	comboActividades.removeAllItems();

	List<ActividadDto> actividades = avisoDao.getActividadesConAvisoPendiente();

	for (ActividadDto a : actividades) {
	    comboActividades.addItem(
		a.getIdActividad() + " - " + a.getNombre());
	}

	if (comboActividades.getItemCount() > 0) {
	    comboActividades.setSelectedIndex(0);
	    cargarSolicitantes();
	} else {
	    modeloTabla.setRowCount(0);
	    actualizarEstadoBotones();
	}
    }

    private void cargarSolicitantes() {

	modeloTabla.setRowCount(0);

	if (comboActividades.getSelectedItem() == null) {
	    actualizarEstadoBotones();
	    return;
	}

	int idActividad = obtenerIdActividad();

	List<AvisoDto> avisos = avisoDao.getPendientesByActividad(idActividad);

	for (AvisoDto av : avisos) {

	    // SI EL CHECKBOX ESTÁ ACTIVO → SOLO MOSTRAR NO NOTIFICADOS
	    if (chkSoloNoAvisados.isSelected() && av.notificado) {
		continue;
	    }

	    SolicitanteDto s = solicitanteDao.findByDni(av.dniSolicitante);

	    if (s != null) {
		modeloTabla.addRow(new Object[] {
		    s.getNombre() + " " + s.getApellido(), av.telefono,
		    av.notificado ? "Notificado" : "Pendiente", av.idAviso });
	    }
	}

	actualizarEstadoBotones();
    }

    private void listeners() {

	comboActividades.addActionListener(e -> cargarSolicitantes());

	chkSoloNoAvisados.addActionListener(e -> cargarSolicitantes());

	btnAvisarSeleccion.addActionListener(e -> avisarSeleccion());

	btnAvisarTodos.addActionListener(e -> avisarTodos());

	btnVolver.addActionListener(e -> dispose());
    }

    private void avisarSeleccion() {

	int fila = tablaSolicitantes.getSelectedRow();
	if (fila == -1) {
	    JOptionPane.showMessageDialog(this, "Seleccione un solicitante.",
		"Aviso", JOptionPane.WARNING_MESSAGE);
	    return;
	}

	int idAviso = (int) modeloTabla.getValueAt(fila, 3);
	AvisoDto av = buscarAvisoPorId(idAviso);

	if (av == null) {
	    return;
	}

	JOptionPane.showMessageDialog(this,
	    "Avisando a: " + av.telefono + "\n\n" + av.mensaje, "Aviso enviado",
	    JOptionPane.INFORMATION_MESSAGE);

	avisoDao.marcarNotificado(idAviso);
	cargarSolicitantes();
	cargarActividadesConAvisos();
    }

    private void avisarTodos() {

	int idActividad = obtenerIdActividad();
	List<AvisoDto> avisos = avisoDao.getPendientesByActividad(idActividad);

	for (AvisoDto av : avisos) {
	    JOptionPane.showMessageDialog(this,
		"Avisando a: " + av.telefono + "\n\n" + av.mensaje,
		"Aviso enviado", JOptionPane.INFORMATION_MESSAGE);

	    avisoDao.marcarNotificado(av.idAviso);
	}

	cargarSolicitantes();
	cargarActividadesConAvisos();
    }

    private AvisoDto buscarAvisoPorId(int idAviso) {

	int idActividad = obtenerIdActividad();
	List<AvisoDto> avisos = avisoDao.getPendientesByActividad(idActividad);

	for (AvisoDto av : avisos) {
	    if (av.idAviso == idAviso) {
		return av;
	    }
	}

	return null;
    }

    // OBTENER ID DE ACTIVIDAD SELECCIONADA

    private int obtenerIdActividad() {

	String seleccion = comboActividades.getSelectedItem()
					   .toString();
	return Integer.parseInt(seleccion.split(" - ")[0]);
    }

    // HABILITAR / DESHABILITAR BOTONES

    private void actualizarEstadoBotones() {

	boolean hayFilas = tablaSolicitantes.getRowCount() > 0;

	btnAvisarTodos.setEnabled(hayFilas);
	btnAvisarSeleccion.setEnabled(hayFilas);
    }
}
