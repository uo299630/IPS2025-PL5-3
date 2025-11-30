package giis.demo.tkrun.view.solicitante;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.SolicitanteService;

/**
 * Ventana principal del administrador. Desde aquí se accede a la planificación
 * de actividades.
 */
public class VentanaSolicitanteReservaInstalacion extends JFrame {
	private static final long serialVersionUID = 1L;
	private SolicitanteDto solicitante;
	private SolicitanteService ss;

	private JLabel lbTitulo;
	private JLabel lbSeleccionInstalacion;
	private JScrollPane scrollInstalaciones;
	private JList<String> listInstalaciones;
	private JLabel lbSeleccionFecha;
	private JComboBox<String> comboFecha;
	private JLabel lbSeleccionHora;
	private JComboBox<String> comboHora;
	private JButton btnReservar;
	private JButton btnSalir;
	private JLabel lbPrecio;
	private JTextField txtPrecio;
	private JLabel lbInfo;

	public VentanaSolicitanteReservaInstalacion(SolicitanteDto solicitante) {
		this.solicitante = solicitante;
		ss = new SolicitanteService();

		setTitle("Reserva puntual de instalación");
		setSize(700, 500);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		getContentPane().setLayout(null);
		getContentPane().add(getLbTitulo());
		getContentPane().add(getLbSeleccionInstalacion());
		getContentPane().add(getScrollInstalaciones());
		getContentPane().add(getLbSeleccionFecha());
		getContentPane().add(getComboFecha());
		getContentPane().add(getLbSeleccionHora());
		getContentPane().add(getComboHora());
		getContentPane().add(getBtnReservar());
		getContentPane().add(getBtnSalir());
		getContentPane().add(getLbPrecio());
		getContentPane().add(getTxtPrecio());
		getContentPane().add(getLbInfo());

		cargarInstalaciones();
		cargarFechas();
	}

	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Reserva instalación", SwingConstants.CENTER);
			lbTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
			lbTitulo.setBounds(120, 20, 450, 40);
		}
		return lbTitulo;
	}

	private JLabel getLbSeleccionInstalacion() {
		if (lbSeleccionInstalacion == null) {
			lbSeleccionInstalacion = new JLabel("Seleccione instalación disponible:");
			lbSeleccionInstalacion.setFont(new Font("Tahoma", Font.PLAIN, 14));
			lbSeleccionInstalacion.setBounds(50, 80, 250, 25);
		}
		return lbSeleccionInstalacion;
	}

	private JScrollPane getScrollInstalaciones() {
		if (scrollInstalaciones == null) {
			scrollInstalaciones = new JScrollPane();
			scrollInstalaciones.setBounds(50, 140, 270, 150);
			scrollInstalaciones.setViewportView(getListInstalaciones());
		}
		return scrollInstalaciones;
	}

	private JList<String> getListInstalaciones() {
		if (listInstalaciones == null) {
			listInstalaciones = new JList<>(new DefaultListModel<>());
			listInstalaciones.setFont(new Font("Monospaced", Font.PLAIN, 13));
			listInstalaciones.addListSelectionListener(e -> {
				if (!e.getValueIsAdjusting()) {
					actualizarHoras();
					actualizaPrecio();
				}
			});
		}
		return listInstalaciones;
	}

	private void actualizaPrecio() {
		String instalacion = listInstalaciones.getSelectedValue();
		double precio = ss.calculatePrecio(instalacion, solicitante.getDniSolicitantes());
		getTxtPrecio().setText(String.valueOf(precio));
	}

	private JLabel getLbSeleccionFecha() {
		if (lbSeleccionFecha == null) {
			lbSeleccionFecha = new JLabel("Seleccione fecha:");
			lbSeleccionFecha.setFont(new Font("Tahoma", Font.PLAIN, 14));
			lbSeleccionFecha.setBounds(360, 110, 150, 25);
		}
		return lbSeleccionFecha;
	}

	private JComboBox<String> getComboFecha() {
		if (comboFecha == null) {
			comboFecha = new JComboBox<>();
			comboFecha.setBounds(360, 140, 200, 25);
			comboFecha.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					actualizarHoras();
				}
			});
		}
		return comboFecha;
	}

	private JLabel getLbSeleccionHora() {
		if (lbSeleccionHora == null) {
			lbSeleccionHora = new JLabel("Seleccione hora disponible:");
			lbSeleccionHora.setFont(new Font("Tahoma", Font.PLAIN, 14));
			lbSeleccionHora.setBounds(360, 190, 200, 25);
		}
		return lbSeleccionHora;
	}

	private JComboBox<String> getComboHora() {
		if (comboHora == null) {
			comboHora = new JComboBox<>();
			comboHora.setBounds(360, 220, 200, 25);
		}
		return comboHora;
	}

	private JButton getBtnReservar() {
		if (btnReservar == null) {
			btnReservar = new JButton("Reservar");
			btnReservar.setBounds(360, 380, 200, 40);
			btnReservar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					realizarReserva();
				}
			});
		}
		return btnReservar;
	}

	private JButton getBtnSalir() {
		if (btnSalir == null) {
			btnSalir = new JButton("Cerrar sesión");
			btnSalir.setBounds(50, 380, 200, 40);
			btnSalir.addActionListener(e -> dispose());
		}
		return btnSalir;
	}

	private void cargarInstalaciones() {
		List<String> instalaciones = ss.getInstalacionesDisponibles();
		DefaultListModel<String> model = (DefaultListModel<String>) listInstalaciones.getModel();
		model.clear();
		for (String i : instalaciones) {
			model.addElement(i);
		}
	}

	private void cargarFechas() {
		List<String> fechas = ss.getFechasDisponibles();
		comboFecha.setModel(new DefaultComboBoxModel<>(fechas.toArray(new String[0])));
	}

	private void actualizarHoras() {
		String instalacion = listInstalaciones.getSelectedValue();
		String fecha = (String) comboFecha.getSelectedItem();
		if (instalacion != null && fecha != null) {
			List<String> horas = ss.getHorasDisponibles(instalacion, fecha);
			comboHora.setModel(new DefaultComboBoxModel<>(horas.toArray(new String[0])));
		}
	}

	private void realizarReserva() {
		String instalacion = listInstalaciones.getSelectedValue();
		String fecha = (String) comboFecha.getSelectedItem();
		String hora = (String) comboHora.getSelectedItem();

		if (instalacion == null || fecha == null || hora == null) {
			JOptionPane.showMessageDialog(this, "Seleccione instalación, fecha y hora.", "Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		String result = ss.reservar(solicitante.getDniSolicitantes(), instalacion, fecha, hora);

		switch (result) {
		case "hora_pasada":
			JOptionPane.showMessageDialog(this, "La hora seleccionada ya paso");
			break;
		case "ok":
			String[] opciones = { "Pagar", "Cancelar" };
			int opcion = JOptionPane.showOptionDialog(null, "Realice el pago para confirmar la matrícula",
					"Confirmar pago", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opciones,
					opciones[0]);

			if (opcion == 0) {
				
				VentanaPagoMatricula vp = new VentanaPagoMatricula(solicitante, new BigDecimal(getTxtPrecio().getText()));
				vp.setVisible(true);
				if (vp.getIsPagado()) {
					ss.crearReserva(solicitante.getDniSolicitantes(), instalacion, fecha, hora);
					JOptionPane.showMessageDialog(this, "Reserva realizada con éxito.");
					actualizarHoras();
				} else {
					JOptionPane.showMessageDialog(null, "Proceso cancelado");
				}

			} else {
				JOptionPane.showMessageDialog(null, "Proceso cancelado");
			}
			break;
		case "2horas_seguidas":
			JOptionPane.showMessageDialog(this, "No puede reservar dos horas seguidas la misma sala");
			break;
		default:
			JOptionPane.showMessageDialog(this, "No se pudo realizar la reserva.");
		}
	}

	private JLabel getLbPrecio() {
		if (lbPrecio == null) {
			lbPrecio = new JLabel("Precio:");
			lbPrecio.setBounds(360, 280, 64, 25);
		}
		return lbPrecio;
	}

	private JTextField getTxtPrecio() {
		if (txtPrecio == null) {
			txtPrecio = new JTextField();
			txtPrecio.setEditable(false);
			txtPrecio.setBounds(411, 280, 114, 25);
			txtPrecio.setColumns(10);
		}
		return txtPrecio;
	}

	private JLabel getLbInfo() {
		if (lbInfo == null) {
			lbInfo = new JLabel("Formato: Sala;idSala");
			lbInfo.setBounds(50, 110, 150, 12);
		}
		return lbInfo;
	}
}
