package giis.demo.tkrun.view;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.service.SolicitanteDao;
import giis.demo.tkrun.model.SolicitanteDto;

import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import java.awt.Font;
import javax.swing.JTextField;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class VentanaSolicitante extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JLabel lbTitulo;
	private JLabel lbDni;
	private JPanel panel;
	private JButton btnSalir;
	private JButton btnIniciarSesion;
	private JTextField txDni;
	
	private SolicitanteDao sD = new SolicitanteDao();

//	/**
//	 * Launch the application.
//	 */
//	public static void main(String[] args) {
//		EventQueue.invokeLater(new Runnable() {
//			public void run() {
//				try {
//					VentanaSolicitante frame = new VentanaSolicitante();
//					frame.setVisible(true);
//				} catch (Exception e) {
//					e.printStackTrace();
//				}
//			}
//		});
//	}

	/**
	 * Create the frame.
	 */
	public VentanaSolicitante() {
		setTitle("Panel de Solicitante");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 575, 313);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setLocationRelativeTo(null);

		setContentPane(contentPane);
		contentPane.setLayout(null);
		contentPane.add(getLbTitulo());
		contentPane.add(getLbDni());
		contentPane.add(getPanel());
		contentPane.add(getTxDni());
	}
	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Menu de Solicitante");
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 24));
			lbTitulo.setHorizontalAlignment(SwingConstants.CENTER);
			lbTitulo.setBounds(0, 10, 548, 70);
		}
		return lbTitulo;
	}
	private JLabel getLbDni() {
		if (lbDni == null) {
			lbDni = new JLabel("Introduzca su DNI:");
			lbDni.setFont(new Font("Tahoma", Font.PLAIN, 18));
			lbDni.setHorizontalAlignment(SwingConstants.CENTER);
			lbDni.setBounds(10, 122, 253, 23);
		}
		return lbDni;
	}
	private JPanel getPanel() {
		if (panel == null) {
			panel = new JPanel();
			panel.setBounds(10, 193, 538, 70);
			panel.setLayout(new GridLayout(1, 2, 0, 0));
			panel.add(getBtnSalir());
			panel.add(getBtnIniciarSesion());
		}
		return panel;
	}
	private JButton getBtnSalir() {
		if (btnSalir == null) {
			btnSalir = new JButton("Cancelar");
			btnSalir.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					dispose();
				}
			});
			btnSalir.setFont(new Font("Tahoma", Font.PLAIN, 18));
		}
		return btnSalir;
	}
	private JButton getBtnIniciarSesion() {
		if (btnIniciarSesion == null) {
			btnIniciarSesion = new JButton("Iniciar sesión");
			btnIniciarSesion.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					comprobarDni();
				}
			});
			btnIniciarSesion.setFont(new Font("Tahoma", Font.PLAIN, 18));
		}
		return btnIniciarSesion;
	}
	
	private void comprobarDni() {
		String dni = getTxDni().getText();
		if(dni.isEmpty() || dni.isBlank()) {
			JOptionPane.showMessageDialog(this, "Por favor, introduzca su DNI.", "Campo vacío", JOptionPane.WARNING_MESSAGE);
			return;
		}
		
		SolicitanteDto solicitante = sD.findByDni(dni);
		if(solicitante!=null) {
			JOptionPane.showMessageDialog(this,
                    "Bienvenido/a, " + solicitante.getNombre() + " " + solicitante.getApellido(),
                    "Acceso concedido", JOptionPane.INFORMATION_MESSAGE);
			
			new VentanaSolicitanteOpciones(solicitante).setVisible(true);
		}
		else {
			JOptionPane.showMessageDialog(this, "El DNI introducido no está registrado o está inactivo.", "Acceso denegado", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	private JTextField getTxDni() {
		if (txDni == null) {
			txDni = new JTextField();
			txDni.setBounds(274, 122, 167, 23);
			txDni.setColumns(10);
		}
		return txDni;
	}
}
