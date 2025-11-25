package giis.demo.tkrun.view.solicitante;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.SolicitanteService;

public class VentanaSolicitantePendientes extends JFrame {
	private static final long serialVersionUID = 1L;

	private SolicitanteDto solicitante;
	private SolicitanteService ss;
	private ActividadDao aD = new ActividadDao();

	private JPanel panel;
	private JLabel lbTitulo;
	private JScrollPane scrollPane;
	private JTable tableActividades;
	private DefaultTableModel model;
	private JButton btAceptar;
	private JButton btSalir;

	public VentanaSolicitantePendientes(SolicitanteDto solicitante) {
		this.solicitante = solicitante;
		this.ss = new SolicitanteService();
		ss.setSolicitante(solicitante.getDniSolicitantes());

		setTitle("Actividades admitidas");
		setSize(800, 500);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		getContentPane().add(getPanel());
	}

	private JPanel getPanel() {
		if (panel == null) {
			panel = new JPanel();
			panel.setLayout(null);
			panel.add(getLbTitulo());
			panel.add(getScrollPane());
			panel.add(getBtAceptar());
			panel.add(getBtSalir());
			cargarActividadesMatriculadas();
		}
		return panel;
	}

	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Actividades Admitidas", SwingConstants.CENTER);
			lbTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
			lbTitulo.setBounds(200, 20, 400, 40);
		}
		return lbTitulo;
	}

	private JScrollPane getScrollPane() {
		if (scrollPane == null) {
			scrollPane = new JScrollPane();
			scrollPane.setBounds(60, 80, 670, 280);
			scrollPane.setViewportView(getTableActividades());
		}
		return scrollPane;
	}

	private JTable getTableActividades() {
		if (tableActividades == null) {
			String[] columnNames = { "Actividad", "ID", "Tiempo restante" };
			model = new DefaultTableModel(columnNames, 0) {
				@Override
				public boolean isCellEditable(int row, int column) {
					return false;
				}
			};
			tableActividades = new JTable(model);
			tableActividades.setRowHeight(28);
			tableActividades.setFont(new Font("SansSerif", Font.PLAIN, 14));
		}
		return tableActividades;
	}

	private JButton getBtAceptar() {
		if (btAceptar == null) {
			btAceptar = new JButton("Aceptar");
			btAceptar.setBounds(280, 390, 180, 40);
			btAceptar.addActionListener((ActionEvent e) -> aceptarMatricula());
		}
		return btAceptar;
	}

	private JButton getBtSalir() {
		if (btSalir == null) {
			btSalir = new JButton("Volver");
			btSalir.setBounds(480, 390, 120, 40);
			btSalir.addActionListener(e -> dispose());
		}
		return btSalir;
	}

	private void cargarActividadesMatriculadas() {
		if (model == null)
			return;

		model.setRowCount(0);

		List<Object[]> actividades = ss.getActividadesMatriculadas(solicitante.getDniSolicitantes());
		for (Object[] fila : actividades) {
			if ((long) fila[2] > 0) {
				model.addRow(new Object[] { fila[0], fila[1], fila[2] + " días" });
			}

		}
	}

	private void aceptarMatricula() {
		int filaSeleccionada = getTableActividades().getSelectedRow();
		if (filaSeleccionada == -1) {
			JOptionPane.showMessageDialog(this, "Seleccione una actividad.");
			return;
		}

		int idActividad = (int) model.getValueAt(filaSeleccionada, 1);
		String[] opciones = { "Pagar", "Cancelar" };
		int opcion = JOptionPane.showOptionDialog(null, "Realice el pago para confirmar la matrícula", "Confirmar pago",
				JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opciones, opciones[0]);

		if (opcion == 0) {
			VentanaPagoMatricula vp = new VentanaPagoMatricula(solicitante, aD.obtenerPrecioPorActividad(idActividad));
			vp.setVisible(true);
			if (vp.getIsPagado()) {
				ss.registrarMatricula(idActividad, solicitante.getDniSolicitantes());
				cargarActividadesMatriculadas();
				JOptionPane.showMessageDialog(null, "Matricula realizada con exito, gracias");
			} else {
				JOptionPane.showMessageDialog(null, "Proceso cancelado");
			}

		} else {
			JOptionPane.showMessageDialog(null, "Proceso cancelado");
		}
	}
}
