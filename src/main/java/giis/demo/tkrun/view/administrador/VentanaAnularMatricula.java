package giis.demo.tkrun.view.administrador;

import java.awt.Font;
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
import giis.demo.tkrun.service.AvisoDao;
import giis.demo.tkrun.service.CorreoService;
import giis.demo.tkrun.service.MatriculaDao;
import giis.demo.tkrun.service.TarjetaDao;

public class VentanaAnularMatricula extends JFrame {

	private static final long serialVersionUID = 1L;

	// DAOs
	private final MatriculaDao mDao = new MatriculaDao();
	private final TarjetaDao tDao = new TarjetaDao();
	private final AvisoDao avisoDao = new AvisoDao(); // DAO para avisos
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
			btnAnularMatricula.addActionListener(e -> anularMatricula());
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

	private void anularMatricula() {
		MatriculaDto sel = getListMatriculas().getSelectedValue();
		if (sel == null) {
			JOptionPane.showMessageDialog(this, "Seleccione una matrícula.", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}

		int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de que desea anular esta matrícula?",
				"Confirmar anulación", JOptionPane.YES_NO_OPTION);
		if (confirm != JOptionPane.YES_OPTION) {
			return;
		}
		boolean isJustificada = chckbxCausaJustificada.isSelected();
		String tarjeta = tDao.obtenerTarjetaPorSolicitante(sel.getDniSolicitante());
		Boolean isTarjeta = tarjeta != null;
		cs.mandaCorreoCancelacionMatricula(sel.getIdMatricula(), isJustificada, isTarjeta);

		// Obtener el nombre de la actividad asociada a la matrícula
		String actividadNombre = mDao.obtenerActividadPorMatricula(sel.getIdMatricula());

		// El motivo de la anulación incluirá el nombre de la actividad
		String motivo = txtMotivo.getText().isBlank() ? "Anulación de matrícula para la actividad: " + actividadNombre
				: "Anulación de matrícula para la actividad: " + actividadNombre + ". Motivo adicional: "
						+ txtMotivo.getText();

		try {
			mDao.darDeBaja(sel.getIdMatricula());
			mDao.registrarMotivoAnulacion(sel.getIdMatricula(), motivo);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al anular la matrícula:\n" + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		// Crear un nuevo aviso de cancelación de actividad
		avisoDao.crearAvisoCancelacionActividad(sel.getIdMatricula(), motivo);

		procesarDevolucion(sel, motivo);

		cargarMatriculasActivasEnLista();

		JOptionPane.showMessageDialog(this, "La matrícula de " + sel.getDniSolicitante()
				+ " fue anulada correctamente. Actividad: " + actividadNombre, "Anulación exitosa",
				JOptionPane.INFORMATION_MESSAGE);
	}

	private void procesarDevolucion(MatriculaDto m, String motivo) {
		if (!chckbxCausaJustificada.isSelected()) {
			return;
		}

		BigDecimal importe = m.getPrecio();
		if (importe == null) {
			importe = BigDecimal.ZERO;
		}

		String tarjeta = tDao.obtenerTarjetaPorSolicitante(m.getDniSolicitante());

		if (tarjeta != null) {
			tDao.simularDevolucion(tarjeta, importe.doubleValue());

			JOptionPane.showMessageDialog(this,
					"Devolución procesada con éxito.\nImporte: " + importe + " €\nMotivo: " + motivo
							+ "\nTarjeta terminada en ****" + tarjeta.substring(tarjeta.length() - 4),
					"Devolución realizada", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this,
					"El solicitante no tiene tarjeta registrada.\nDebe realizar la devolución manualmente.", "Aviso",
					JOptionPane.WARNING_MESSAGE);
		}
	}
}