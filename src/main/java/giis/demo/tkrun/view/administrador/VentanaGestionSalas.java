package giis.demo.tkrun.view.administrador;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.SalasDao;

public class VentanaGestionSalas extends JFrame {

	private static final long serialVersionUID = 1L;

	private JComboBox<String> comboEstado;
	private JSpinner spinnerInicio, spinnerFin;
	private JCheckBox checkDiaCompleto;
	private JButton btnAplicar;
	private JTable tablaSalas;
	private DefaultTableModel modeloTabla;

	private SalasDao salasDao = new SalasDao();
	private ActividadDao actividadDao = new ActividadDao();

	private final SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
	private final DateTimeFormatter fmtFecha = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	public VentanaGestionSalas() {
		setResizable(false);
		setTitle("Gestión de Salas");
		setSize(850, 500);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		initComponents();
	}

	private void initComponents() {

		Calendar calInicio = Calendar.getInstance();
		calInicio.set(Calendar.MINUTE, 0);
		calInicio.set(Calendar.SECOND, 0);
		calInicio.set(Calendar.MILLISECOND, 0);
		SpinnerDateModel modelInicio = new SpinnerDateModel(calInicio.getTime(), null, null, Calendar.HOUR_OF_DAY);

		Calendar calFin = Calendar.getInstance();
		calFin.set(Calendar.MINUTE, 0);
		calFin.set(Calendar.SECOND, 0);
		calFin.set(Calendar.MILLISECOND, 0);
		SpinnerDateModel modelFin = new SpinnerDateModel(calFin.getTime(), null, null, Calendar.HOUR_OF_DAY);

		// ==== Tabla ====
		modeloTabla = new DefaultTableModel(new Object[] { "Sala", "Estado", "Actividad", "Hora inicio", "Hora fin" },
				0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tablaSalas = new JTable(modeloTabla);
		JScrollPane scrollTabla = new JScrollPane(tablaSalas);

		// ==== Layout principal ====
		getContentPane().setLayout(new BorderLayout());
		getContentPane().add(scrollTabla, BorderLayout.CENTER);
		JPanel panelFiltros = new JPanel(new GridBagLayout());
		scrollTabla.setRowHeaderView(panelFiltros);
		panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros"));

		// ==== Estado ====
		GridBagConstraints gbcEstadoLbl = new GridBagConstraints();
		gbcEstadoLbl.insets = new Insets(5, 10, 5, 10);
		gbcEstadoLbl.gridx = 0;
		gbcEstadoLbl.gridy = 0;
		panelFiltros.add(new JLabel("Estado:"), gbcEstadoLbl);

		GridBagConstraints gbcEstadoCombo = new GridBagConstraints();
		gbcEstadoCombo.insets = new Insets(5, 10, 5, 10);
		gbcEstadoCombo.gridx = 1;
		gbcEstadoCombo.gridy = 0;
		comboEstado = new JComboBox<>(new String[] { "Todas", "Libres", "Ocupadas" });
		panelFiltros.add(comboEstado, gbcEstadoCombo);

		// ==== Hora inicio ====
		GridBagConstraints gbcHoraInicioLbl = new GridBagConstraints();
		gbcHoraInicioLbl.insets = new Insets(5, 10, 5, 10);
		gbcHoraInicioLbl.gridx = 0;
		gbcHoraInicioLbl.gridy = 1;
		panelFiltros.add(new JLabel("Hora inicio:"), gbcHoraInicioLbl);

		GridBagConstraints gbcHoraInicioSpinner = new GridBagConstraints();
		gbcHoraInicioSpinner.insets = new Insets(5, 10, 5, 10);
		gbcHoraInicioSpinner.gridx = 1;
		gbcHoraInicioSpinner.gridy = 1;
		spinnerInicio = new JSpinner(modelInicio);
		spinnerInicio.setEditor(new JSpinner.DateEditor(spinnerInicio, "HH:mm"));
		panelFiltros.add(spinnerInicio, gbcHoraInicioSpinner);

		// ==== Hora fin ====
		GridBagConstraints gbcHoraFinLbl = new GridBagConstraints();
		gbcHoraFinLbl.insets = new Insets(5, 10, 5, 10);
		gbcHoraFinLbl.gridx = 0;
		gbcHoraFinLbl.gridy = 2;
		panelFiltros.add(new JLabel("Hora fin:"), gbcHoraFinLbl);

		GridBagConstraints gbcHoraFinSpinner = new GridBagConstraints();
		gbcHoraFinSpinner.insets = new Insets(5, 10, 5, 10);
		gbcHoraFinSpinner.gridx = 1;
		gbcHoraFinSpinner.gridy = 2;
		spinnerFin = new JSpinner(modelFin);
		spinnerFin.setEditor(new JSpinner.DateEditor(spinnerFin, "HH:mm"));
		panelFiltros.add(spinnerFin, gbcHoraFinSpinner);

		// ==== Día completo ====
		GridBagConstraints gbcCheckDia = new GridBagConstraints();
		gbcCheckDia.insets = new Insets(5, 10, 5, 10);
		gbcCheckDia.gridx = 0;
		gbcCheckDia.gridy = 3;
		gbcCheckDia.gridwidth = 2;
		checkDiaCompleto = new JCheckBox("Día completo");
		panelFiltros.add(checkDiaCompleto, gbcCheckDia);

		checkDiaCompleto.addActionListener(e -> {
		});
		boolean seleccionado = checkDiaCompleto.isSelected();
		spinnerInicio.setEnabled(!seleccionado);
		spinnerFin.setEnabled(!seleccionado);

		// ==== Botón aplicar ====
		GridBagConstraints gbcBoton = new GridBagConstraints();
		gbcBoton.insets = new Insets(10, 10, 10, 10);
		gbcBoton.gridx = 0;
		gbcBoton.gridy = 4;
		gbcBoton.gridwidth = 2;
		btnAplicar = new JButton("Aplicar filtros");
		panelFiltros.add(btnAplicar, gbcBoton);

		btnAplicar.addActionListener(e -> aplicarFiltros());
	}

	private void aplicarFiltros() {
		modeloTabla.setRowCount(0);

		String estadoSeleccionado = comboEstado.getSelectedItem().toString();
		String fecha = LocalDate.now().format(fmtFecha);

		String horaIni = null;
		String horaFin = null;

		if (!checkDiaCompleto.isSelected()) {
			horaIni = sdf.format(spinnerInicio.getValue());
			horaFin = sdf.format(spinnerFin.getValue());

			try {
				Date hInicio = sdf.parse(horaIni);
				Date hFin = sdf.parse(horaFin);

				if (hInicio.equals(hFin)) {
					JOptionPane.showMessageDialog(this, "La hora de inicio y la hora de fin no pueden ser iguales.",
							"Franja incorrecta", JOptionPane.WARNING_MESSAGE);
					return;
				}

				if (hInicio.after(hFin)) {
					JOptionPane.showMessageDialog(this, "La hora de inicio no puede ser mayor que la hora de fin.",
							"Error en rango horario", JOptionPane.WARNING_MESSAGE);
					return;
				}

				Calendar c1 = Calendar.getInstance();
				c1.setTime(hInicio);
				Calendar c2 = Calendar.getInstance();
				c2.setTime(hFin);

				if (c1.get(Calendar.MINUTE) != 0 || c2.get(Calendar.MINUTE) != 0) {
					JOptionPane.showMessageDialog(this,
							"La franja horaria debe ser exacta por hora (por ejemplo 10:00 o 11:00).",
							"Franja incorrecta", JOptionPane.WARNING_MESSAGE);
					return;
				}

				long diffMillis = hFin.getTime() - hInicio.getTime();
				long diffHoras = diffMillis / (1000 * 60 * 60);
				if (diffHoras != 1) {
					JOptionPane.showMessageDialog(this,
							"La franja horaria debe tener exactamente 1 hora de diferencia.", "Franja incorrecta",
							JOptionPane.WARNING_MESSAGE);
					return;
				}

			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "Error al interpretar las horas seleccionadas.", "Error",
						JOptionPane.ERROR_MESSAGE);
				return;
			}
		}

		String horaConsultaInicio = (horaIni != null) ? horaIni : "00:00:00";
		String horaConsultaFin = (horaFin != null) ? horaFin : "23:59:59";

		ArrayList<Integer> todasLasSalas = salasDao.getTodasLasSalas();
		ArrayList<Integer> libres = salasDao.getSalasDisponibles(fecha, horaConsultaInicio, horaConsultaFin);

		for (Integer idSala : todasLasSalas) {
			String nombreSala = "Sala " + idSala;
			String actividad = salasDao.getActividadPorSala(idSala, fecha, horaConsultaInicio, horaConsultaFin);
			String estado;
			Time hIni = null;
			Time hFin = null;

			if (actividad != null) {
				estado = "Ocupada";
				ActividadDto act = actividadDao.findByNombre(actividad);
				if (act != null) {
					hIni = act.getHoraIni();
					hFin = act.getHoraFin();
				}
			} else {
				estado = libres.contains(idSala) ? "Libre" : "Ocupada";
			}

			boolean perteneceAFranja = actividad != null || libres.contains(idSala);

			if (perteneceAFranja) {
				if (estadoSeleccionado.equals("Todas")
						|| (estadoSeleccionado.equals("Libres") && estado.equals("Libre"))
						|| (estadoSeleccionado.equals("Ocupadas") && estado.equals("Ocupada"))) {
					modeloTabla.addRow(
							new Object[] { nombreSala, estado, (actividad != null ? actividad : "-"), hIni, hFin });
				}
			}
		}

		if (modeloTabla.getRowCount() == 0) {
			JOptionPane.showMessageDialog(this, "No se encontraron salas que coincidan con los filtros seleccionados.",
					"Sin resultados", JOptionPane.INFORMATION_MESSAGE);
		}
	}
}
