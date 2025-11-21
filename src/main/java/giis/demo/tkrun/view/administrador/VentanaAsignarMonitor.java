package giis.demo.tkrun.view.administrador;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Time;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MonitorDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.MonitorDao;

public class VentanaAsignarMonitor extends JFrame {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private JPanel pnBotones;
	private JPanel pnListados;

	private JButton btnVolver;
	private JButton btnAsignar;

	private JList<ActividadDto> listaActividades;
	private JList<MonitorDto> listaMonitores;

	private MonitorDao mdao = new MonitorDao();
	private ActividadDao adao = new ActividadDao();


	public VentanaAsignarMonitor() {
		setTitle("Asignación de Monitores");
		setResizable(false);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 600, 400);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		contentPane.add(getPnBotones(), BorderLayout.SOUTH);
		contentPane.add(getPnListados(), BorderLayout.CENTER);

		cargarDatos();
	}

	// -------------------------------------------------------------
	// Cargar datos en los JList
	// -------------------------------------------------------------
	private void cargarDatos() {
		List<ActividadDto> actividades = adao.getAllActividadesSinMonitor();
		listaActividades.setListData(actividades.toArray(new ActividadDto[0]));

		List<MonitorDto> monitores = mdao.findAll();
		listaMonitores.setListData(monitores.toArray(new MonitorDto[0]));
	}

	// -------------------------------------------------------------
	// Lógica de asignación y conflictos
	// -------------------------------------------------------------


	private List<ConflictoHorario> obtenerConflictos(Time horaIni, Time horaFin, String dias, String dni) {
		List<ConflictoHorario> conflictos = new java.util.ArrayList<>();

		MonitorDto dto = mdao.findByDni(dni);
		List<ActividadDto> lista = dto.getActividadesQueImparte();

		for (ActividadDto d : lista) {
			if (compartenDia(d.getDias(), dias)) {
				boolean solapan = horaIni.before(d.getHoraFin()) && horaFin.after(d.getHoraIni());
				if (solapan) {
					conflictos.add(new ConflictoHorario(d.getNombre(), d.getDias(), d.getHoraIni(), d.getHoraFin()));
				}
			}
		}

		return conflictos;
	}

	private boolean compartenDia(String dias1, String dias2) {
		String[] arr1 = dias1.split(",");
		String[] arr2 = dias2.split(",");

		for (String d1 : arr1) {
			for (String d2 : arr2) {
				if (d1.trim().equalsIgnoreCase(d2.trim())) {
					return true;
				}
			}
		}
		return false;
	}

	private void asignarMonitorActividad(String dni, int idActividad) {
		mdao.asignarActividad(dni, idActividad);
	}

	// -------------------------------------------------------------
	// Componentes (Botones y Listas)
	// -------------------------------------------------------------
	private JPanel getPnBotones() {
		if (pnBotones == null) {
			pnBotones = new JPanel(new GridLayout(1, 2, 10, 10));
			pnBotones.add(getBtnVolver());
			pnBotones.add(getBtnAsignar());
		}
		return pnBotones;
	}

	private JButton getBtnVolver() {
		if (btnVolver == null) {
			btnVolver = new JButton("Volver");
			btnVolver.addActionListener(e -> dispose());
		}
		return btnVolver;
	}

	private JButton getBtnAsignar() {
		if (btnAsignar == null) {
			btnAsignar = new JButton("Asignar Monitor");

			btnAsignar.addActionListener(e -> {
			    ActividadDto actividad = listaActividades.getSelectedValue();
			    MonitorDto monitor = listaMonitores.getSelectedValue();

			    if (actividad == null || monitor == null) {
			        JOptionPane.showMessageDialog(this, "Debe seleccionar un monitor y una actividad.");
			        return;
			    }

			    List<ConflictoHorario> conflictos = obtenerConflictos(
			            actividad.getHoraIni(),
			            actividad.getHoraFin(),
			            actividad.getDias(),
			            monitor.getDniMonitores()
			    );

			    if (!conflictos.isEmpty()) {
			        VentanaConflictos vc = new VentanaConflictos(conflictos);
			        vc.setVisible(true);
			        return;
			    }

			    asignarMonitorActividad(monitor.getDniMonitores(), actividad.getIdActividad());

			    // Mostrar mensaje de éxito
			    JOptionPane.showMessageDialog(this, 
			        "Monitor " + monitor.getNombre() + " " + monitor.getApellido() + 
			        " asignado a la actividad \"" + actividad.getNombre() + "\" correctamente."
			    );

			    cargarDatos(); // refrescar listas automáticamente
			});
		}
		return btnAsignar;
	}

	private JPanel getPnListados() {
		if (pnListados == null) {
			pnListados = new JPanel(new GridLayout(1, 2, 10, 10));
			pnListados.add(getListaActividades());
			pnListados.add(getListaMonitores());
		}
		return pnListados;
	}

	private JList<ActividadDto> getListaActividades() {
		if (listaActividades == null) {
			listaActividades = new JList<>();
			listaActividades.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		}
		return listaActividades;
	}

	private JList<MonitorDto> getListaMonitores() {
		if (listaMonitores == null) {
			listaMonitores = new JList<>();
			listaMonitores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		}
		return listaMonitores;
	}

	// -------------------------------------------------------------
	// Ventana para mostrar conflictos
	// -------------------------------------------------------------

	private class VentanaConflictos extends JFrame {

		private static final long serialVersionUID = 1L;

		public VentanaConflictos(List<ConflictoHorario> conflictos) {

			setTitle("Conflictos de horario");
			setSize(400, 300);
			setLocationRelativeTo(null);
			setLayout(new BorderLayout(10, 10));

			// Texto con los conflictos
			StringBuilder sb = new StringBuilder();
			sb.append("Conflictos detectados:\n\n");
			for (ConflictoHorario c : conflictos) {
				sb.append("Actividad: ").append(c.actividad).append("\n");
				sb.append("Días: ").append(c.dias).append("\n");
				sb.append("Horario: ").append(c.horaIni).append(" - ").append(c.horaFin).append("\n");
				sb.append("------------------------\n");
			}

			JTextArea area = new JTextArea(sb.toString());
			area.setEditable(false);
			add(new JScrollPane(area), BorderLayout.CENTER);

			// Panel con botón Volver
			JPanel pnBoton = new JPanel();
			JButton btnVolverConflictos = new JButton("Volver");
			btnVolverConflictos.addActionListener(e -> dispose());
			pnBoton.add(btnVolverConflictos);
			add(pnBoton, BorderLayout.SOUTH);
		}
	}
	
	public static class ConflictoHorario {
		public String actividad;
		public String dias;
		public Time horaIni;
		public Time horaFin;

		public ConflictoHorario(String actividad, String dias, Time ini, Time fin) {
			this.actividad = actividad;
			this.dias = dias;
			this.horaIni = ini;
			this.horaFin = fin;
		}
	}

}
