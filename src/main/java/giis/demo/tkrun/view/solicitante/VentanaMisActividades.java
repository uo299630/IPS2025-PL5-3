package giis.demo.tkrun.view.solicitante;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import giis.demo.tkrun.model.ActividadDisplayDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.AsistenciaDao;
import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.util.List;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

public class VentanaMisActividades extends JFrame {
	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane;
	private SolicitanteDto sD;
	private ActividadDao aD = new ActividadDao();
	private AsistenciaDao asistenciaDao = new AsistenciaDao();
	private JLabel lbTitulo;
	private JPanel panelListado;
	private JScrollPane sPTabla;
	private JTable tablaActividades;
	DefaultTableModel model;
	private JLabel lbAyuda;

	/**
	 * Create the frame.
	 */
	public VentanaMisActividades(SolicitanteDto sD) {
		this.sD = sD;
		setTitle("Historial de actividades de " + sD.getNombre());
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 944, 539);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setLocationRelativeTo(null);

		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(0, 0));
		contentPane.add(getLbTitulo(), BorderLayout.NORTH);
		contentPane.add(getPanelListado(), BorderLayout.CENTER);
		contentPane.add(getLbAyuda(), BorderLayout.SOUTH);
	}

	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Actividades");
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
			lbTitulo.setHorizontalAlignment(SwingConstants.CENTER);
			getContentPane().add(lbTitulo, BorderLayout.NORTH);
		}
		return lbTitulo;
	}
	private JPanel getPanelListado() {
		if (panelListado == null) {
			panelListado = new JPanel();
			panelListado.setLayout(new BorderLayout(0, 0));
			getContentPane().add(panelListado, BorderLayout.CENTER);
			panelListado.add(getSPTabla());
		}
		return panelListado;
	}
	private JScrollPane getSPTabla() {
		if (sPTabla == null) {
			sPTabla = new JScrollPane(getTablaActividades());
			sPTabla.setViewportView(getTablaActividades());
		}
		return sPTabla;
	}
	private JTable getTablaActividades() {
		if (tablaActividades == null) {
			 String[] columnas = {"Actividad", "Trimestre", "Fechas", "Días", "Duración", "Estado", "Horas Asistidas"};
		     model = new DefaultTableModel(columnas, 0) {
		    	 private static final long serialVersionUID = 1L;

				@Override
		        public boolean isCellEditable(int row, int column) {
		            return false;
		        }
		     };
		     tablaActividades = new JTable(model);
		     tablaActividades.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		     cargarDatos();
		}
		return tablaActividades;
	}
	
	private void cargarDatos() {
		model.setRowCount(0);
		List<ActividadDisplayDto> lista = aD.getActividades(sD.getDniSolicitantes());
		
		for(ActividadDisplayDto a : lista) {
			int idActividad = aD.getIdPorNombre(a.getNombreActividad());
			int asistencias = asistenciaDao.contarAsistencias(sD.getDniSolicitantes(), idActividad);
			double horasAsistidas = asistencias*(a.getDuracion()/60.0);
			
			model.addRow(new Object[] {
				a.getNombreActividad(),
				a.getTrimestreInicio() + " - " + a.getTrimestreFin(),
				a.getFechaIni() + " -> " + a.getFechaFin(),
				a.getDias(),
				a.getDuracion(),
				a.getEstado(),
				horasAsistidas
			});
		}
	}
	
	
	private JLabel getLbAyuda() {
		if (lbAyuda == null) {
			lbAyuda = new JLabel("Pulse en la casilla gris para pagar la Actividad que lo permita");
			lbAyuda.setFont(new Font("Tahoma", Font.PLAIN, 18));
			lbAyuda.setHorizontalAlignment(SwingConstants.CENTER);
		}
		return lbAyuda;
	}
}
