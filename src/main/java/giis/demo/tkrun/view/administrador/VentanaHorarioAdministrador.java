package giis.demo.tkrun.view.administrador;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import giis.demo.tkrun.model.ReservasSalasDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.ConflictoHorario;
import giis.demo.tkrun.service.ReservasSalasDao;
import giis.demo.tkrun.service.SolicitanteDao;

public class VentanaHorarioAdministrador extends JFrame {
	private static final long serialVersionUID = 1L;

	private JSpinner weekSpinner;
	private ReservasSalasDao dao = new ReservasSalasDao();
	private SolicitanteDao sDao = new SolicitanteDao();

	public VentanaHorarioAdministrador() {
		setTitle("Horario Administrador - Calendario Semanal");
		setSize(1200, 700);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		initComponents();
		loadSemana(LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
	}

	private void initComponents() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));

		JPanel topPanel = new JPanel();
		topPanel.add(new JLabel("Seleccionar lunes de la semana:"));
		weekSpinner = new JSpinner(new SpinnerDateModel());
		weekSpinner.setEditor(new JSpinner.DateEditor(weekSpinner, "yyyy-MM-dd"));
		//topPanel.add(weekSpinner);

		JButton btnCargar = new JButton("Cargar semana");
		btnCargar.addActionListener(e -> {
			LocalDate lunes = getFechaSeleccionada().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
			loadSemana(lunes);
		});
		topPanel.add(btnCargar);

		panel.add(topPanel, BorderLayout.NORTH);
		getContentPane().add(panel);
	}

	private LocalDate getFechaSeleccionada() {
		return LocalDate.ofInstant(((java.util.Date) weekSpinner.getValue()).toInstant(),
				java.time.ZoneId.systemDefault());
	}

	private void loadSemana(LocalDate lunes) {
		getContentPane().removeAll();

		JPanel panel = new JPanel(new BorderLayout(10, 10));

		JPanel topPanel = new JPanel();
		topPanel.add(new JLabel("Seleccionar lunes de la semana:"));
		topPanel.add(weekSpinner);

		JButton btnCargar = new JButton("Cargar semana");
		btnCargar.addActionListener(e -> {
			LocalDate fecha = getFechaSeleccionada().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
			loadSemana(fecha);
		});
		topPanel.add(btnCargar);

		panel.add(topPanel, BorderLayout.NORTH);

		// Obtener reservas
		LocalDate domingo = lunes.plusDays(6);
		List<ReservasSalasDto> reservas;
		try {
			reservas = dao.obtenerReservasEntreFechas(lunes, domingo);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al cargar reservas: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		int horaInicio = 8;
		int horaFin = 22;

		DayOfWeek[] diasSemana = DayOfWeek.values();
		JPanel gridPanel = new JPanel(new GridLayout(horaFin - horaInicio + 2, diasSemana.length + 1));

		gridPanel.add(new JLabel("Hora/Día", JLabel.CENTER));
		for (DayOfWeek dia : diasSemana)
			gridPanel.add(new JLabel(dia.toString(), JLabel.CENTER));

		// CREAR CELDAS
		for (int h = horaInicio; h <= horaFin; h++) {
			gridPanel.add(new JLabel(h + ":00", JLabel.CENTER));
			int aux = h;

			for (DayOfWeek dia : diasSemana) {

				LocalDate fechaActual = lunes.plusDays(dia.getValue() - 1);

				// Buscar todas las reservas coincidentes
				List<ReservasSalasDto> reservasHora = reservas.stream()
						.filter(r -> r.getHoraInicio().getHour() <= aux && r.getHoraFin().getHour() > aux
								&& (!fechaActual.isBefore(r.getFechaIni()) && !fechaActual.isAfter(r.getFechaFin())))
						.toList();

				// Panel que contendrá uno o varios botones
				JPanel cellPanel = new JPanel(new GridLayout(reservasHora.isEmpty() ? 1 : reservasHora.size(), 1));

				if (reservasHora.isEmpty()) {
					JButton emptyButton = new JButton();
					emptyButton.setEnabled(false);
					cellPanel.add(emptyButton);
				} else {
					for (ReservasSalasDto r : reservasHora) {

						JButton btn = new JButton(r.getNombreActividad());
						String dniSolicitante = r.getDniSolicitante();
						SolicitanteDto sol = sDao.findByDni(dniSolicitante);

						// COLOR SEGÚN TIPO DE RESERVA
						if (r.getIdActividad() != 0) {
							btn.setBackground(new Color(186, 145, 255)); // Morado suave
						} else if (dniSolicitante != null && !dniSolicitante.equals("-") && !sol.getEsEntidad()) {
							btn.setBackground(new Color(120, 230, 180)); // Verde menta
						} else if(sol.getEsEntidad()){
							btn.setBackground(new Color(255, 240, 130)); // Amarillo pastel
						}

						// Tooltip con info rápida
						String info = "<html>" + r.getNombreActividad() + "<br/>Sala: " + r.getNombreSala() + "<br/>"
								+ r.getHoraInicio() + " - " + r.getHoraFin() + "<br/>Solicitante: "
								+ r.getDniSolicitante() + "</html>";
						btn.setToolTipText(info);

						// Acción: mostrar opciones (Cancelar / Mover / Info)
						btn.addActionListener(e -> mostrarOpcionesReserva(r, fechaActual));

						cellPanel.add(btn);
					}
				}

				gridPanel.add(cellPanel);
			}
		}

		JScrollPane scrollPane = new JScrollPane(gridPanel);
		panel.add(scrollPane, BorderLayout.CENTER);

		getContentPane().add(panel);
		revalidate();
		repaint();
	}

	// Muestra el diálogo con opciones para la reserva
	private void mostrarOpcionesReserva(ReservasSalasDto reserva, LocalDate fecha) {
		String[] opciones = { "Cancelar", "Mover", "Info", "Salir" };
		int eleccion = JOptionPane.showOptionDialog(this,
				"Reserva: " + reserva.getNombreActividad() + "\nFecha: " + fecha + "\nSala: " + reserva.getNombreSala(),
				"Gestión de reserva", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones,
				opciones[0]);

		if (eleccion == 0) { // Cancelar
			confirmarCancelar(reserva, fecha);
		} else if (eleccion == 1) { // Mover
			moverReserva(reserva, fecha);
		} else if (eleccion == 2) { // Info
			mostrarInfoReserva(reserva, fecha);
		}
		// 3 = Salir -> nada
	}

	private void mostrarInfoReserva(ReservasSalasDto reserva, LocalDate fecha) {
		StringBuilder sb = new StringBuilder();
		sb.append("Actividad: ").append(reserva.getNombreActividad()).append("\n");
		sb.append("Sala: ").append(reserva.getNombreSala()).append("\n");
		sb.append("Fecha (rango): ").append(reserva.getFechaIni()).append(" → ").append(reserva.getFechaFin())
				.append("\n");
		sb.append("Hora: ").append(reserva.getHoraInicio()).append(" - ").append(reserva.getHoraFin()).append("\n");
		sb.append("Solicitante: ").append(reserva.getDniSolicitante()).append("\n");
		JOptionPane.showMessageDialog(this, sb.toString(), "Información de la reserva",
				JOptionPane.INFORMATION_MESSAGE);
	}

	private void confirmarCancelar(ReservasSalasDto reserva, LocalDate fecha) {
		int confirmar = JOptionPane
				.showConfirmDialog(this,
						"¿Desea cancelar la reserva del día " + fecha + " de la actividad "
								+ reserva.getNombreActividad() + " ?",
						"Confirmar cancelación", JOptionPane.YES_NO_OPTION);

		if (confirmar == JOptionPane.YES_OPTION) {
			try {
				dao.cancelarReservaDelDia(reserva.getIdReservaSala(), fecha,
						"Dia cancelado por administrador (desde calendario)");
				JOptionPane.showMessageDialog(this, "Reserva cancelada correctamente.", "Éxito",
						JOptionPane.INFORMATION_MESSAGE);
				loadSemana(fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "Error al cancelar la reserva: " + ex.getMessage(), "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void moverReserva(ReservasSalasDto reserva, LocalDate fechaOriginal) {
		String nuevaFechaStr = JOptionPane.showInputDialog(this, "Ingrese nueva fecha (formato: yyyy-MM-dd):",
				fechaOriginal.toString());

		if (nuevaFechaStr == null || nuevaFechaStr.isBlank())
			return;

		try {
			LocalDate nuevaFecha = LocalDate.parse(nuevaFechaStr);

			// comprobar que no sea la misma fecha
			if (nuevaFecha.equals(fechaOriginal)) {
				JOptionPane.showMessageDialog(this, "La nueva fecha es la misma que la original.", "Info",
						JOptionPane.INFORMATION_MESSAGE);
				return;
			}

			List<ConflictoHorario> conflictos = dao.obtenerConflictosSala(reserva.getIdSala(), nuevaFecha,
					reserva.getHoraInicio(), reserva.getHoraFin());

			if (!conflictos.isEmpty()) {
				VentanaConflictos vc = new VentanaConflictos(conflictos);
				vc.setVisible(true);
				return;
			}

			// 2) No hay conflictos: registrar movimiento y crear nueva reserva puntual
			dao.cancelarReservaDelDiaPorMovimiento(reserva.getIdReservaSala(), fechaOriginal, nuevaFecha,
					"Dia movido por administrador (moverReserva) del dia:" + fechaOriginal + " al dia:" + nuevaFechaStr);

			// Crear reserva puntual
			dao.crearReservaPuntual(reserva.getIdSala(), nuevaFecha, nuevaFecha, reserva.getHoraInicio(), reserva.getHoraFin(),
					reserva.getNombreActividad(), reserva.getIdActividad(), reserva.getDniSolicitante());

			JOptionPane.showMessageDialog(this, "Reserva movida a " + nuevaFecha, "Éxito",
					JOptionPane.INFORMATION_MESSAGE);

			// recargar semana
			loadSemana(nuevaFecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));

		} catch (DateTimeParseException dtpe) {
			JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Usa yyyy-MM-dd", "Error",
					JOptionPane.ERROR_MESSAGE);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al mover reserva: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	
}
