package giis.demo.tkrun.view.administrador;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import giis.demo.tkrun.model.AvisoDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.AvisoDao;
import giis.demo.tkrun.service.SolicitanteDao;

public class VentanaNotificacionCancelaciones extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private JTextField txtBuscar;

    private JTable tablaSolicitantes;
    private JButton btnSimular;
    private JButton btnCerrar;

    private AvisoDao avisoDao = new AvisoDao();
    private SolicitanteDao solicitanteDao = new SolicitanteDao();

    // Mapa interno para almacenar idAviso
    private Map<Integer, Integer> mapIdAviso = new HashMap<>();
    private List<AvisoDto> avisos; // Lista de avisos completa

    // Lanzar la aplicación
    public static void main(String[] args) {
	SwingUtilities.invokeLater(() -> {
	    VentanaNotificacionCancelaciones ventana = new VentanaNotificacionCancelaciones();
	    ventana.setVisible(true);
	});
    }

    public VentanaNotificacionCancelaciones() {
	setTitle("Notificar Cancelaciones");
	setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
	setBounds(200, 200, 1022, 600); // Aumentamos el tamaño de la ventana

	contentPane = new JPanel();
	contentPane.setBorder(new EmptyBorder(12, 12, 12, 12));
	contentPane.setLayout(null);
	setContentPane(contentPane);

	colocarComponentes();
    }

    private void colocarComponentes() {
	// Título
	JLabel lblTitulo = new JLabel("Notificar cancelaciones");
	lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
	lblTitulo.setBounds(368, 11, 420, 30);
	contentPane.add(lblTitulo);

	// Buscar
	JLabel lblBuscar = new JLabel("Buscar solicitante:");
	lblBuscar.setFont(new Font("Tahoma", Font.PLAIN, 13));
	lblBuscar.setBounds(20, 95, 150, 25);
	contentPane.add(lblBuscar);

	txtBuscar = new JTextField();
	txtBuscar.setBounds(160, 95, 220, 26);
	txtBuscar.getDocument()
		 .addDocumentListener(new DocumentListener() {
		     @Override
		     public void insertUpdate(DocumentEvent e) {
			 filtrarSolicitantes();
		     }

		     @Override
		     public void removeUpdate(DocumentEvent e) {
			 filtrarSolicitantes();
		     }

		     @Override
		     public void changedUpdate(DocumentEvent e) {
			 filtrarSolicitantes();
		     }
		 });
	contentPane.add(txtBuscar);

	// Tabla con la nueva columna para el mensaje
	String[] columnas = { "Nombre", "Teléfono", "Mensaje del Aviso" }; // Nueva
									   // columna
									   // para
									   // mensaje
	DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
	    @Override
	    public boolean isCellEditable(int row, int col) {
		// Ninguna columna es editable
		return false;
	    }

	    @Override
	    public Class<?> getColumnClass(int columnIndex) {
		if (columnIndex == 1) { // "Teléfono"
		    return String.class;
		} else if (columnIndex == 2) { // "Mensaje del Aviso"
		    return String.class;
		}
		return String.class;
	    }
	};

	tablaSolicitantes = new JTable(modelo);
	tablaSolicitantes.setFont(new Font("Tahoma", Font.PLAIN, 13));
	tablaSolicitantes.setRowHeight(22);

	// Ajustar el tamaño de la columna "Mensaje del Aviso"
	tablaSolicitantes.getColumnModel()
			 .getColumn(2)
			 .setPreferredWidth(350); // Aumentar el ancho de esta
						  // columna

	JScrollPane scroll = new JScrollPane(tablaSolicitantes);
	scroll.setBounds(20, 140, 949, 300); // Aumentar el tamaño del
					     // JScrollPane
	contentPane.add(scroll);

	// Botón Simular
	btnSimular = new JButton("Simular llamada");
	btnSimular.setFont(new Font("Tahoma", Font.PLAIN, 14));
	btnSimular.setBounds(20, 487, 246, 63);
	btnSimular.addActionListener(this::simularLlamada);
	contentPane.add(btnSimular);

	// Botón Cerrar
	btnCerrar = new JButton("Cerrar");
	btnCerrar.setFont(new Font("Tahoma", Font.PLAIN, 14));
	btnCerrar.setBounds(735, 487, 234, 63);
	btnCerrar.addActionListener(e -> dispose());
	contentPane.add(btnCerrar);

	cargarSolicitantes();
    }

    private void cargarSolicitantes() {
	avisos = avisoDao.getPendientesCancelacionActividad(); // Solo obtiene
							       // avisos de
							       // cancelación

	DefaultTableModel model = (DefaultTableModel) tablaSolicitantes.getModel();
	model.setRowCount(0); // Limpiar la tabla
	mapIdAviso.clear(); // Limpiar el mapa de idAviso

	for (AvisoDto aviso : avisos) {
	    // Solo mostramos solicitantes que no han sido avisados
	    if (!aviso.notificado) {
		SolicitanteDto solicitante = solicitanteDao.findByDni(
		    aviso.dniSolicitante);
		String nombre = solicitante != null
		    ? solicitante.getNombre() + " " + solicitante.getApellido()
		    : "Desconocido"; // Agregado el caso por defecto
		// Solo se añaden Nombre, Teléfono y Mensaje del Aviso, y
		// guardamos el idAviso
		model.addRow(
		    new Object[] { nombre, aviso.telefono, aviso.mensaje });
		// Almacenamos el idAviso en el mapa con la fila correspondiente
		mapIdAviso.put(model.getRowCount() - 1, aviso.idAviso);
	    }
	}
    }

    private void filtrarSolicitantes() {
	String searchTerm = txtBuscar.getText()
				     .toLowerCase();

	DefaultTableModel model = (DefaultTableModel) tablaSolicitantes.getModel();
	model.setRowCount(0); // Limpiar la tabla

	for (AvisoDto aviso : avisos) {
	    // Solo mostramos solicitantes que no han sido avisados
	    if (!aviso.notificado) {
		SolicitanteDto solicitante = solicitanteDao.findByDni(
		    aviso.dniSolicitante);
		String nombre = solicitante != null
		    ? solicitante.getNombre() + " " + solicitante.getApellido()
		    : "Desconocido"; // Agregado el caso por defecto

		// Verificamos si el nombre contiene el texto de búsqueda
		if (nombre.toLowerCase()
			  .contains(searchTerm)) {
		    // Solo se añaden Nombre, Teléfono y Mensaje del Aviso, y
		    // guardamos el idAviso
		    model.addRow(
			new Object[] { nombre, aviso.telefono, aviso.mensaje });
		    // Almacenamos el idAviso en el mapa con la fila
		    // correspondiente
		    mapIdAviso.put(model.getRowCount() - 1, aviso.idAviso);
		}
	    }
	}
    }

    private void simularLlamada(ActionEvent e) {
	DefaultTableModel model = (DefaultTableModel) tablaSolicitantes.getModel();
	int filaSeleccionada = tablaSolicitantes.getSelectedRow(); // Obtener la
								   // fila
								   // seleccionada

	if (filaSeleccionada == -1) {
	    JOptionPane.showMessageDialog(this,
		"Seleccione un solicitante para simular la llamada.", "Aviso",
		JOptionPane.WARNING_MESSAGE);
	    return;
	}

	// Obtener el teléfono del solicitante
	String telefono = (String) model.getValueAt(filaSeleccionada, 1); // Teléfono

	// Verificar si el solicitante tiene teléfono
	if (telefono == null || telefono.equals("(sin teléfono)")) {
	    JOptionPane.showMessageDialog(this,
		"El solicitante no tiene número de teléfono para llamar.",
		"Aviso", JOptionPane.WARNING_MESSAGE);
	    return;
	}

	// Obtener el idAviso desde el mapa interno
	int idAviso = mapIdAviso.get(filaSeleccionada); // Usamos el mapa para
							// obtener el idAviso

	// Mostrar un JOptionPane para confirmar si se acepta la llamada
	int respuesta = JOptionPane.showConfirmDialog(this,
	    "¿Aceptó la llamada el numero: " + telefono + "?",
	    "Confirmar llamada", JOptionPane.YES_NO_OPTION);

	if (respuesta == JOptionPane.YES_OPTION) {
	    // Marcar como notificado
	    avisoDao.marcarNotificado(idAviso); // Utilizar idAviso aquí
	    JOptionPane.showMessageDialog(this, "Aviso enviado.", "Aviso",
		JOptionPane.INFORMATION_MESSAGE);
	}

	cargarSolicitantes(); // Recargar la lista después de simular la llamada
    }
}
