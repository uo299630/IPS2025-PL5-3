package giis.demo.tkrun.view.monitor;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MatriculaDisplayDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.AsistenciaDao;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.JButton;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.awt.event.ActionEvent;
import java.awt.FlowLayout;
import javax.swing.JComboBox;

public class VentanaPasarLista extends JFrame {
	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane;
	private ActividadDto aDto;
	private JScrollPane spAsistencia;
	private JTable tablaAsistencia;
	private JButton btGuardar;
	private ActividadDao actividadDao = new ActividadDao();
	private AsistenciaDao asistenciaDao = new AsistenciaDao();
	DefaultTableModel model;
	private JPanel pnTop;
	private JLabel lbTitulo;
	private JPanel pnFecha;
	private JLabel lbFechaSeleccionada;
	private JComboBox<LocalDate> cbFechas;
	private JPanel pnBoton;

	/**
	 * Create the frame.
	 */
	public VentanaPasarLista(ActividadDto aDto) {
		this.aDto = aDto;
		setTitle("Pasar lista - " + aDto.getNombre());
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 560, 402);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setLocationRelativeTo(null);

		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(10, 10));
		contentPane.add(getPnTop(), BorderLayout.NORTH);
		contentPane.add(getSpAsistencia(), BorderLayout.CENTER);
		contentPane.add(getPnBoton(), BorderLayout.SOUTH);
		cargarFechasDisponibles();
	}
	private JScrollPane getSpAsistencia() {
		if (spAsistencia == null) {
			spAsistencia = new JScrollPane(getTablaAsistencia());
			spAsistencia.setViewportView(getTablaAsistencia());
		}
		return spAsistencia;
	}
	private JTable getTablaAsistencia() {
		if (tablaAsistencia == null) {
			String[] columnas = {"DNI", "Nombre", "Apellido", "Presente"};
			model = new DefaultTableModel(columnas, 0) {
				private static final long serialVersionUID = 1L;

				@Override
				public Class<?> getColumnClass(int columnIndex){
					return columnIndex == 3 ? Boolean.class : String.class;
				}
				
				@Override
				public boolean isCellEditable(int row, int column) {
	                return column == 3;
	            }
			};
			tablaAsistencia = new JTable(model);
		}
		return tablaAsistencia;
	}

	private JButton getBtGuardar() {
		if (btGuardar == null) {
			btGuardar = new JButton("Guardar Asistencia");
			btGuardar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					guardarAsistencia();
				}
			});
			btGuardar.setFont(new Font("Tahoma", Font.PLAIN, 16));
		}
		return btGuardar;
	}
	
	private void guardarAsistencia() {
		LocalDate fechaActual = (LocalDate) getCbFechas().getSelectedItem();
		if(fechaActual==null) {
			JOptionPane.showMessageDialog(this, "Selecciona una fecha antes de guardar.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
		}
		
        for (int i = 0; i < getTablaAsistencia().getRowCount(); i++) {
            String dni = (String) getTablaAsistencia().getValueAt(i, 0);
            boolean presente = (Boolean) getTablaAsistencia().getValueAt(i, 3);
            
            asistenciaDao.registrarAsistencia(aDto.getIdActividad(), dni, fechaActual, presente);
        }
        JOptionPane.showMessageDialog(this, "Asistencia guardada correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
	}
	
	private void cargarFechasDisponibles() {
		LocalDate fechaIni = aDto.getFechaIni();
        LocalDate fechaFin = aDto.getFechaFin();
        
        String diasTexto = aDto.getDias().trim();
        if (diasTexto.endsWith(",")) {
            diasTexto = diasTexto.substring(0, diasTexto.length() - 1);
        }
        
        List<String> diasActividad = new ArrayList<>();
        for (String dia : diasTexto.split(",")) {
            diasActividad.add(dia.trim().toLowerCase());
        }
        
        getCbFechas().removeAllItems();
        
        LocalDate fecha = fechaIni;
        while (!fecha.isAfter(fechaFin)) {
            String diaSemana = fecha.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, Locale.of("es", "ES")).toLowerCase();
            
            if (diasActividad.stream().anyMatch(d -> diaSemana.startsWith(d))) {
                getCbFechas().addItem(fecha);
            }
            fecha = fecha.plusDays(1);
        }
        
        getCbFechas().setSelectedItem(-1);
	}
	private JPanel getPnTop() {
		if (pnTop == null) {
			pnTop = new JPanel();
			pnTop.setLayout(new BorderLayout(0, 0));
			pnTop.add(getLbTitulo(), BorderLayout.NORTH);
			pnTop.add(getPnFecha(), BorderLayout.SOUTH);
		}
		return pnTop;
	}
	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Lista de asistencia - " + aDto.getNombre(), SwingConstants.CENTER);
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
		}
		return lbTitulo;
	}
	private JPanel getPnFecha() {
		if (pnFecha == null) {
			pnFecha = new JPanel();
			pnFecha.setLayout(new FlowLayout(FlowLayout.RIGHT));
			pnFecha.add(getLbFechaSeleccionada());
			pnFecha.add(getCbFechas());
		}
		return pnFecha;
	}
	private JLabel getLbFechaSeleccionada() {
		if (lbFechaSeleccionada == null) {
			lbFechaSeleccionada = new JLabel("Seleccionar fecha:");
			lbFechaSeleccionada.setFont(new Font("Tahoma", Font.PLAIN, 14));
		}
		return lbFechaSeleccionada;
	}
	private JComboBox<LocalDate> getCbFechas() {
		if (cbFechas == null) {
			cbFechas = new JComboBox<>();
			cbFechas.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					cargarDatos();
				}
			});
		}
		return cbFechas;
	}
	
	private void cargarDatos() {
		LocalDate fechaActual = (LocalDate) getCbFechas().getSelectedItem();
		if (fechaActual == null) {
			return;
		}

		try {
			List<MatriculaDisplayDto> matriculados = actividadDao.getMatriculadosPorActividad(aDto.getIdActividad());
			model.setRowCount(0);

			List<String> presentesPrevios = asistenciaDao.getAsistentes(aDto.getIdActividad(), fechaActual);

			for (MatriculaDisplayDto m : matriculados) {
				boolean presente = presentesPrevios.contains(m.getSolicitante().getDniSolicitantes());
				model.addRow(new Object[] {
						m.getSolicitante().getDniSolicitantes(),
						m.getSolicitante().getNombre(),
						m.getSolicitante().getApellido(),
						presente
				});
			}
		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error al cargar los matriculados.", "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}
	
	private JPanel getPnBoton() {
		if (pnBoton == null) {
			pnBoton = new JPanel();
			pnBoton.add(getBtGuardar());
		}
		return pnBoton;
	}
}
