package giis.demo.tkrun.view.monitor;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.MonitorDto;
import giis.demo.tkrun.service.MonitorDao;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

import java.awt.Font;
import javax.swing.SwingConstants;
import javax.swing.JTextField;
import java.awt.GridLayout;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class VentanaMonitor extends JFrame {
	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane;
	private JLabel lbTitulo;
	private JLabel lbDni;
	private JTextField txDni;
	private JPanel pnOpciones;
	private JButton btCancelar;
	private JButton btIniciarSesion;
	
	private MonitorDao mD = new MonitorDao();

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					VentanaMonitor frame = new VentanaMonitor();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public VentanaMonitor() {
		setTitle("Panel del Monitor");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 575, 313);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setLocationRelativeTo(null);

		setContentPane(contentPane);
		contentPane.setLayout(null);
		contentPane.add(getLbTitulo());
		contentPane.add(getLbDni());
		contentPane.add(getTxDni());
		contentPane.add(getPnOpciones());
	}
	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Menu del Monitor");
			lbTitulo.setHorizontalAlignment(SwingConstants.CENTER);
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 24));
			lbTitulo.setBounds(0, 10, 548, 70);
		}
		return lbTitulo;
	}
	private JLabel getLbDni() {
		if (lbDni == null) {
			lbDni = new JLabel("Introduzca su DNI");
			lbDni.setHorizontalAlignment(SwingConstants.CENTER);
			lbDni.setFont(new Font("Tahoma", Font.PLAIN, 18));
			lbDni.setBounds(10, 122, 253, 23);
		}
		return lbDni;
	}
	private JTextField getTxDni() {
		if (txDni == null) {
			txDni = new JTextField();
			txDni.setBounds(274, 122, 167, 23);
			txDni.setColumns(10);
		}
		return txDni;
	}
	private JPanel getPnOpciones() {
		if (pnOpciones == null) {
			pnOpciones = new JPanel();
			pnOpciones.setBounds(10, 193, 538, 70);
			pnOpciones.setLayout(new GridLayout(1, 2, 0, 0));
			pnOpciones.add(getBtCancelar());
			pnOpciones.add(getBtIniciarSesion());
		}
		return pnOpciones;
	}
	private JButton getBtCancelar() {
		if (btCancelar == null) {
			btCancelar = new JButton("Cancelar");
			btCancelar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					dispose();
				}
			});
			btCancelar.setFont(new Font("Tahoma", Font.PLAIN, 18));
		}
		return btCancelar;
	}
	private JButton getBtIniciarSesion() {
		if (btIniciarSesion == null) {
			btIniciarSesion = new JButton("Iniciar Sesión");
			btIniciarSesion.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					comprobarDni();
				}
			});
			btIniciarSesion.setFont(new Font("Tahoma", Font.PLAIN, 18));
		}
		return btIniciarSesion;
	}
	
	private void comprobarDni() {
		String dni = getTxDni().getText();
		if(dni.isEmpty() || dni.isBlank()) {
			JOptionPane.showMessageDialog(this, "Por favor, introduzca su DNI.", "Campo vacío", JOptionPane.WARNING_MESSAGE);
			return;
		}
		
		MonitorDto monitor = mD.findByDni(dni);
		if(monitor!=null) {
			new VentanaMonitorOpciones(monitor).setVisible(true);
		}
		else {
			JOptionPane.showMessageDialog(this, "El DNI introducido no está registrado o está inactivo.", "Acceso denegado", JOptionPane.ERROR_MESSAGE);
		}
	}
}
