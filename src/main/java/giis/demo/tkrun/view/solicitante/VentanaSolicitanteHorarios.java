package giis.demo.tkrun.view.solicitante;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.MatriculaDao;
import giis.demo.tkrun.service.SolicitanteService;

/**
 * Ventana principal del administrador. Desde aquí se accede a la planificación
 * de actividades.
 */
public class VentanaSolicitanteHorarios extends JFrame {
	private static final long serialVersionUID = 1L;
	private JLabel lbHorario;
	private JLabel lbTrimestr;
	private JRadioButton rdButtonTrimestre1;
	private final ButtonGroup buttonGroup = new ButtonGroup();
	private JRadioButton rdButtonTrimestre2;
	private JRadioButton rdButtonTrimestre3;
	private JScrollPane scrollPane;
	private JTable tableActividades;
	private DefaultTableModel model;
	private SolicitanteService ss;
	private JLabel lbMatricular;
	private JTextField txtId;
	private JButton btMatricular;
	private MatriculaDao mD = new MatriculaDao();
	private ActividadDao aD = new ActividadDao();
	private SolicitanteDto solicitante;
	private JLabel lbIDSolicitante;
	private JLabel lbIDSolicitante2;

	public VentanaSolicitanteHorarios(SolicitanteDto solicitante) {
		this.solicitante = solicitante;
		ss = new SolicitanteService();
		ss.setSolicitante(solicitante.getDniSolicitantes());
		setTitle("Panel de Administración");
		setSize(1000, 577);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel panel = new JPanel();

		JLabel lblTitulo = new JLabel("Menú Solicitante", SwingConstants.CENTER);
		lblTitulo.setBounds(130, 0, 520, 103);
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
		JButton btnSalir = new JButton("Cerrar sesión");
		btnSalir.setBounds(27, 471, 189, 59);

		btnSalir.addActionListener(e -> dispose());
		panel.setLayout(null);

		panel.add(lblTitulo);
		panel.add(btnSalir);

		getContentPane().add(panel);
		panel.add(getLbHorario());
		panel.add(getLbTrimestr());
		panel.add(getRdButtonTrimestre1());
		panel.add(getRdButtonTrimestre2());
		panel.add(getRdButtonTrimestre3());
		panel.add(getScrollPane());
		panel.add(getLbMatricular());
		panel.add(getTxtId());
		panel.add(getBtMatricular());
		panel.add(getLbIDSolicitante());
		panel.add(getLbIDSolicitante2());

	}

	private JLabel getLbHorario() {
		if (lbHorario == null) {
			lbHorario = new JLabel("Horario semanal de actividades deportivas:");
			lbHorario.setFont(new Font("Tahoma", Font.PLAIN, 14));
			lbHorario.setHorizontalAlignment(SwingConstants.CENTER);
			lbHorario.setBounds(238, 79, 333, 33);
		}
		return lbHorario;
	}

	private JLabel getLbTrimestr() {
		if (lbTrimestr == null) {
			lbTrimestr = new JLabel("Seleccione un trimestre:");
			lbTrimestr.setFont(new Font("Tahoma", Font.PLAIN, 16));
			lbTrimestr.setBounds(27, 113, 178, 22);
		}
		return lbTrimestr;
	}

	private JRadioButton getRdButtonTrimestre1() {
		if (rdButtonTrimestre1 == null) {
			rdButtonTrimestre1 = new JRadioButton("Trimestre 1");
			rdButtonTrimestre1.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					writeActividades(1);
				}
			});
			buttonGroup.add(rdButtonTrimestre1);
			rdButtonTrimestre1.setBounds(27, 147, 102, 20);
		}
		return rdButtonTrimestre1;
	}

	protected void writeActividades(int trimestre) {
		Object[][] data = ss.getActividadesParaTabla(trimestre);

		model.setRowCount(0);
		for (Object[] fila : data)
			model.addRow(fila);

	}

	private JRadioButton getRdButtonTrimestre2() {
		if (rdButtonTrimestre2 == null) {
			rdButtonTrimestre2 = new JRadioButton("Trimestre 2");
			rdButtonTrimestre2.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					writeActividades(2);
				}
			});
			buttonGroup.add(rdButtonTrimestre2);
			rdButtonTrimestre2.setBounds(143, 147, 102, 20);
		}
		return rdButtonTrimestre2;
	}

	private JRadioButton getRdButtonTrimestre3() {
		if (rdButtonTrimestre3 == null) {
			rdButtonTrimestre3 = new JRadioButton("Trimestre 3");
			rdButtonTrimestre3.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					writeActividades(3);
				}
			});
			buttonGroup.add(rdButtonTrimestre3);
			rdButtonTrimestre3.setBounds(269, 147, 102, 20);
		}
		return rdButtonTrimestre3;
	}

	private JScrollPane getScrollPane() {
		if (scrollPane == null) {
			scrollPane = new JScrollPane();
			scrollPane.setBounds(27, 173, 949, 192);
			scrollPane.setViewportView(getTableActividades());
		}
		return scrollPane;
	}

	private JTable getTableActividades() {
		if (tableActividades == null) {
			String[] columnNames = { "Hora", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado" };
			model = new DefaultTableModel(columnNames, 0) {
				@Override
				public boolean isCellEditable(int row, int column) {
					return false;
				}
			};
			tableActividades = new JTable(model);
			tableActividades.setFont(new Font("Monospaced", Font.PLAIN, 14));
			tableActividades.setRowHeight(28);
		}
		return tableActividades;
	}

	private JLabel getLbMatricular() {
		if (lbMatricular == null) {
			lbMatricular = new JLabel("Escriba el Id de la actividad que quiera matricularse:");
			lbMatricular.setHorizontalAlignment(SwingConstants.RIGHT);
			lbMatricular.setBounds(27, 388, 332, 22);
		}
		return lbMatricular;
	}

	private JTextField getTxtId() {
		if (txtId == null) {
			txtId = new JTextField();
			txtId.setBounds(369, 388, 96, 28);
			txtId.setColumns(10);
		}
		return txtId;
	}

	private JButton getBtMatricular() {
		if (btMatricular == null) {
			btMatricular = new JButton("Matricular");
			btMatricular.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					matricular();
				}
			});
			btMatricular.setForeground(new Color(0, 128, 64));
			btMatricular.setBounds(475, 389, 96, 27);
		}
		return btMatricular;
	}

	protected void matricular() {
		String sid = (getTxtId().getText());

		if (sid.isBlank() || sid.isEmpty()) {
			JOptionPane.showMessageDialog(null, "Rellene el id por favor");
		} else {
			int idActividad = Integer.parseInt(sid);
			String respuesta = ss.matricular(idActividad);
			if (respuesta.equals("no_activo")) {
				JOptionPane.showMessageDialog(null, "Esta actividad no esta disponible");
			} else if (respuesta.equals("matriculado")) {
				JOptionPane.showMessageDialog(null, "Usted ya esta matriculado de esta actividad");
			} else if (respuesta.equals("lleno")) {
				String[] opciones = { "Apuntarse", "Cancelar" };
				int opcion = JOptionPane.showOptionDialog(null,
						"La actividad esta llena, ¿quiere apuntarse a la lista de espera?", "Apuntarse lista de espera",
						JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opciones, opciones[0]);
				if (opcion == 0) {
					boolean correct = ss.apuntarListaDeEspera(solicitante.getDniSolicitantes(), idActividad);
					if (!correct) {
						JOptionPane.showMessageDialog(null, "Ya estas apuntado a esta lista de espera");
					} else {
						JOptionPane.showMessageDialog(null,
								"Has sido apuntado a la lista de espera "
										+ ss.getPuestoEspera(solicitante.getDniSolicitantes(), idActividad)
										+ ", te avisaremos si entras a la actividad");
					}

				} else {
					JOptionPane.showMessageDialog(null, "Proceso cancelado");
				}
			} else if (respuesta.equals("fuera_plazo")) {
				JOptionPane.showMessageDialog(null, "Ya termino el plazo para apuntarse a la actividad");
			} else {
				String[] opciones = { "Pagar", "Cancelar" };
				int opcion = JOptionPane.showOptionDialog(null, "Realice el pago para confirmar la matrícula",
						"Confirmar pago", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opciones,
						opciones[0]);

				if (opcion == 0) {
					VentanaPagoMatricula vp = new VentanaPagoMatricula(solicitante, aD.obtenerPrecioPorActividad(idActividad));
					vp.setVisible(true);
					if (vp.getIsPagado()) {
						ss.crearMatricula(idActividad);
						mD.actualizarEstadoMatricula(solicitante.getDniSolicitantes(), idActividad, "admitida");
					} else {
						JOptionPane.showMessageDialog(null, "Proceso cancelado");
					}
				} else {
					JOptionPane.showMessageDialog(null, "Proceso cancelado");
				}
			}
		}
		getTxtId().setText("");

	}

	private JLabel getLbIDSolicitante() {
		if (lbIDSolicitante == null) {
			lbIDSolicitante = new JLabel("Id Solicitante: ");
			lbIDSolicitante.setFont(new Font("Tahoma", Font.PLAIN, 16));
			lbIDSolicitante.setBounds(457, 120, 133, 28);
		}
		return lbIDSolicitante;
	}

	private JLabel getLbIDSolicitante2() {
		if (lbIDSolicitante2 == null) {
			lbIDSolicitante2 = new JLabel(solicitante.getDniSolicitantes());
			lbIDSolicitante2.setFont(new Font("Tahoma", Font.PLAIN, 16));
			lbIDSolicitante2.setBounds(561, 120, 133, 28);
		}
		return lbIDSolicitante2;
	}

}
