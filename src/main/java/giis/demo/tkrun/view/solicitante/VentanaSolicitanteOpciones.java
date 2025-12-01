package giis.demo.tkrun.view.solicitante;

import java.awt.BorderLayout;
import java.awt.Color;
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

	// Objeto de negocio
	private SolicitanteDto solicitante;

	// Componentes visuales (Campos de clase)
	private JPanel panelPrincipal;
	private JPanel panelSuperior;
	private JPanel panelBotones;

	private JLabel lblTitulo;
	private JButton btnCorreo;

	private JButton btnVerHorario;
	private JButton btnMisActividades;
	private JButton btPendientes;
	private JButton btnReservaInstalaciones;
	private JButton btJustificantes;
	private JButton btnSalir;

	/**
	 * Constructor
	 */
	public VentanaSolicitanteOpciones(SolicitanteDto solicitante) {
		this.solicitante = solicitante;

		setTitle("Panel del Solicitante");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 500, 500);
		setLocationRelativeTo(null);

		setContentPane(getPanelPrincipal());
	}

	private JPanel getPanelPrincipal() {
		if (panelPrincipal == null) {
			panelPrincipal = new JPanel();
			panelPrincipal.setBorder(new EmptyBorder(10, 10, 10, 10));
			panelPrincipal.setLayout(new BorderLayout(0, 15));

			panelPrincipal.add(getPanelSuperior(), BorderLayout.NORTH);
			panelPrincipal.add(getPanelBotones(), BorderLayout.CENTER);
		}
		return panelPrincipal;
	}

	private JPanel getPanelSuperior() {
		if (panelSuperior == null) {
			panelSuperior = new JPanel();
			panelSuperior.setLayout(new BorderLayout(10, 0));
			panelSuperior.add(getLblTitulo(), BorderLayout.CENTER);
			panelSuperior.add(getBtnCorreo(), BorderLayout.EAST);
		}
		return panelSuperior;
	}

	private JLabel getLblTitulo() {
		if (lblTitulo == null) {
			lblTitulo = new JLabel("Bienvenido, " + solicitante.getNombre());
			lblTitulo.setHorizontalAlignment(SwingConstants.LEFT);
			lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
		}
		return lblTitulo;
	}

	private JButton getBtnCorreo() {
		if (btnCorreo == null) {
			btnCorreo = new JButton("Correo");
			btnCorreo.setBackground(new Color(240, 248, 255));
			btnCorreo.setFont(new Font("Tahoma", Font.PLAIN, 14));
			btnCorreo.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					new VentanaSolicitanteAutentificacionCorreo(solicitante).setVisible(true);
				}
			});
		}
		return btnCorreo;
	}

	private JPanel getPanelBotones() {
		if (panelBotones == null) {
			panelBotones = new JPanel();

			panelBotones.setLayout(new GridLayout(6, 1, 10, 10));

			panelBotones.add(getBtnVerHorario());
			panelBotones.add(getBtnMisActividades());
			panelBotones.add(getBtPendientes());
			panelBotones.add(getBtnReservaInstalaciones());
			panelBotones.add(getBtJustificantes());
			panelBotones.add(getBtnSalir());
		}
		return panelBotones;
	}

	private JButton getBtnVerHorario() {
		if (btnVerHorario == null) {
			btnVerHorario = new JButton("Ver horario trimestral");
			btnVerHorario.setFont(new Font("Tahoma", Font.PLAIN, 16));
			btnVerHorario.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					new VentanaSolicitanteHorarios(solicitante).setVisible(true);
				}
			});
		}
		return btnVerHorario;
	}

	private JButton getBtnMisActividades() {
		if (btnMisActividades == null) {
			btnMisActividades = new JButton("Ver mis actividades");
			btnMisActividades.setFont(new Font("Tahoma", Font.PLAIN, 16));
			btnMisActividades.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					new VentanaMisActividades(solicitante).setVisible(true);
				}
			});
		}
		return btnMisActividades;
	}

	private JButton getBtPendientes() {
		if (btPendientes == null) {
			btPendientes = new JButton("Pendientes");
			btPendientes.setFont(new Font("Tahoma", Font.PLAIN, 16));
			btPendientes.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					new VentanaSolicitantePendientes(solicitante).setVisible(true);
				}
			});
		}
		return btPendientes;
	}

	private JButton getBtnReservaInstalaciones() {
		if (btnReservaInstalaciones == null) {
			btnReservaInstalaciones = new JButton("Reservar Instalacion");
			btnReservaInstalaciones.setFont(new Font("Tahoma", Font.PLAIN, 16));
			btnReservaInstalaciones.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					new VentanaSolicitanteReservaInstalacion(solicitante).setVisible(true);
				}
			});
		}
		return btnReservaInstalaciones;
	}

	private JButton getBtJustificantes() {
		if (btJustificantes == null) {
			btJustificantes = new JButton("Mis Justificantes");
			btJustificantes.setFont(new Font("Tahoma", Font.PLAIN, 16));
			btJustificantes.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					new VentanaSolicitanteJustificante(solicitante).setVisible(true);
				}
			});
		}
		return btJustificantes;
	}

	private JButton getBtnSalir() {
		if (btnSalir == null) {
			btnSalir = new JButton("Cerrar sesión");
			btnSalir.setFont(new Font("Tahoma", Font.PLAIN, 16));
			btnSalir.addActionListener(e -> dispose());
		}
		return btnSalir;
	}
}