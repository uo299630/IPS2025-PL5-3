package giis.demo.tkrun.view.solicitante;

import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.SolicitanteDto;

public class VentanaSolicitanteOpciones extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	public VentanaSolicitanteOpciones(SolicitanteDto solicitante) {
		setTitle("Panel del Solicitante");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 500, 403);
		setLocationRelativeTo(null);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
		contentPane.setLayout(new GridLayout(7, 1, 10, 10));
		setContentPane(contentPane);

		JLabel lblTitulo = new JLabel("Bienvenido, " + solicitante.getNombre());
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
		contentPane.add(lblTitulo);

		JButton btnVerHorario = new JButton("Ver horario trimestral");
		btnVerHorario.setFont(new Font("Tahoma", Font.PLAIN, 16));
		btnVerHorario.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new VentanaSolicitanteHorarios(solicitante).setVisible(true);
			}
		});
		contentPane.add(btnVerHorario);

		JButton btnMisActividades = new JButton("Ver mis actividades");
		btnMisActividades.setFont(new Font("Tahoma", Font.PLAIN, 16));
		btnMisActividades.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new VentanaMisActividades(solicitante).setVisible(true);
			}
		});
		contentPane.add(btnMisActividades);

		JButton btnSalir = new JButton("Cerrar sesión");
		btnSalir.setFont(new Font("Tahoma", Font.PLAIN, 16));
		btnSalir.addActionListener(e -> dispose());

		JButton btPendientes = new JButton("Pendientes");
		btPendientes.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new VentanaSolicitantePendientes(solicitante).setVisible(true);
			}
		});
		btPendientes.setFont(new Font("Tahoma", Font.PLAIN, 16));
		contentPane.add(btPendientes);

		JButton ReservaInstalaciones = new JButton("Reservar Instalacion");
		ReservaInstalaciones.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new VentanaSolicitanteReservaInstalacion(solicitante).setVisible(true);
			}
		});
		ReservaInstalaciones.setFont(new Font("Tahoma", Font.PLAIN, 16));
		contentPane.add(ReservaInstalaciones);

		JButton btJustificantes = new JButton("Mis Justificantes");
		btJustificantes.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new VentanaSolicitanteJustificante(solicitante).setVisible(true);
			}
		});
		btJustificantes.setFont(new Font("Tahoma", Font.PLAIN, 16));
		contentPane.add(btJustificantes);
		contentPane.add(btnSalir);
	}
}