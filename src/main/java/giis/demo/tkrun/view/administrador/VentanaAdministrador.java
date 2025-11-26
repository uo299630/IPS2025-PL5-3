
package giis.demo.tkrun.view.administrador;

import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;


/**
 * Ventana principal del administrador. Desde aquí se accede a la planificación
 * de actividades.
 */
public class VentanaAdministrador extends JFrame {
	private static final long serialVersionUID = 1L;

	public VentanaAdministrador() {
		setTitle("Panel de Administración");
		setSize(900, 590);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(3, 1, 10, 10));

		JLabel lblTitulo = new JLabel("Menú de Administrador", SwingConstants.CENTER);
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

		JButton btnReservar = new JButton("Reservar instalaciones");

		JButton btnPlanificar = new JButton("Planificar trimestre");
		JButton btnSalir = new JButton("Cerrar sesión");

		btnReservar.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				new VentanaReservarInstalaciones().setVisible(true);
			}
		});

		btnPlanificar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new VentanaPlanificarTrimestre().setVisible(true);
			}
		});

		btnSalir.addActionListener(e -> dispose());

		panel.add(lblTitulo);

		JButton btnPublicarActividades = new JButton("Publicar Actividades para un Trimestre");
		btnPublicarActividades.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				new VentanaPublicarActividadesTrimestre().setVisible(true);

			}
		});
		panel.add(btnReservar);

		JButton btnEstadoSolicitante = new JButton("Ver estado de solicitantes");
		btnEstadoSolicitante.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				new VentanaEstadoSolicitante().setVisible(true);
			}
		});
		panel.add(btnEstadoSolicitante);
		panel.add(btnPublicarActividades);

		JButton btnAnularMatricula = new JButton("Anular Matricula");
		btnAnularMatricula.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				new VentanaAnularMatricula().setVisible(true);

			}
		});
		panel.add(btnAnularMatricula);
		panel.add(btnPlanificar);
		
		JButton btPlanificar = new JButton("Planificar Actividad");
		btPlanificar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new VentanaPlanificarActividad().setVisible(true);
			}
		});
		panel.add(btPlanificar);
		
		JButton btCancelarActividades = new JButton("CancelarActividades");
		btCancelarActividades.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new VentanaCancelarActividades().setVisible(true);
			}
		});
		panel.add(btCancelarActividades);
		
		JButton AsignarMonitor = new JButton("Asignar Monitor");
		AsignarMonitor.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new VentanaAsignarMonitor().setVisible(true);
			}
		});
		panel.add(AsignarMonitor);
		
		JButton horario = new JButton("Horario");
		horario.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new VentanaHorarioAdministrador().setVisible(true);
			}
		});
		panel.add(horario);
		
		panel.add(btnSalir);

		getContentPane().add(panel);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new VentanaAdministrador().setVisible(true));
	}
}