package giis.demo.tkrun.view.solicitante;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import giis.demo.tkrun.model.CorreoDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.CorreoService;

public class VentanaSolicitanteCorreo extends JFrame {

	private static final long serialVersionUID = 1L;

	// Modelos y Servicios
	private SolicitanteDto solicitante;
	private CorreoService correoService;

	// Componentes UI
	private JPanel panelPrincipal;
	private JLabel lbTitulo;
	private JScrollPane scrollPaneCorreos;
	private JTable tableCorreos;
	private DefaultTableModel modelCorreos;
	private JPanel panelBotones;
	private JButton btVer;
	private JButton btMarcarLeido;
	private JButton btEliminar;
	private JButton btVolver;

	/**
	 * Constructor
	 */
	public VentanaSolicitanteCorreo(SolicitanteDto solicitante) {
		this.solicitante = solicitante;
		this.correoService = new CorreoService();
		setTitle("Bandeja de Entrada - " + solicitante.getNombre());
		setSize(800, 500);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		setContentPane(getPanelPrincipal());

		cargarCorreos();
	}

	private JPanel getPanelPrincipal() {
		if (panelPrincipal == null) {
			panelPrincipal = new JPanel();
			panelPrincipal.setBorder(new EmptyBorder(10, 10, 10, 10));
			panelPrincipal.setLayout(new BorderLayout(0, 10));

			panelPrincipal.add(getLbTitulo(), BorderLayout.NORTH);
			panelPrincipal.add(getScrollPaneCorreos(), BorderLayout.CENTER);
			panelPrincipal.add(getPanelBotones(), BorderLayout.SOUTH);
		}
		return panelPrincipal;
	}

	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Mis Correos", SwingConstants.CENTER);
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
		}
		return lbTitulo;
	}

	private JScrollPane getScrollPaneCorreos() {
		if (scrollPaneCorreos == null) {
			scrollPaneCorreos = new JScrollPane();
			scrollPaneCorreos.setViewportView(getTableCorreos());
		}
		return scrollPaneCorreos;
	}

	private JTable getTableCorreos() {
		if (tableCorreos == null) {
			// Columnas: Asunto, Fecha, Estado y ID (Oculto)
			String[] columnas = { "Asunto", "Fecha", "Estado", "ID" };

			modelCorreos = new DefaultTableModel(columnas, 0) {
				private static final long serialVersionUID = 1L;

				@Override
				public boolean isCellEditable(int row, int column) {
					return false;
				}
			};

			tableCorreos = new JTable(modelCorreos);
			tableCorreos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
			tableCorreos.setFont(new Font("Tahoma", Font.PLAIN, 14));
			tableCorreos.setRowHeight(25);

			tableCorreos.getColumnModel().getColumn(3).setMinWidth(0);
			tableCorreos.getColumnModel().getColumn(3).setMaxWidth(0);
			tableCorreos.getColumnModel().getColumn(3).setWidth(0);

			tableCorreos.addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent e) {
					if (e.getClickCount() == 2) {
						verCorreo();
					}
				}
			});
		}
		return tableCorreos;
	}

	private JPanel getPanelBotones() {
		if (panelBotones == null) {
			panelBotones = new JPanel();
			panelBotones.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

			panelBotones.add(getBtVer());
			panelBotones.add(getBtMarcarLeido());
			panelBotones.add(getBtEliminar());
			panelBotones.add(getBtVolver());
		}
		return panelBotones;
	}

	private JButton getBtVer() {
		if (btVer == null) {
			btVer = new JButton("Leer Mensaje");
			btVer.setFont(new Font("Tahoma", Font.BOLD, 14));
			btVer.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					verCorreo();
				}
			});
		}
		return btVer;
	}

	private JButton getBtMarcarLeido() {
		if (btMarcarLeido == null) {
			btMarcarLeido = new JButton("Marcar como Leído");
			btMarcarLeido.setFont(new Font("Tahoma", Font.PLAIN, 14));
			btMarcarLeido.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					marcarLeido();
				}
			});
		}
		return btMarcarLeido;
	}

	private JButton getBtEliminar() {
		if (btEliminar == null) {
			btEliminar = new JButton("Eliminar");
			btEliminar.setForeground(Color.RED);
			btEliminar.setFont(new Font("Tahoma", Font.PLAIN, 14));
			btEliminar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					eliminar();
				}
			});
		}
		return btEliminar;
	}

	private JButton getBtVolver() {
		if (btVolver == null) {
			btVolver = new JButton("Volver");
			btVolver.setFont(new Font("Tahoma", Font.PLAIN, 14));
			btVolver.addActionListener(e -> dispose());
		}
		return btVolver;
	}

	private void cargarCorreos() {
		modelCorreos.setRowCount(0);

		List<CorreoDto> lista = correoService.getCorreosPorSolicitante(solicitante.getDniSolicitantes());

		for (CorreoDto c : lista) {

			String estado = "";
			if (c.isLeido()) {
				estado = "Leido";
			} else {
				estado = "Sin leer";
			}

			modelCorreos.addRow(new Object[] { c.getAsunto(), c.getFechaEnvio(), estado, c.getIdCorreo() });
		}
	}

	private void verCorreo() {
		int row = tableCorreos.getSelectedRow();
		if (row == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un correo para leer.");
			return;
		}

		int idCorreo = (int) modelCorreos.getValueAt(row, 3);
		CorreoDto correo = correoService.getCorreoPorId(idCorreo);

		if (correo == null)
			return;
		JOptionPane.showMessageDialog(this, correo.getMensaje(), correo.getAsunto(), JOptionPane.INFORMATION_MESSAGE);
		if (!correo.isLeido()) {
			correoService.marcarCorreoLeido(idCorreo);
			cargarCorreos();
		}
	}

	private void marcarLeido() {
		int row = tableCorreos.getSelectedRow();
		if (row == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un correo.");
			return;
		}

		int idCorreo = (int) modelCorreos.getValueAt(row, 3);
		correoService.marcarCorreoLeido(idCorreo);
		cargarCorreos();
	}

	private void eliminar() {
		int row = tableCorreos.getSelectedRow();
		if (row == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un correo para eliminar.");
			return;
		}

		int confirm = JOptionPane.showConfirmDialog(this, "¿Estás seguro de borrar este correo? No podrás recuperarlo.",
				"Borrar Correo", JOptionPane.YES_NO_OPTION);

		if (confirm == JOptionPane.YES_OPTION) {
			int idCorreo = (int) modelCorreos.getValueAt(row, 3);
			correoService.eliminarCorreo(idCorreo);

			cargarCorreos();
		}
	}
}