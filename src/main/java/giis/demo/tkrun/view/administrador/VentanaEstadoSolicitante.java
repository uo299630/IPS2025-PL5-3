package giis.demo.tkrun.view.administrador;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.model.TrimestreDTO;
import giis.demo.tkrun.service.AsistenciaDao;
import giis.demo.tkrun.service.MatriculaDao;
import giis.demo.tkrun.service.SolicitanteDao;
import giis.demo.tkrun.service.TrimestreDao;

public class VentanaEstadoSolicitante extends JFrame {
	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private JLabel lblSeleccionarTrimestre;
	private JComboBox<TrimestreDTO> comboBoxTrimestres;
	private JLabel lblSolicitante;

	private JList<SolicitanteDto> listSolicitantes;
	private JScrollPane scrollSolicitantes;

	private JTextArea textAreaEstadoActividades;

	private final TrimestreDao trimestreDao = new TrimestreDao();
	private final SolicitanteDao solicitanteDao = new SolicitanteDao();
	private final MatriculaDao matricula = new MatriculaDao();
	private final AsistenciaDao aDao = new AsistenciaDao();

	private boolean cargando = false;
	private JButton btnVolver;
	private JButton btnListaDeEspera;

	public VentanaEstadoSolicitante() {
		setTitle("Ventana Estado Solicitante");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 926, 466);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(null);
		setContentPane(contentPane);

		contentPane.add(getLblSeleccionarTrimestre());
		contentPane.add(getComboBoxTrimestres());
		contentPane.add(getLblSolicitante());
		contentPane.add(getScrollSolicitantes());
		contentPane.add(getTextAreaEstadoActividades());
		contentPane.add(getBtnVolver());
		contentPane.add(getBtnListaDeEspera());

		// Carga inicial
		cargarTrimestres();
	}

	// --- Componentes ---
	private JLabel getLblSeleccionarTrimestre() {
		if (lblSeleccionarTrimestre == null) {
			lblSeleccionarTrimestre = new JLabel("Seleccione el trimestre:");
			lblSeleccionarTrimestre.setFont(new Font("Tahoma", Font.PLAIN, 14));
			lblSeleccionarTrimestre.setBounds(10, 65, 170, 34);
		}
		return lblSeleccionarTrimestre;
	}

	private JComboBox<TrimestreDTO> getComboBoxTrimestres() {
		if (comboBoxTrimestres == null) {
			comboBoxTrimestres = new JComboBox<>();
			comboBoxTrimestres.addActionListener((ActionEvent e) -> {
				if (!cargando) {
					onCambioTrimestre();
				}
			});
			comboBoxTrimestres.setFont(new Font("Tahoma", Font.PLAIN, 14));
			comboBoxTrimestres.setBounds(149, 65, 290, 34);
		}
		return comboBoxTrimestres;
	}

	private JLabel getLblSolicitante() {
		if (lblSolicitante == null) {
			lblSolicitante = new JLabel("Seleccione solicitante:");
			lblSolicitante.setFont(new Font("Tahoma", Font.PLAIN, 14));
			lblSolicitante.setBounds(449, 65, 147, 34);
		}
		return lblSolicitante;
	}

	private JScrollPane getScrollSolicitantes() {
		if (scrollSolicitantes == null) {
			listSolicitantes = new JList<>();
			listSolicitantes.setFont(new Font("Tahoma", Font.PLAIN, 14));
			listSolicitantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

			// Cuando cambia la selección, mostramos el estado
			listSolicitantes.addListSelectionListener(e -> {
				if (!e.getValueIsAdjusting() && !cargando) {
					onCambioSolicitante();
				}
			});

			scrollSolicitantes = new JScrollPane(listSolicitantes);
			scrollSolicitantes.setBounds(596, 23, 292, 131);
		}
		return scrollSolicitantes;
	}

	private JTextArea getTextAreaEstadoActividades() {
		if (textAreaEstadoActividades == null) {
			textAreaEstadoActividades = new JTextArea();
			textAreaEstadoActividades.setEditable(false);
			textAreaEstadoActividades.setFont(new Font("Monospaced", Font.PLAIN, 13));
			textAreaEstadoActividades.setBounds(35, 186, 852, 173);
		}
		return textAreaEstadoActividades;
	}

	private JButton getBtnVolver() {
		if (btnVolver == null) {
			btnVolver = new JButton("Volver");
			btnVolver.addActionListener(e -> dispose());
			btnVolver.setBounds(741, 370, 147, 46);
		}
		return btnVolver;
	}

	// --- Carga de datos ---
	private void cargarTrimestres() {
		cargando = true;
		try {
			JComboBox<TrimestreDTO> cbTri = getComboBoxTrimestres();
			cbTri.removeAllItems();

			List<TrimestreDTO> trimestres = trimestreDao.getAllTrimestres();
			if (trimestres == null || trimestres.isEmpty()) {
				JOptionPane.showMessageDialog(this, "No hay trimestres.", "Info", JOptionPane.INFORMATION_MESSAGE);
				textAreaEstadoActividades.setText("");
				return;
			}

			for (TrimestreDTO t : trimestres) {
				cbTri.addItem(t);
			}

			if (cbTri.getItemCount() > 0) {
				cbTri.setSelectedIndex(0);
			}

			cargarSolicitantesDelTrimestreSeleccionado();

		} catch (RuntimeException ex) {
			JOptionPane.showMessageDialog(this, "Error cargando trimestres: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		} finally {
			cargando = false;
		}
	}

	private void cargarSolicitantesDelTrimestreSeleccionado() {
		cargando = true;
		try {
			TrimestreDTO sel = (TrimestreDTO) getComboBoxTrimestres().getSelectedItem();
			if (sel == null) {
				textAreaEstadoActividades.setText("");
				listSolicitantes.setListData(new SolicitanteDto[0]);
				return;
			}

			List<SolicitanteDto> lista = solicitanteDao.listarPorTrimestre(sel.getId());
			if (lista == null || lista.isEmpty()) {
				listSolicitantes.setListData(new SolicitanteDto[0]);
				textAreaEstadoActividades.setText("No hay solicitantes con matrícula en este trimestre.");
				return;
			}

			listSolicitantes.setListData(lista.toArray(new SolicitanteDto[0]));
			listSolicitantes.setSelectedIndex(0);
			mostrarEstadoSolicitanteSeleccionado();

		} catch (RuntimeException ex) {
			JOptionPane.showMessageDialog(this, "Error cargando solicitantes: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		} finally {
			cargando = false;
		}
	}

	// --- Eventos ---
	private void onCambioTrimestre() {
		cargarSolicitantesDelTrimestreSeleccionado();
	}

	private void onCambioSolicitante() {
		mostrarEstadoSolicitanteSeleccionado();
	}

	// --- Mostrar estado ---
	private void mostrarEstadoSolicitanteSeleccionado() {
		textAreaEstadoActividades.setText("");

		SolicitanteDto s = listSolicitantes.getSelectedValue();
		TrimestreDTO t = (TrimestreDTO) getComboBoxTrimestres().getSelectedItem();

		if (s == null || t == null) {
			return;
		}

		try {
			List<ActividadDto> actividades = matricula
					.listarActividadesDeSolicitanteEnTrimestre_actividades(s.getDniSolicitantes(), t.getId());

			StringBuilder sb = new StringBuilder();
			sb.append("Solicitante: ").append(s.getNombre()).append(" ").append(s.getApellido()).append(" (")
					.append(s.getDniSolicitantes()).append(")\n");
			sb.append("Trimestre: ").append(t.getId()).append("  ").append(t.getFechaIni()).append(" - ")
					.append(t.getFechaFin()).append("\n\n");

			if (actividades == null || actividades.isEmpty()) {
				sb.append("No tiene inscripciones en este trimestre.");
			} else {
				sb.append("Actividades:\n");
				for (ActividadDto a : actividades) {
					int asistencias = aDao.contarAsistencias(s.getDniSolicitantes(), a.getIdActividad());
					double horasAsistidas = asistencias*(Integer.parseInt(a.getDuracion())/60.0);
					sb.append("• ").append(a.getNombre() + ". " + a.getDias() + ", "+ a.getFechaIni() + " - " + a.getFechaFin())
					.append( ". " + "Horas asistidas: " + horasAsistidas).append("\n");
				}
				int minutos = aDao.tiempoAsistidoTrimestre(s.getDniSolicitantes(), t.getId());
				double horas = minutos / 60.0;
				sb.append("\nHoras totales asistidas: " + horas);
			}

			textAreaEstadoActividades.setText(sb.toString());

		} catch (RuntimeException ex) {
			JOptionPane.showMessageDialog(this, "Error cargando estado: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private JButton getBtnListaDeEspera() {
		if (btnListaDeEspera == null) {
			btnListaDeEspera = new JButton("Ver solicitantes en lista de espera");
			btnListaDeEspera.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					new VentanaSolicitantesEnListaDeEspera().setVisible(true);
					;
				}
			});
			btnListaDeEspera.setFont(new Font("Tahoma", Font.PLAIN, 14));
			btnListaDeEspera.setBounds(35, 370, 258, 46);
		}
		return btnListaDeEspera;
	}
}