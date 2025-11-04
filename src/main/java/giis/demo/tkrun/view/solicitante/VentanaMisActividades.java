package giis.demo.tkrun.view.solicitante;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import giis.demo.tkrun.model.ActividadDisplayDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.AsistenciaDao;
import giis.demo.tkrun.service.MatriculaDao;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.util.List;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class VentanaMisActividades extends JFrame {
	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane;
	private SolicitanteDto sD;
	private ActividadDao aD = new ActividadDao();
	private MatriculaDao mD = new MatriculaDao();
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
		            return column == 5 && "matriculada".equals((String) getValueAt(row, 5));
		        }
		     };
		     tablaActividades = new JTable(model);
		     tablaActividades.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		     cargarDatos();
		     
		     tablaActividades.getColumnModel().getColumn(5).setCellRenderer(modificarCasillaEstado());
		     
		     tablaActividades.addMouseListener(new MouseAdapter() {
			     	@Override
			     	public void mouseClicked(MouseEvent e) {
			     		int fila = tablaActividades.rowAtPoint(e.getPoint());
		                int columna = tablaActividades.columnAtPoint(e.getPoint());
		                
		                if(columna==5) {
		                	String estado = (String) model.getValueAt(fila, 5);
		                	if(estado.equals("matriculada")) {
		                		String nombreActividad = (String) model.getValueAt(fila, 0);

		                        int respuesta = JOptionPane.showConfirmDialog(VentanaMisActividades.this,
		                        		"¿Deseas confirmar el pago de la actividad '" + nombreActividad + "'?",
		                        		"Confirmar pago", JOptionPane.YES_NO_OPTION);
		                        
		                        String nuevoEstado;
			                	if(respuesta==JOptionPane.YES_OPTION) {
			                		nuevoEstado="admitida";
			                	}
			                	else if(respuesta==JOptionPane.NO_OPTION) {
			                		nuevoEstado="anulada";
			                	}
			                	else {
			                		return;
			                	}
			                	
			                	int idActividad = aD.getIdPorNombre(nombreActividad);
			                	if(idActividad!=-1) {
			                		mD.actualizarEstadoMatricula(sD.getDniSolicitantes(), idActividad, nuevoEstado);
			                		model.setValueAt(nuevoEstado, fila, 5);
			                		JOptionPane.showMessageDialog(VentanaMisActividades.this,
		                                    "La matrícula ha sido " + nuevoEstado + ".", 
		                                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
			                	}
			                	else {
			                		JOptionPane.showMessageDialog(VentanaMisActividades.this,
		                                    "No se pudo identificar la actividad seleccionada.", 
		                                    "Error", JOptionPane.ERROR_MESSAGE);
			                	}
		                	}
		                	
		                }
			     	}
			 });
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
	
	private DefaultTableCellRenderer modificarCasillaEstado() {
		DefaultTableCellRenderer estadoRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String estado = (String) value;

                if (estado.equals("matriculada")) {
                    label.setBackground(Color.LIGHT_GRAY);
                }
                else {
                	label.setBackground(Color.WHITE);
                }

                return label;
            }
		};
		return estadoRenderer;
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
