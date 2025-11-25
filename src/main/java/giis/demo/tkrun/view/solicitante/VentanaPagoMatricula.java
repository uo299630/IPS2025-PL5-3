package giis.demo.tkrun.view.solicitante;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.YearMonth;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.SolicitanteService;
import giis.demo.tkrun.service.TarjetaDao;

public class VentanaPagoMatricula extends JDialog {
	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private SolicitanteDto solicitante;
	private JLabel lbTitulo;
	private JLabel lbTitular;
	private JTextField txTitular;
	private JLabel lbNumero;
	private JTextField txNumero;
	private JLabel lbFecha;
	private JTextField txFecha;
	private JLabel lbCvv;
	private JTextField txCvv;
	private JButton btPagar;
	private TarjetaDao tD = new TarjetaDao();
	private JButton btnCancelar;
	private JTextField txtPrecio;
	private BigDecimal precio;
	private SolicitanteService ss = new SolicitanteService();
	private ActividadDao aDao = new ActividadDao();

	private boolean pagoRealizado = false;

	/**
	 * Create the frame.
	 */
	public VentanaPagoMatricula(SolicitanteDto solicitante, BigDecimal precio) {
		this.precio = precio;
		setTitle("Ventana de pago");
		this.solicitante = solicitante;

		ss.setSolicitante(solicitante.getDniSolicitantes());
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 496, 355);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setLocationRelativeTo(null);
		setResizable(false);
		setModal(true);

		setContentPane(contentPane);
		contentPane.setLayout(null);
		contentPane.add(getLbTitulo());
		contentPane.add(getLbTitular());
		contentPane.add(getTxTitular());
		contentPane.add(getLbNumero());
		contentPane.add(getTxNumero());
		contentPane.add(getLbFecha());
		contentPane.add(getTxFecha());
		contentPane.add(getLbCvv());
		contentPane.add(getTxCvv());
		contentPane.add(getBtPagar());
		contentPane.add(getBtnCancelar());
		contentPane.add(getTxtPrecio());
	}

	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Introduzca los datos de su tarjeta");
			lbTitulo.setHorizontalAlignment(SwingConstants.CENTER);
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 22));
			lbTitulo.setBounds(10, 10, 472, 27);
		}
		return lbTitulo;
	}

	private JLabel getLbTitular() {
		if (lbTitular == null) {
			lbTitular = new JLabel("Nombre del titular:");
			lbTitular.setFont(new Font("Tahoma", Font.PLAIN, 16));
			lbTitular.setBounds(10, 97, 150, 25);
		}
		return lbTitular;
	}

	private JTextField getTxTitular() {
		if (txTitular == null) {
			txTitular = new JTextField();
			txTitular.setBounds(170, 97, 231, 25);
			txTitular.setColumns(10);
		}
		return txTitular;
	}

	private JLabel getLbNumero() {
		if (lbNumero == null) {
			lbNumero = new JLabel("Número de tarjeta:");
			lbNumero.setFont(new Font("Tahoma", Font.PLAIN, 16));
			lbNumero.setBounds(10, 140, 150, 25);
		}
		return lbNumero;
	}

	private JTextField getTxNumero() {
		if (txNumero == null) {
			txNumero = new JTextField();
			txNumero.setBounds(170, 140, 283, 25);
			txNumero.setColumns(10);
		}
		return txNumero;
	}

	private JLabel getLbFecha() {
		if (lbFecha == null) {
			lbFecha = new JLabel("Fecha de caducidad (MM/AA):");
			lbFecha.setFont(new Font("Tahoma", Font.PLAIN, 16));
			lbFecha.setBounds(10, 180, 230, 25);
		}
		return lbFecha;
	}

	private JTextField getTxFecha() {
		if (txFecha == null) {
			txFecha = new JTextField();
			txFecha.setBounds(250, 180, 68, 25);
			txFecha.setColumns(10);
		}
		return txFecha;
	}

	private JLabel getLbCvv() {
		if (lbCvv == null) {
			lbCvv = new JLabel("CVV:");
			lbCvv.setFont(new Font("Tahoma", Font.PLAIN, 16));
			lbCvv.setBounds(10, 220, 52, 25);
		}
		return lbCvv;
	}

	private JTextField getTxCvv() {
		if (txCvv == null) {
			txCvv = new JTextField();
			txCvv.setBounds(72, 220, 52, 25);
			txCvv.setColumns(10);
		}
		return txCvv;
	}

	private JButton getBtPagar() {
		if (btPagar == null) {
			btPagar = new JButton("Pagar");
			btPagar.setBackground(new Color(0, 128, 0));
			btPagar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					realizarPago();
				}
			});
			btPagar.setFont(new Font("Tahoma", Font.PLAIN, 16));
			btPagar.setBounds(283, 287, 118, 21);
		}
		return btPagar;
	}

	private void realizarPago() {
		String titular = getTxTitular().getText().trim();
		String numero = getTxNumero().getText().trim();
		String fecha = getTxFecha().getText().trim();
		String cvvStr = getTxCvv().getText().trim();

		if (titular.isEmpty() || numero.isEmpty() || fecha.isEmpty() || cvvStr.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Por favor, complete todos los campos.", "Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}
		if (!numero.matches("\\d{16}")) {
			JOptionPane.showMessageDialog(this, "El número de tarjeta debe tener 16 dígitos.", "Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}
		if (!comprobarCaducidad(fecha)) {
			JOptionPane.showMessageDialog(this, "Fecha de caducidad inválida o caducada.", "Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}
		if (!cvvStr.matches("\\d{3}")) {
			JOptionPane.showMessageDialog(this, "El CVV debe tener 3 dígitos.", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		int confirm = JOptionPane.showConfirmDialog(this, "¿Confirmar el pago de la matrícula?", "Confirmar pago",
				JOptionPane.YES_NO_OPTION);
		if (confirm != JOptionPane.YES_OPTION) {
			return;
		}

		int cvv = Integer.parseInt(cvvStr);

		tD.guardarTarjeta(solicitante.getDniSolicitantes(), numero, fecha, cvv, titular);
//		if (caso.equals("nueva")) {
//			ss.crearMatricula(idActividad);
//			mD.actualizarEstadoMatricula(solicitante.getDniSolicitantes(), idActividad, "admitida");
//		} else {
//			ss.registrarMatricula(idActividad, solicitante.getDniSolicitantes());
//		}

		JOptionPane.showMessageDialog(this, "Pago realizado correctamente.\nLa matrícula ha sido confirmada.", "Éxito",
				JOptionPane.INFORMATION_MESSAGE);

		pagoRealizado = true;
		dispose();
	}

	private void cerrarSinPagar() {
//		if (!pagoRealizado) {
//			ss.crearMatricula(idActividad);
//			mD.actualizarEstadoMatricula(solicitante.getDniSolicitantes(), idActividad, "anulada");
//		}
		dispose();
	}

	private boolean comprobarCaducidad(String fecha) {
		if (!fecha.matches("(0[1-9]|1[0-2])/[0-9]{2}")) {
			return false;
		}
		String[] partes = fecha.split("/");
		int mes = Integer.parseInt(partes[0]);
		int año = 2000 + Integer.parseInt(partes[1]);

		YearMonth fechaTarjeta = YearMonth.of(año, mes);
		YearMonth fechaActual = YearMonth.now();

		if (fechaTarjeta.isBefore(fechaActual)) {
			return false;
		}
		return true;
	}

	private JButton getBtnCancelar() {
		if (btnCancelar == null) {
			btnCancelar = new JButton("Cancelar");
			btnCancelar.setBackground(Color.RED);
			btnCancelar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					cerrarSinPagar();
				}
			});
			btnCancelar.setFont(new Font("Tahoma", Font.PLAIN, 16));
			btnCancelar.setBounds(100, 287, 118, 21);

		}
		return btnCancelar;
	}

	public boolean getIsPagado() {
		return pagoRealizado;
	}

	private JTextField getTxtPrecio() {
		if (txtPrecio == null) {
			txtPrecio = new JTextField();
			txtPrecio.setText(precio.toString() + "€");
			txtPrecio.setEditable(false);
			txtPrecio.setBounds(381, 222, 96, 21);
			txtPrecio.setColumns(10);
		}
		return txtPrecio;
	}
}