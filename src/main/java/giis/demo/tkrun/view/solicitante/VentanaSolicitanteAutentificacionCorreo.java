package giis.demo.tkrun.view.solicitante;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.CorreoService;

public class VentanaSolicitanteAutentificacionCorreo extends JDialog {

	private static final long serialVersionUID = 1L;

	private SolicitanteDto solicitante;
	private CorreoService correoService = new CorreoService();

	private JPanel contentPane;
	private JLabel lbTitulo;
	private JLabel lbUsuario;
	private JTextField txUsuario;
	private JLabel lbPassword;
	private JPasswordField txPassword;
	private JButton btEntrar;
	private JButton btnCancelar;

	/**
	 * Create the dialog.
	 */
	public VentanaSolicitanteAutentificacionCorreo(SolicitanteDto solicitante) {
		this.solicitante = solicitante;

		setTitle("Autenticación requerida");
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 450, 260);
		setLocationRelativeTo(null);
		setModal(true);
		setResizable(false);

		setContentPane(getContentPane());
	}

	public JPanel getContentPane() {
		if (contentPane == null) {
			contentPane = new JPanel();
			contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
			contentPane.setLayout(null);
			contentPane.add(getLbTitulo());
			contentPane.add(getLbUsuario());
			contentPane.add(getTxUsuario());
			contentPane.add(getLbPassword());
			contentPane.add(getTxPassword());
			contentPane.add(getBtEntrar());
			contentPane.add(getBtnCancelar());
		}
		return contentPane;
	}

	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Acceso al Buzón de Correos");
			lbTitulo.setHorizontalAlignment(SwingConstants.CENTER);
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
			lbTitulo.setBounds(10, 10, 416, 27);
		}
		return lbTitulo;
	}

	private JLabel getLbUsuario() {
		if (lbUsuario == null) {
			lbUsuario = new JLabel("Correo:");
			lbUsuario.setFont(new Font("Tahoma", Font.PLAIN, 16));
			lbUsuario.setBounds(30, 70, 130, 25);
		}
		return lbUsuario;
	}

	private JTextField getTxUsuario() {
		if (txUsuario == null) {
			txUsuario = new JTextField();
			txUsuario.setBounds(170, 70, 200, 25);
			txUsuario.setColumns(10);
		}
		return txUsuario;
	}

	private JLabel getLbPassword() {
		if (lbPassword == null) {
			lbPassword = new JLabel("Contraseña:");
			lbPassword.setFont(new Font("Tahoma", Font.PLAIN, 16));
			lbPassword.setBounds(30, 115, 130, 25);
		}
		return lbPassword;
	}

	private JPasswordField getTxPassword() {
		if (txPassword == null) {
			txPassword = new JPasswordField();
			txPassword.setBounds(170, 115, 200, 25);
		}
		return txPassword;
	}

	private JButton getBtEntrar() {
		if (btEntrar == null) {
			btEntrar = new JButton("Entrar");
			btEntrar.setBackground(new Color(0, 128, 0));
			btEntrar.setForeground(Color.WHITE);
			btEntrar.setFont(new Font("Tahoma", Font.PLAIN, 16));
			btEntrar.setBounds(252, 170, 118, 30);
			btEntrar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					autenticar();
				}
			});
		}
		return btEntrar;
	}

	private JButton getBtnCancelar() {
		if (btnCancelar == null) {
			btnCancelar = new JButton("Cancelar");
			btnCancelar.setBackground(Color.RED);
			btnCancelar.setForeground(Color.WHITE);
			btnCancelar.setFont(new Font("Tahoma", Font.PLAIN, 16));
			btnCancelar.setBounds(60, 170, 118, 30);
			btnCancelar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					dispose();
				}
			});
		}
		return btnCancelar;
	}

	private void autenticar() {
		String correo = getTxUsuario().getText().trim();
		String pass = new String(getTxPassword().getPassword());

		if (correo.isEmpty() || pass.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Por favor, complete todos los campos.", "Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		boolean valido = correoService.checkUserPassword(correo, pass, solicitante.getDniSolicitantes());

		if (valido) {
			dispose();
			new VentanaSolicitanteCorreo(solicitante).setVisible(true);
		} else {
			JOptionPane.showMessageDialog(this, "Algun campo incorrecto.", "Error de acceso",
					JOptionPane.ERROR_MESSAGE);
			getTxPassword().setText("");
		}
	}
}