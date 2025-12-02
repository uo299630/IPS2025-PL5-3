package giis.demo.tkrun.view.administrador;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
import giis.demo.tkrun.service.CorreoService; // <--- Importante (Tu rama)
import giis.demo.tkrun.service.SolicitanteDao;

public class VentanaNotificacionActividades extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    private JComboBox<String> comboActividades;

    private JTable tablaSolicitantes;
    private DefaultTableModel modeloTabla;

    private JCheckBox chkSoloNoAvisados;

    private JButton btnAvisarSeleccion;
    private JButton btnVolver;
    private JButton btMandarCorreo; // <--- Tu botón

    // DAOs
    private AvisoDao avisoDao = new AvisoDao();
    private SolicitanteDao solicitanteDao = new SolicitanteDao();
    private CorreoService cs = new CorreoService(); // <--- Tu servicio

    /**
     * Launch the application.
     */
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

	modeloTabla = new DefaultTableModel(new Object[][] {},
	    new String[] { "Nombre", "Teléfono", "Estado", "idAviso" }) {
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

	btnAvisarSeleccion = new JButton("Avisar selección");
	btnAvisarSeleccion.setBounds(20, 600, 160, 40);
	contentPane.add(btnAvisarSeleccion);

	// Añadimos tu botón de correo
	contentPane.add(getBtMandarCorreo());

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

	// Lógica inteligente de tu rama HEAD: Si hay items, selecciona el
	// primero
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
	btnAvisarSeleccion.addActionListener(e -> avisarSeleccion()); // Avisar
								      // manual
	btnVolver.addActionListener(e -> dispose());
    }

    // --- FUNCIONALIDADES ---

    private void avisarSeleccion() {
	int fila = tablaSolicitantes.getSelectedRow();
	if (fila == -1) {
	    JOptionPane.showMessageDialog(this, "Seleccione un solicitante.",
		"Aviso", JOptionPane.WARNING_MESSAGE);
	    return;
	}

	// Nombre que ya está en la tabla (columna 0)
	String nombreSolicitante = (String) modeloTabla.getValueAt(fila, 0);

	int idAviso = (int) modeloTabla.getValueAt(fila, 3);
	AvisoDto av = buscarAvisoPorId(idAviso);

	if (av == null) {
	    return;
	}

	// Comprobar si hay teléfono útil
	String tel = av.telefono;
	boolean sinTelefono = (tel == null || tel.isBlank()
	    || tel.equalsIgnoreCase("(sin teléfono)"));

	if (sinTelefono) {
	    // Caso sin número asociado
	    JOptionPane.showMessageDialog(this,
		"No se puede avisar por teléfono a: " + nombreSolicitante
		    + " porque no tiene número asociado.\n"
		    + "Por favor, avise por correo u otro medio.\n\n"
		    + av.mensaje,
		"No se puede avisar por teléfono", JOptionPane.WARNING_MESSAGE);
	    // Aquí no se marca como notificado, porque realmente no se ha
	    // avisado
	    return;
	} else {
	    // Caso con teléfono: aviso manual normal
	    JOptionPane.showMessageDialog(this,
		"Avisando manualmente a: " + nombreSolicitante + " (" + tel
		    + ")\n\n" + av.mensaje,
		"Aviso enviado", JOptionPane.INFORMATION_MESSAGE);

	    avisoDao.marcarNotificado(idAviso);
	    cargarSolicitantes();
	    cargarActividadesConAvisos();
	}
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

    private int obtenerIdActividad() {
	String seleccion = comboActividades.getSelectedItem()
					   .toString();
	return Integer.parseInt(seleccion.split(" - ")[0]);
    }

    private void actualizarEstadoBotones() {
	boolean hayFilas = tablaSolicitantes.getRowCount() > 0;
	btnAvisarSeleccion.setEnabled(hayFilas);
	if (btMandarCorreo != null) {
	    btMandarCorreo.setEnabled(hayFilas);
	}
    }

    private JButton getBtMandarCorreo() {
	if (btMandarCorreo == null) {
	    btMandarCorreo = new JButton("Mandar Correo");
	    btMandarCorreo.addActionListener(new ActionListener() {
		@Override
		public void actionPerformed(ActionEvent e) {
		    mandarCorreoSolicitante();
		}
	    });
	    btMandarCorreo.setBounds(200, 600, 160, 40); // Posición ajustada
	}
	return btMandarCorreo;
    }

    protected void mandarCorreoSolicitante() {
	int fila = tablaSolicitantes.getSelectedRow();
	if (fila == -1) {
	    JOptionPane.showMessageDialog(this,
		"Por favor, seleccione un solicitante de la lista.",
		"Sin selección", JOptionPane.WARNING_MESSAGE);
	    return;
	}

	// Obtener el DTO del Aviso
	int idAviso = (int) modeloTabla.getValueAt(fila, 3);
	AvisoDto aviso = buscarAvisoPorId(idAviso);

	if (aviso == null) {
	    JOptionPane.showMessageDialog(this,
		"Error al recuperar los datos del aviso.", "Error",
		JOptionPane.ERROR_MESSAGE);
	    return;
	}

	// Lógica de decisión según el TIPO DE AVISO
	try {
	    if ("CANCELACION_DIA".equals(aviso.tipoAviso)) {
		// Caso Cancelación
		cs.mandarCorreoCancelacionDia(aviso.dniSolicitante,
		    aviso.idActividad, aviso.fechaAfectada);
	    } else {
		// Caso Modificación u otro
		cs.mandarCorreoModificacion(aviso.dniSolicitante,
		    aviso.idActividad, aviso.mensaje);
	    }

	    // Actualizar estado
	    avisoDao.marcarNotificado(idAviso);

	    JOptionPane.showMessageDialog(this, "Correo enviado correctamente.",
		"Éxito", JOptionPane.INFORMATION_MESSAGE);

	    cargarSolicitantes();
	    cargarActividadesConAvisos();

	} catch (Exception e) {
	    e.printStackTrace();
	    JOptionPane.showMessageDialog(this,
		"Error enviando el correo: " + e.getMessage(), "Error",
		JOptionPane.ERROR_MESSAGE);
	}

	// Debug
	cs.mostrarCorreos();
    }
}