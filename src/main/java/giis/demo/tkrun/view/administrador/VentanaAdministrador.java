package giis.demo.tkrun.view.administrador;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Ventana principal del administrador. Desde aquí se accede a la planificación
 * de actividades.
 */
public class VentanaAdministrador extends JFrame {
	private static final long serialVersionUID = 1L;

	public VentanaAdministrador() {
		// Configuración de la ventana
		setTitle("Panel de Administración");
		setSize(900, 600);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		// Panel principal con BoxLayout (vertical)
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
		mainPanel.setBackground(new Color(255, 255, 255)); // Fondo blanco

		// Título
		JPanel panelTitulo = new JPanel();
		JLabel lblTitulo = new JLabel("Menú de Administrador", SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
		lblTitulo.setForeground(new Color(0, 102, 204)); // Color azul
		panelTitulo.add(lblTitulo);
		panelTitulo.setBackground(new Color(240, 240, 240)); // Fondo gris claro

		// Panel de Gestión de Actividades
		JPanel panelActividades = createPanel("Gestión de Actividades", new Color(245, 245, 245));
		panelActividades.setLayout(new GridLayout(4, 1, 10, 10));
		addButtonToPanel(panelActividades, "Publicar Actividades para un Trimestre", new Color(0, 122, 204),
				e -> new VentanaPublicarActividadesTrimestre().setVisible(true));
		addButtonToPanel(panelActividades, "Planificar trimestre", new Color(0, 122, 204),
				e -> new VentanaPlanificarTrimestre().setVisible(true));
		addButtonToPanel(panelActividades, "Planificar Actividad", new Color(0, 122, 204),
				e -> new VentanaPlanificarActividad().setVisible(true));
		addButtonToPanel(panelActividades, "Cancelar Actividades", new Color(0, 122, 204),
				e -> new VentanaCancelarActividades().setVisible(true));

		// Panel de Gestión de Matrículas
		JPanel panelMatriculas = createPanel("Gestión de Matrículas", new Color(245, 245, 245));
		panelMatriculas.setLayout(new GridLayout(3, 1, 10, 10));
		addButtonToPanel(panelMatriculas, "Ver Estado de Solicitantes", new Color(0, 122, 204),
				e -> new VentanaEstadoSolicitante().setVisible(true));
		addButtonToPanel(panelMatriculas, "Anular Matrícula", new Color(0, 122, 204),
				e -> new VentanaAnularMatricula().setVisible(true));
		addButtonToPanel(panelMatriculas, "Generar Justificante", new Color(0, 122, 204),
				e -> new VentanaGenerarJustificante().setVisible(true));

		// Panel de Gestión de Monitores
		JPanel panelMonitores = createPanel("Gestión de Monitores", new Color(245, 245, 245));
		panelMonitores.setLayout(new GridLayout(1, 1, 10, 10));
		addButtonToPanel(panelMonitores, "Asignar Monitor", new Color(0, 122, 204),
				e -> new VentanaAsignarMonitor().setVisible(true));
		// Panel de Notificaciones
		JPanel panelNotificaciones = createPanel("Notificaciones", new Color(245, 245, 245));
		panelNotificaciones.setLayout(new GridLayout(3, 1, 10, 10));
		addButtonToPanel(panelNotificaciones, "Notificar Actividades", new Color(0, 122, 204),
				e -> new VentanaNotificacionActividades().setVisible(true));
		addButtonToPanel(panelNotificaciones, "Notificar Cancelaciones", new Color(0, 122, 204),
				e -> new VentanaNotificacionCancelaciones().setVisible(true));
		addButtonToPanel(panelNotificaciones, "Solicitudes Reserva", new Color(0, 122, 204),
				e -> new VentanaSolicitudesReserva().setVisible(true));

		// Panel de Acciones Administrativas
		JPanel panelAcciones = createPanel("Acciones Administrativas", new Color(245, 245, 245));
		panelAcciones.setLayout(new GridLayout(1, 1, 10, 10));
		addButtonToPanel(panelAcciones, "Horario", new Color(0, 122, 204),
				e -> new VentanaHorarioAdministrador().setVisible(true));
		addButtonToPanel(panelAcciones, "Cerrar sesión", new Color(255, 69, 0), e -> dispose());

		// Panel de Contenido (agregar todos los paneles)
		mainPanel.add(panelTitulo);
		mainPanel.add(panelActividades);
		mainPanel.add(panelMatriculas);
		mainPanel.add(panelMonitores);
		mainPanel.add(panelNotificaciones);
		mainPanel.add(panelAcciones);

		// Agregar el panel principal a la ventana
		getContentPane().add(mainPanel);

		setVisible(true);
	}

	// Crear un panel con título y color de fondo
	private JPanel createPanel(String title, Color color) {
		JPanel panel = new JPanel();
		panel.setBorder(BorderFactory.createTitledBorder(title));
		panel.setBackground(color);
		return panel;
	}

	// Agregar un botón con color de fondo a un panel
	private void addButtonToPanel(JPanel panel, String text, Color bgColor, ActionListener listener) {
		JButton button = new JButton(text);
		button.setFont(new Font("Tahoma", Font.PLAIN, 14));
		button.setBackground(bgColor);
		button.setForeground(Color.WHITE); // Texto blanco
		button.setFocusPainted(false); // Quitar el borde cuando el botón tiene
		// foco
		button.addActionListener(listener);
		panel.add(button);
	}
}