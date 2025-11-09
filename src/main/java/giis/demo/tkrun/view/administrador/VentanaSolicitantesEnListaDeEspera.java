package giis.demo.tkrun.view.administrador;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.ListaEsperaDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.ListaEsperaDao;
import giis.demo.tkrun.service.MatriculaDao;

public class VentanaSolicitantesEnListaDeEspera extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private JComboBox<ComboActividad> comboBoxActividades;
    private JLabel lblActividades;
    private JScrollPane scrollPane;
    private JTextArea textArea;
    private JLabel lblTitulo;
    private JButton btnVolver;
    private JLabel lblPlazasDisponibles;
    private JTextField textFieldPlazas;
    private JButton btnAdmitirSolicitantes;
    private JTextField textFieldPeriodo;
    private JLabel lblPeriodoMatricula;

    // DAOs
    private final MatriculaDao mDao = new MatriculaDao();
    private final ListaEsperaDao leDao = new ListaEsperaDao();
    private final ActividadDao acDao = new ActividadDao();

    private final DateTimeFormatter FMT = DateTimeFormatter.ofPattern(
	"dd/MM/yyyy");

    public VentanaSolicitantesEnListaDeEspera() {
	setResizable(false);
	setTitle("Lista de espera de solicitantes");
	setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
	setBounds(100, 100, 980, 440);

	contentPane = new JPanel();
	contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
	contentPane.setLayout(null);
	setContentPane(contentPane);

	contentPane.add(getComboBoxActividades());
	contentPane.add(getLblActividades());
	contentPane.add(getScrollPane());
	contentPane.add(getBtnVolver());
	contentPane.add(getLblPlazasDisponibles());
	contentPane.add(getTextFieldPlazas());
	contentPane.add(getBtnAdmitirSolicitantes());
	contentPane.add(getTextFieldPeriodo());
	contentPane.add(getLblPeriodoMatricula());

	cargarActividadesEnCombo();
	comboBoxActividades.addActionListener(e -> mostrarListaDeEspera());

	if (comboBoxActividades.getItemCount() > 0) {
	    comboBoxActividades.setSelectedIndex(0);
	    mostrarListaDeEspera();
	}
    }

    // ---------- Componentes UI ----------

    private JComboBox<ComboActividad> getComboBoxActividades() {
	if (comboBoxActividades == null) {
	    comboBoxActividades = new JComboBox<>();
	    comboBoxActividades.setFont(new Font("Tahoma", Font.PLAIN, 14));
	    comboBoxActividades.setBounds(118, 33, 281, 32);
	}
	return comboBoxActividades;
    }

    private JLabel getLblActividades() {
	if (lblActividades == null) {
	    lblActividades = new JLabel("Actividad:");
	    lblActividades.setFont(new Font("Tahoma", Font.PLAIN, 14));
	    lblActividades.setBounds(50, 33, 104, 32);
	}
	return lblActividades;
    }

    private JScrollPane getScrollPane() {
	if (scrollPane == null) {
	    scrollPane = new JScrollPane(getTextArea());
	    scrollPane.setBounds(425, 33, 525, 260);
	    scrollPane.setColumnHeaderView(getLblTitulo());
	}
	return scrollPane;
    }

    private JTextArea getTextArea() {
	if (textArea == null) {
	    textArea = new JTextArea();
	    textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
	    textArea.setEditable(false);
	}
	return textArea;
    }

    private JLabel getLblTitulo() {
	if (lblTitulo == null) {
	    lblTitulo = new JLabel("Lista de espera de solicitantes");
	    lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
	    lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 14));
	}
	return lblTitulo;
    }

    private JButton getBtnVolver() {
	if (btnVolver == null) {
	    btnVolver = new JButton("Volver");
	    btnVolver.addActionListener((ActionEvent e) -> dispose());
	    btnVolver.setFont(new Font("Tahoma", Font.PLAIN, 14));
	    btnVolver.setBounds(811, 330, 129, 40);
	}
	return btnVolver;
    }

    private JLabel getLblPlazasDisponibles() {
	if (lblPlazasDisponibles == null) {
	    lblPlazasDisponibles = new JLabel("Plazas disponibles:");
	    lblPlazasDisponibles.setFont(new Font("Tahoma", Font.PLAIN, 14));
	    lblPlazasDisponibles.setBounds(50, 100, 160, 32);
	}
	return lblPlazasDisponibles;
    }

    private JTextField getTextFieldPlazas() {
	if (textFieldPlazas == null) {
	    textFieldPlazas = new JTextField();
	    textFieldPlazas.setFont(new Font("Tahoma", Font.PLAIN, 14));
	    textFieldPlazas.setBounds(210, 100, 100, 32);
	    textFieldPlazas.setEditable(false);
	    textFieldPlazas.setColumns(10);
	}
	return textFieldPlazas;
    }

    private JTextField getTextFieldPeriodo() {
	if (textFieldPeriodo == null) {
	    textFieldPeriodo = new JTextField("7 días");
	    textFieldPeriodo.setFont(new Font("Tahoma", Font.PLAIN, 14));
	    textFieldPeriodo.setEditable(false);
	    textFieldPeriodo.setBounds(210, 189, 100, 32);
	    textFieldPeriodo.setColumns(10);
	}
	return textFieldPeriodo;
    }

    private JLabel getLblPeriodoMatricula() {
	if (lblPeriodoMatricula == null) {
	    lblPeriodoMatricula = new JLabel("Periodo matrícula:");
	    lblPeriodoMatricula.setFont(new Font("Tahoma", Font.PLAIN, 14));
	    lblPeriodoMatricula.setBounds(50, 189, 140, 32);
	}
	return lblPeriodoMatricula;
    }

    private JButton getBtnAdmitirSolicitantes() {
	if (btnAdmitirSolicitantes == null) {
	    btnAdmitirSolicitantes = new JButton("Admitir solicitantes");
	    btnAdmitirSolicitantes.setFont(new Font("Tahoma", Font.PLAIN, 14));
	    btnAdmitirSolicitantes.setBounds(50, 253, 200, 40);
	    btnAdmitirSolicitantes.addActionListener(
		e -> admitirSolicitantes());
	}
	return btnAdmitirSolicitantes;
    }

    // ---------- Lógica ----------

    private void cargarActividadesEnCombo() {
	try {
	    List<ActividadDto> actividades = acDao.listarTodas();
	    comboBoxActividades.removeAllItems();

	    for (ActividadDto act : actividades) {
		comboBoxActividades.addItem(
		    new ComboActividad(act.getIdActividad(), act.getNombre()));
	    }

	    if (comboBoxActividades.getItemCount() > 0) {
		comboBoxActividades.setSelectedIndex(0);
	    }

	} catch (RuntimeException ex) {
	    JOptionPane.showMessageDialog(this,
		"Error cargando actividades: " + ex.getMessage(), "Error",
		JOptionPane.ERROR_MESSAGE);
	}
    }

    private void mostrarListaDeEspera() {
	ComboActividad seleccionada = (ComboActividad) comboBoxActividades.getSelectedItem();
	if (seleccionada == null) {
	    return;
	}
	int idActividad = seleccionada.getId();

	try {
	    List<ListaEsperaDto> lista = leDao.listarPorActividad(idActividad);
	    textArea.setText("");
	    textFieldPlazas.setText(
		String.valueOf(acDao.contarPlazasDisponibles(idActividad)));

	    if (lista == null || lista.isEmpty()) {
		textArea.setText(
		    "No hay solicitantes en lista de espera para esta actividad.");
		return;
	    }

	    StringBuilder sb = new StringBuilder();
	    sb.append(String.format("%-15s %-25s %-15s%n", "DNI",
		"Fecha Solicitud", "Estado"));
	    sb.append(
		"------------------------------------------------------------\n");

	    for (ListaEsperaDto s : lista) {
		sb.append(
		    String.format("%-15s %-25s %-15s%n", s.getDniSolicitante(),
			s.getFechaInicioEspera(), s.getEstado()));
	    }
	    textArea.setText(sb.toString());

	} catch (RuntimeException ex) {
	    JOptionPane.showMessageDialog(this,
		"Error mostrando lista de espera: " + ex.getMessage(), "Error",
		JOptionPane.ERROR_MESSAGE);
	}
    }

    private void admitirSolicitantes() {
	ComboActividad seleccionada = (ComboActividad) comboBoxActividades.getSelectedItem();
	if (seleccionada == null) {
	    JOptionPane.showMessageDialog(this,
		"Seleccione una actividad primero.", "Aviso",
		JOptionPane.WARNING_MESSAGE);
	    return;
	}
	int idActividad = seleccionada.getId();

	try {
	    int plazasDisponibles = acDao.contarPlazasDisponibles(idActividad);
	    List<ListaEsperaDto> listaEspera = leDao.listarPorActividad(
		idActividad);

	    if (listaEspera == null || listaEspera.isEmpty()) {
		JOptionPane.showMessageDialog(this,
		    "No hay solicitantes en lista de espera.", "Información",
		    JOptionPane.INFORMATION_MESSAGE);
		return;
	    }

	    if (plazasDisponibles <= 0) {
		JOptionPane.showMessageDialog(this,
		    "No hay plazas disponibles.", "Información",
		    JOptionPane.INFORMATION_MESSAGE);
		return;
	    }

	    String texto = textFieldPeriodo.getText()
					   .trim();
	    String soloNumero = texto.replaceAll("\\D+", "");
	    int diasValidez = soloNumero.isEmpty() ? 7
		: Integer.parseInt(soloNumero);

	    int admitidos = 0;
	    int rechazados = 0;
	    LocalDate hoy = LocalDate.now();

	    for (ListaEsperaDto s : listaEspera) {
		if (admitidos >= plazasDisponibles) {
		    break; // ya no hay plazas
		}

		// 🔹 Preguntar simulando la llamada telefónica
		int respuesta = JOptionPane.showConfirmDialog(this,
		    "El solicitante con DNI " + s.getDniSolicitante()
			+ " ha sido contactado.\n¿Desea aceptar la plaza?",
		    "Confirmar admisión", JOptionPane.YES_NO_CANCEL_OPTION,
		    JOptionPane.QUESTION_MESSAGE);

		// 🔸 Cancelar proceso completo si el admin cierra o pulsa
		// “Cancelar”
		if (respuesta == JOptionPane.CANCEL_OPTION
		    || respuesta == JOptionPane.CLOSED_OPTION) {
		    JOptionPane.showMessageDialog(this,
			"Proceso de admisión cancelado.", "Cancelado",
			JOptionPane.INFORMATION_MESSAGE);
		    break;
		}

		// 🔸 Si rechaza: eliminar de lista de espera
		if (respuesta == JOptionPane.NO_OPTION) {
		    leDao.darDeBajaEnListaEspera(s.getDniSolicitante(),
			idActividad);
		    rechazados++;
		    continue; // no se matricula
		}

		// 🔸 Si acepta: matricular
		if (respuesta == JOptionPane.YES_OPTION) {
		    BigDecimal precio = acDao.obtenerPrecioPorActividad(
			idActividad);
		    LocalDate fechaIni = hoy;
		    LocalDate fechaFin = hoy.plusDays(diasValidez);

		    mDao.crearMatriculaConPeriodo(s.getDniSolicitante(),
			idActividad, precio, fechaIni, fechaFin);

		    leDao.darDeBajaEnListaEspera(s.getDniSolicitante(),
			idActividad);
		    admitidos++;
		}
	    }

	    LocalDate fechaLimite = LocalDate.now()
					     .plusDays(diasValidez);

	    JOptionPane.showMessageDialog(this,
		"Proceso finalizado.\n" + "Admitidos: " + admitidos + "\n"
		    + "Rechazados: " + rechazados + "\n"
		    + "Plazo límite de matrícula: " + fechaLimite.format(FMT),
		"Resumen del proceso", JOptionPane.INFORMATION_MESSAGE);

	    mostrarListaDeEspera();

	} catch (RuntimeException ex) {
	    JOptionPane.showMessageDialog(this,
		"Error durante el proceso de admisión:\n" + ex.getMessage(),
		"Error", JOptionPane.ERROR_MESSAGE);
	}
    }

    // ---------- Clase interna auxiliar ----------
    private static class ComboActividad {
	private final int id;
	private final String nombre;

	public ComboActividad(int id, String nombre) {
	    this.id = id;
	    this.nombre = nombre;
	}

	public int getId() {
	    return id;
	}

	@Override
	public String toString() {
	    return id + " - " + nombre;
	}
    }
}
