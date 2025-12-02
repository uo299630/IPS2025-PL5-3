package giis.demo.tkrun.view.administrador;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MatriculaDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.AvisoDao;
import giis.demo.tkrun.service.CorreoService;
import giis.demo.tkrun.service.MatriculaDao;
import giis.demo.tkrun.service.TarjetaDao;

public class VentanaReembolso extends JFrame {
	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private JLabel lbTitulo;
	private JScrollPane spMatriculados;
	private JPanel pnBoton;
	private JTextArea taMatriculados;
	private JButton btReembolsar;
	private ActividadDto a;
	private VentanaCancelarActividades vCA;

	private MatriculaDao mDao = new MatriculaDao();
	private ActividadDao aDao = new ActividadDao();
	private AvisoDao avisoDao = new AvisoDao();
	private TarjetaDao tDao = new TarjetaDao();
	private CorreoService cs = new CorreoService();

	/**
	 * Create the frame.
	 */
	public VentanaReembolso(ActividadDto a, VentanaCancelarActividades vCA) {
		this.a = a;
		this.vCA = vCA;

		setTitle("Reembolso de matriculas");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 451, 391);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setLocationRelativeTo(null);

		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(10, 10));
		contentPane.add(getLbTitulo(), BorderLayout.NORTH);
		contentPane.add(getSpMatriculados(), BorderLayout.CENTER);
		contentPane.add(getPnBoton(), BorderLayout.SOUTH);
	}

	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Matriculados en " + a.getNombre());
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
			lbTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		}
		return lbTitulo;
	}

	private JScrollPane getSpMatriculados() {
		if (spMatriculados == null) {
			spMatriculados = new JScrollPane();
			spMatriculados.setViewportView(getTaMatriculados());
		}
		return spMatriculados;
	}

	private JPanel getPnBoton() {
		if (pnBoton == null) {
			pnBoton = new JPanel();
			pnBoton.add(getBtReembolsar());
		}
		return pnBoton;
	}

	private JTextArea getTaMatriculados() {
		if (taMatriculados == null) {
			taMatriculados = new JTextArea();
			taMatriculados.setFont(new Font("Monospaced", Font.PLAIN, 14));
			taMatriculados.setEditable(false);
			cargarLista();
		}
		return taMatriculados;
	}

	private JButton getBtReembolsar() {
		if (btReembolsar == null) {
			btReembolsar = new JButton("Devolver importes");
			btReembolsar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					realizarReembolsos();
				}
			});
			btReembolsar.setFont(new Font("Tahoma", Font.PLAIN, 16));
		}
		return btReembolsar;
	}

	private void cargarLista() {
		StringBuilder sb = new StringBuilder();
		List<MatriculaDto> matriculados = mDao.listarPorActividadActivas(a.getIdActividad());

		if (matriculados.isEmpty()) {
			sb.append("No hay matriculados.");
		} else {
			for (MatriculaDto m : matriculados) {
				sb.append("DNI: ").append(m.getDniSolicitante()).append(" | Importe: ").append(m.getPrecio())
						.append(" €\n");
			}
		}
		taMatriculados.setText(sb.toString());
	}

	private void realizarReembolsos() {
		int opcion = JOptionPane.showConfirmDialog(this, "¿Desea cancelar esta actividad y devolver los importes?",
				"Confirmar cancelación", JOptionPane.YES_NO_OPTION);
		if (opcion == JOptionPane.YES_OPTION) {
			List<MatriculaDto> matriculados = mDao.listarPorActividadActivas(a.getIdActividad());
			for (MatriculaDto m : matriculados) {
				String numeroTarjeta = tDao.obtenerTarjetaPorSolicitante(m.getDniSolicitante());
				boolean tieneTarjeta = (numeroTarjeta != null);
				cs.mandarCorreoCancelacionActividadIndividual(m.getDniSolicitante(), a.getNombre(), m.getPrecio(),
						tieneTarjeta);

				if (numeroTarjeta != null) {

					// Simular la devolución
					tDao.simularDevolucion(numeroTarjeta, m.getPrecio().doubleValue());
				} else {

					System.out.println("El solicitante " + m.getDniSolicitante() + " no tiene tarjeta registrada.");
				}
				String mensaje = "La actividad '" + a.getNombre() + "' ha sido cancelada. Importe devuelto";
				avisoDao.crearAvisoCancelacionActividad(m.getIdMatricula(), mensaje);
			}
			aDao.cancelarActividad(a.getIdActividad());
			JOptionPane.showMessageDialog(this,
					"La actividad '" + a.getNombre() + "' ha sido cancelada.\n"
							+ "Se han devuelto los importes a los matriculados.",
					"Actividad cancelada", JOptionPane.INFORMATION_MESSAGE);
			vCA.cargarActividades();
			dispose();
		}
	}
}
