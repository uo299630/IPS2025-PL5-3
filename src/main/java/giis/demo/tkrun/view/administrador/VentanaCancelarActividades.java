package giis.demo.tkrun.view.administrador;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MatriculaDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.AvisoDao;
import giis.demo.tkrun.service.MatriculaDao;

public class VentanaCancelarActividades extends JFrame {
    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private JLabel lbTitulo;
    private JScrollPane sPActividades;
    private DefaultListModel<String> model;
    private JList<String> listaActividades;
    private List<ActividadDto> actividades;
    private ActividadDao aDao = new ActividadDao();
    private MatriculaDao mDao = new MatriculaDao();
    private AvisoDao avisoDao = new AvisoDao();

    /**
     * Create the frame.
     */
    public VentanaCancelarActividades() {
	setTitle("Cancelación de actividades");
	setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
	setBounds(100, 100, 600, 433);
	contentPane = new JPanel();
	contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
	setLocationRelativeTo(null);

	setContentPane(contentPane);
	contentPane.setLayout(new BorderLayout(0, 0));
	contentPane.add(getLbTitulo(), BorderLayout.NORTH);
	contentPane.add(getSPActividades(), BorderLayout.CENTER);

	cargarActividades(); // Método que carga las actividades
    }

    private JLabel getLbTitulo() {
	if (lbTitulo == null) {
	    lbTitulo = new JLabel("Actividades con posibilidad de cancelación");
	    lbTitulo.setHorizontalAlignment(SwingConstants.CENTER);
	    lbTitulo.setFont(new Font("Tahoma", Font.PLAIN, 20));
	}
	return lbTitulo;
    }

    private JScrollPane getSPActividades() {
	if (sPActividades == null) {
	    sPActividades = new JScrollPane(getListaActividades());
	    sPActividades.setViewportView(getListaActividades());
	}
	return sPActividades;
    }

    private JList<String> getListaActividades() {
	if (listaActividades == null) {
	    model = new DefaultListModel<>();
	    listaActividades = new JList<>(model);
	    listaActividades.setCellRenderer(new CustomListCellRenderer());
	    listaActividades.addMouseListener(new MouseAdapter() {
		@Override
		public void mouseClicked(MouseEvent e) {
		    if (e.getClickCount() == 2) {
			int index = listaActividades.getSelectedIndex();
			if (index >= 0) {
			    mostrarMatriculados(index);
			}
		    }
		}
	    });
	    listaActividades.setFont(new Font("Tahoma", Font.PLAIN, 16));
	}
	return listaActividades;
    }

    // Este método es utilizado para cargar las actividades cancelables en la
    // lista
    public void cargarActividades() {
	model.clear();
	actividades = aDao.getActividadesCancelables();
	for (ActividadDto a : actividades) {
	    int matriculados = mDao.contarActivasPorActividad(
		a.getIdActividad());
	    model.addElement(a.getNombre() + " - " + a.getIdActividad()
		+ ". Plazas mínimas -> " + a.getPlazasMin() + " ("
		+ matriculados + " matriculados)");
	}
    }

    private void mostrarMatriculados(int index) {
	ActividadDto a = actividades.get(index);
	List<MatriculaDto> matriculados = mDao.listarPorActividadActivas(
	    a.getIdActividad());

	StringBuilder sb = new StringBuilder(
	    "Matriculados en " + a.getNombre() + ":\n\n");
	if (matriculados.isEmpty()) {
	    sb.append("No hay matriculados.\n");
	} else {
	    for (MatriculaDto m : matriculados) {
		sb.append("DNI: ")
		  .append(m.getDniSolicitante())
		  .append(" - Importe: ")
		  .append(m.getPrecio())
		  .append(" €\n");
	    }
	}

	int opcion = JOptionPane.showConfirmDialog(this,
	    sb + "\n¿Desea cancelar esta actividad y devolver los importes?",
	    "Confirmar cancelación", JOptionPane.YES_NO_OPTION);

	if (opcion == JOptionPane.YES_OPTION) {
	    aDao.cancelarActividad(a.getIdActividad());

	    // Nuevo, para gestionar avisos
	    for (MatriculaDto matricula : matriculados) {
		// Crear el aviso para el matriculado
		String mensaje = "La actividad '" + a.getNombre()
		    + "' ha sido cancelada. Se ha realizado la devolución del importe.";
		avisoDao.crearAvisoCancelacionActividad(
		    matricula.getIdMatricula(), mensaje); // Llamada al método
							  // de AvisoDao
	    }

	    JOptionPane.showMessageDialog(this,
		"La actividad '" + a.getNombre() + "' ha sido cancelada.\n"
		    + "Se han devuelto los importes a los matriculados.",
		"Actividad cancelada", JOptionPane.INFORMATION_MESSAGE);
	    cargarActividades();
	}
    }

    private class CustomListCellRenderer extends DefaultListCellRenderer {
	private static final long serialVersionUID = 1L;

	@Override
	public java.awt.Component getListCellRendererComponent(JList<?> list,
	    Object value, int index, boolean isSelected, boolean cellHasFocus) {

	    JLabel label = (JLabel) super.getListCellRendererComponent(list,
		value, index, isSelected, cellHasFocus);

	    if (actividades != null && index < actividades.size()) {
		ActividadDto actividad = actividades.get(index);
		int matriculados = mDao.contarActivasPorActividad(
		    actividad.getIdActividad());

		// Si no llega al mínimo → texto rojo
		if (matriculados < actividad.getPlazasMin()) {
		    label.setForeground(Color.RED);
		} else {
		    label.setForeground(
			isSelected ? list.getSelectionForeground()
			    : Color.BLACK);
		}
	    }

	    return label;
	}
    }
}
