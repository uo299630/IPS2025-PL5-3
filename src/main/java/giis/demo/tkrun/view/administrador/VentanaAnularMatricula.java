package giis.demo.tkrun.view.administrador;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.MatriculaDto;
import giis.demo.tkrun.service.CorreoService;
import giis.demo.tkrun.service.MatriculaDao;
import giis.demo.tkrun.service.TarjetaDao;

public class VentanaAnularMatricula extends JFrame {

	private static final long serialVersionUID = 1L;

	// DAOs
	private final MatriculaDao mDao = new MatriculaDao();
	private CorreoService cs = new CorreoService();

	// UI
	private JPanel contentPane;
	private JCheckBox chckbxCausaJustificada;
	private JLabel lblMatricula;
	private JList<MatriculaDto> listMatriculas;
	private JScrollPane scrollMatriculas;
	private JLabel lblMotivoAnulacion;
	private JTextField txtMotivo;
	private JButton btnAnularMatricula;
	private JButton btnVolver;
	TarjetaDao tDao = new TarjetaDao();

	public VentanaAnularMatricula() {
		setTitle("Anular matrícula");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 640, 360);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(8, 8, 8, 8));
		contentPane.setLayout(null);
		setContentPane(contentPane);

		contentPane.add(getLblMatricula());
		contentPane.add(getScrollMatriculas());
		contentPane.add(getChckbxCausaJustificada());
		contentPane.add(getLblMotivoAnulacion());
		contentPane.add(getTxtMotivo());
		contentPane.add(getBtnAnularMatricula());
		contentPane.add(getBtnVolver());

		cargarMatriculasActivasEnLista();
	}

	// ---------- Componentes ----------
	private JLabel getLblMatricula() {
		if (lblMatricula == null) {
			lblMatricula = new JLabel("Seleccione la matrícula a anular:");
			lblMatricula.setFont(new Font("Tahoma", Font.PLAIN, 14));
			lblMatricula.setBounds(20, 20, 300, 25);
		}
		return lblMatricula;
	}

	private JScrollPane getScrollMatriculas() {
		if (scrollMatriculas == null) {
			scrollMatriculas = new JScrollPane(getListMatriculas());
			scrollMatriculas.setBounds(20, 50, 580, 100);
		}
		return scrollMatriculas;
	}

	private JList<MatriculaDto> getListMatriculas() {
		if (listMatriculas == null) {
			listMatriculas = new JList<>();
			listMatriculas.setFont(new Font("Tahoma", Font.PLAIN, 13));
		}
		return listMatriculas;
	}

	private JCheckBox getChckbxCausaJustificada() {
		if (chckbxCausaJustificada == null) {
			chckbxCausaJustificada = new JCheckBox("Anulación con causa justificada");
			chckbxCausaJustificada.setFont(new Font("Tahoma", Font.PLAIN, 14));
			chckbxCausaJustificada.setBounds(20, 165, 260, 25);
		}
		return chckbxCausaJustificada;
	}

	private JLabel getLblMotivoAnulacion() {
		if (lblMotivoAnulacion == null) {
			lblMotivoAnulacion = new JLabel("Motivo de la anulación:");
			lblMotivoAnulacion.setFont(new Font("Tahoma", Font.PLAIN, 14));
			lblMotivoAnulacion.setBounds(20, 200, 200, 25);
		}
		return lblMotivoAnulacion;
	}

	private JTextField getTxtMotivo() {
		if (txtMotivo == null) {
			txtMotivo = new JTextField();
			txtMotivo.setBounds(220, 200, 380, 28);
		}
		return txtMotivo;
	}

	private JButton getBtnAnularMatricula() {
		if (btnAnularMatricula == null) {
			btnAnularMatricula = new JButton("Anular matrícula");
			btnAnularMatricula.setFont(new Font("Tahoma", Font.PLAIN, 14));
			btnAnularMatricula.setBounds(20, 250, 180, 40);
			btnAnularMatricula.addActionListener((ActionEvent e) -> anularYReasignar());
		}
		return btnAnularMatricula;
	}

	private JButton getBtnVolver() {
		if (btnVolver == null) {
			btnVolver = new JButton("Volver");
			btnVolver.setFont(new Font("Tahoma", Font.PLAIN, 14));
			btnVolver.setBounds(420, 250, 180, 40);
			btnVolver.addActionListener(ev -> dispose());
		}
		return btnVolver;
	}

	// ---------- Lógica ----------
	private void cargarMatriculasActivasEnLista() {
		try {
			List<MatriculaDto> lista = mDao.listarActivas();
			if (lista == null || lista.isEmpty()) {
				JOptionPane.showMessageDialog(this, "No hay matrículas activas.", "Info",
						JOptionPane.INFORMATION_MESSAGE);
				return;
			}
			getListMatriculas().setListData(lista.toArray(new MatriculaDto[0]));
		} catch (RuntimeException ex) {
			JOptionPane.showMessageDialog(this, "Error cargando matrículas: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void anularYReasignar() {
		MatriculaDto sel = getListMatriculas().getSelectedValue();
		if (!validarSeleccion(sel)) {
			return;
		}

		// Confirmación antes de anular
		int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de que desea anular esta matrícula?",
				"Confirmar anulación", JOptionPane.YES_NO_OPTION);

		if (confirm != JOptionPane.YES_OPTION) {
			return;
		}

		int idMatricula = sel.getIdMatricula();
		boolean isMotivo = getChckbxCausaJustificada().isSelected();
		cs.mandaCorreoCancelacionMatricula(idMatricula, isMotivo);
		MatriculaDto m = cargarMatriculaSegura(idMatricula);
		if (m == null) {
			return;
		}

		if (!darDeBajaSegura(idMatricula)) {
			return;
		}

		// Registrar motivo (nuevo)
		String motivo = getTxtMotivo().getText();
		if (motivo == null || motivo.isBlank()) {
			motivo = "Sin motivo especificado";
		}

		mDao.registrarMotivoAnulacion(idMatricula, motivo);

		procesarDevolucionSiJustificada(m, idMatricula, motivo);
		cargarMatriculasActivasEnLista();

		JOptionPane.showMessageDialog(this, "La matrícula de " + m.getDniSolicitante() + " fue anulada correctamente.",
				"Anulación exitosa", JOptionPane.INFORMATION_MESSAGE);
	}

	private boolean validarSeleccion(MatriculaDto sel) {
		if (sel == null) {
			JOptionPane.showMessageDialog(this, "Seleccione una matrícula.", "Aviso", JOptionPane.WARNING_MESSAGE);
			return false;
		}
		return true;
	}

	private MatriculaDto cargarMatriculaSegura(int idMatricula) {
		try {
			MatriculaDto m = mDao.findById(idMatricula);
			if (m == null) {
				JOptionPane.showMessageDialog(this, "La matrícula " + idMatricula + " ya no existe.", "Aviso",
						JOptionPane.WARNING_MESSAGE);
			}
			return m;
		} catch (RuntimeException ex) {
			JOptionPane.showMessageDialog(this, "Error leyendo matrícula id=" + idMatricula + ": " + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
			return null;
		}
	}

	private boolean darDeBajaSegura(int idMatricula) {
		try {
			mDao.darDeBaja(idMatricula);
			return true;
		} catch (RuntimeException ex) {
			JOptionPane.showMessageDialog(this,
					"Error al dar de baja la matrícula " + idMatricula + ":\n" + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
			return false;
		}
	}

	private void procesarDevolucionSiJustificada(MatriculaDto m, int idMatricula, String motivo) {
		if (!getChckbxCausaJustificada().isSelected()) {
			return;
		}

		BigDecimal importe = m.getPrecio();
		if (importe == null) {
			try {
				importe = mDao.obtenerPrecioMatricula(idMatricula);
			} catch (RuntimeException ignore) {
			}
		}
		if (importe == null) {
			importe = BigDecimal.ZERO;
		}

		// Buscar la tarjeta del solicitante
		String tarjeta = tDao.obtenerTarjetaPorSolicitante(m.getDniSolicitante());

		if (tarjeta != null) {
			// Simulación de la devolución
			tDao.simularDevolucion(tarjeta, importe.doubleValue());

			JOptionPane.showMessageDialog(this,
					"Devolución procesada con éxito.\nImporte: " + importe + " €\n" + "Motivo: " + motivo + "\n"
							+ "Tarjeta terminada en ****" + tarjeta.substring(tarjeta.length() - 4),
					"Devolución realizada", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane
					.showMessageDialog(this,
							"No se encontró una tarjeta registrada para el solicitante " + m.getDniSolicitante()
									+ ".\nDebe realizar la devolución manualmente.",
							"Aviso", JOptionPane.WARNING_MESSAGE);
		}
	}
}
