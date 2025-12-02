package giis.demo.tkrun.view.solicitante;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.ConflictoHorario;
import giis.demo.tkrun.service.InstalacionesDao;
import giis.demo.tkrun.service.ReservasSalasDao;
import giis.demo.tkrun.service.SalasDao;
import giis.demo.tkrun.service.SolicitudReservaDao;
import giis.demo.tkrun.view.administrador.VentanaConflictos;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

import java.awt.Font;
import javax.swing.SwingConstants;
import javax.swing.JButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.JComboBox;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.awt.event.ActionEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ChangeEvent;

public class VentanaReservaEntidad extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JLabel lbTitulo;
	private JPanel panel;
	private JButton btSolicitud;
	private JLabel lbFechaIni;
	private JSpinner spFechaIni;
	private JLabel lbFechaFin;
	private JSpinner spFechaFin;
	private JLabel lbHoraInicio;
	private JSpinner spHoraIni;
	private JLabel lbHoraFin;
	private JSpinner spHoraFin;
	private JLabel lbDuracion;
	private JTextField txDuracion;
	private JLabel lbPrecio;
	private JTextField txPrecio;
	private JLabel lbSala;
	private JComboBox<String> cbSalas;
	private SolicitanteDto solicitante;
	private SalasDao sDao = new SalasDao();
	private ReservasSalasDao rsDao = new ReservasSalasDao();
	private InstalacionesDao iDao = new InstalacionesDao();
	private SolicitudReservaDao srDao = new SolicitudReservaDao();

	/**
	 * Create the frame.
	 */
	public VentanaReservaEntidad(SolicitanteDto solicitante) {
		this.solicitante = solicitante;
		setTitle("Reserva entidad");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 599, 360);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(0, 0));
		contentPane.add(getLbTitulo(), BorderLayout.NORTH);
		contentPane.add(getPanel(), BorderLayout.CENTER);
		contentPane.add(getBtSolicitud(), BorderLayout.SOUTH);
		setLocationRelativeTo(null);
	}

	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Solicitud reserva de sala");
			lbTitulo.setHorizontalAlignment(SwingConstants.CENTER);
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
		}
		return lbTitulo;
	}
	private JPanel getPanel() {
		if (panel == null) {
			panel = new JPanel();
			panel.setLayout(null);
			panel.add(getLbFechaIni());
			panel.add(getSpFechaIni());
			panel.add(getLbFechaFin());
			panel.add(getSpFechaFin());
			panel.add(getLbHoraInicio());
			panel.add(getSpHoraIni());
			panel.add(getLbHoraFin());
			panel.add(getSpHoraFin());
			panel.add(getLbDuracion());
			panel.add(getTxDuracion());
			panel.add(getLbPrecio());
			panel.add(getTxPrecio());
			panel.add(getLbSala());
			panel.add(getCbSalas());
		}
		return panel;
	}
	private JButton getBtSolicitud() {
		if (btSolicitud == null) {
			btSolicitud = new JButton("Realizar solicitud");
			btSolicitud.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					crearSolicitud();
				}
			});
			btSolicitud.setFont(new Font("Tahoma", Font.PLAIN, 16));
		}
		return btSolicitud;
	}
	
	private void crearSolicitud() {
		if (getCbSalas().getSelectedItem() == null) {
	        JOptionPane.showMessageDialog(this, "Debe seleccionar una sala.");
	        return;
	    }
		
		BigDecimal precio = new BigDecimal(getTxPrecio().getText());
		
		String salaSeleccionada = getCbSalas().getSelectedItem().toString();
		int idSala = sDao.getIdSalaPorNombre(salaSeleccionada);
		
		LocalDate fechaIni = ((Date)getSpFechaIni().getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		LocalDate fechaFin = ((Date)getSpFechaFin().getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		
		if(fechaFin.isBefore(fechaIni)) {
			JOptionPane.showMessageDialog(this, "La fecha final es anterior que la inicial");
	        return;
		}
		
		LocalTime horaIni = ((Date) getSpHoraIni().getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        LocalTime horaFin = ((Date) getSpHoraFin().getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        
        if(horaFin.isBefore(horaIni)) {
        	JOptionPane.showMessageDialog(this, "La hora final es anterior que la inicial");
	        return;
        }
        
        List<ConflictoHorario> conflictosTotales = new ArrayList<>();
        for(LocalDate fecha = fechaIni; !fecha.isAfter(fechaFin); fecha=fecha.plusDays(1)) {
        	 List<ConflictoHorario> conflictos = rsDao.obtenerConflictosSala(idSala, fecha, horaIni, horaFin);
        	 conflictosTotales.addAll(conflictos);
        }
        if (!conflictosTotales.isEmpty()) {
            VentanaConflictos ventana = new VentanaConflictos(conflictosTotales);
            ventana.setVisible(true);
            return;
        }
        
        int opcion = JOptionPane.showConfirmDialog(this, "¿Deseas pagar la solicitud de reserva?",
				"Confirmar pago", JOptionPane.YES_NO_OPTION);
        if(opcion==JOptionPane.YES_OPTION) {
        	VentanaPagoMatricula vp = new VentanaPagoMatricula(solicitante, precio);
			vp.setVisible(true);
			if (vp.getIsPagado()) {
				srDao.insertarSolicitud(solicitante.getDniSolicitantes(), idSala, fechaIni, fechaFin, horaIni, horaFin);
				JOptionPane.showMessageDialog(this, "Solicitud creada");
			} else {
				JOptionPane.showMessageDialog(null, "Proceso cancelado");
			}
        }
        else {
			JOptionPane.showMessageDialog(null, "Proceso cancelado");
		}
	}
	
	private JLabel getLbFechaIni() {
		if (lbFechaIni == null) {
			lbFechaIni = new JLabel("Fecha de comienzo:");
			lbFechaIni.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbFechaIni.setBounds(63, 43, 135, 13);
		}
		return lbFechaIni;
	}
	private JSpinner getSpFechaIni() {
		if (spFechaIni == null) {
			spFechaIni = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
			spFechaIni.setFont(new Font("Tahoma", Font.PLAIN, 12));
			JSpinner.DateEditor editor = new JSpinner.DateEditor(spFechaIni, "yyyy-MM-dd");
	        spFechaIni.setEditor(editor);
			spFechaIni.setBounds(192, 39, 96, 20);
		}
		return spFechaIni;
	}
	private JLabel getLbFechaFin() {
		if (lbFechaFin == null) {
			lbFechaFin = new JLabel("Fecha fin:");
			lbFechaFin.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbFechaFin.setBounds(338, 43, 73, 13);
		}
		return lbFechaFin;
	}
	
	private void calcularDuracion() {
		LocalTime horaIni = ((Date) getSpHoraIni().getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        LocalTime horaFin = ((Date) getSpHoraFin().getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        
        long minutos = Duration.between(horaIni, horaFin).toMinutes();
        if(minutos<=0) {
        	getTxDuracion().setText(" ");
        }else {
        	getTxDuracion().setText(String.valueOf(minutos));
        }
	}
	
	private JSpinner getSpFechaFin() {
		if (spFechaFin == null) {
			spFechaFin = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
			spFechaFin.setFont(new Font("Tahoma", Font.PLAIN, 12));
			JSpinner.DateEditor editor = new JSpinner.DateEditor(spFechaFin, "yyyy-MM-dd");
			spFechaFin.setEditor(editor);
			spFechaFin.setBounds(421, 39, 96, 20);
		}
		return spFechaFin;
	}
	private JLabel getLbHoraInicio() {
		if (lbHoraInicio == null) {
			lbHoraInicio = new JLabel("Hora de inicio:");
			lbHoraInicio.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbHoraInicio.setBounds(63, 96, 96, 13);
		}
		return lbHoraInicio;
	}
	private JSpinner getSpHoraIni() {
		if (spHoraIni == null) {
			Date date = Date.from(LocalTime.MIDNIGHT.atDate(LocalDate.now())
		            .atZone(ZoneId.systemDefault()).toInstant());
			spHoraIni = new JSpinner(new SpinnerDateModel(date, null, null, Calendar.MINUTE));
			spHoraIni.setFont(new Font("Tahoma", Font.PLAIN, 12));
			spHoraIni.addChangeListener(new ChangeListener() {
				public void stateChanged(ChangeEvent e) {
					calcularDuracion();
				}
			});
			spHoraIni.setEditor(new JSpinner.DateEditor(spHoraIni, "HH:mm"));
			spHoraIni.setBounds(192, 92, 96, 20);
		}
		return spHoraIni;
	}
	private JLabel getLbHoraFin() {
		if (lbHoraFin == null) {
			lbHoraFin = new JLabel("Hora final:");
			lbHoraFin.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbHoraFin.setBounds(338, 96, 96, 13);
		}
		return lbHoraFin;
	}
	private JSpinner getSpHoraFin() {
		if (spHoraFin == null) {
			Date date = Date.from(LocalTime.MIDNIGHT.atDate(LocalDate.now())
		            .atZone(ZoneId.systemDefault()).toInstant());
			spHoraFin = new JSpinner(new SpinnerDateModel(date, null, null, Calendar.MINUTE));
			spHoraFin.setFont(new Font("Tahoma", Font.PLAIN, 12));
			spHoraFin.addChangeListener(new ChangeListener() {
				public void stateChanged(ChangeEvent e) {
					calcularDuracion();
				}
			});
			spHoraFin.setEditor(new JSpinner.DateEditor(spHoraFin, "HH:mm"));
			spHoraFin.setBounds(421, 92, 96, 20);
		}
		return spHoraFin;
	}
	private JLabel getLbDuracion() {
		if (lbDuracion == null) {
			lbDuracion = new JLabel("Duración (minutos):");
			lbDuracion.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbDuracion.setBounds(63, 150, 110, 13);
		}
		return lbDuracion;
	}
	private JTextField getTxDuracion() {
		if (txDuracion == null) {
			txDuracion = new JTextField();
			txDuracion.setFont(new Font("Tahoma", Font.PLAIN, 12));
			txDuracion.setEditable(false);
			txDuracion.setColumns(10);
			txDuracion.setBounds(192, 147, 82, 19);
		}
		return txDuracion;
	}
	private JLabel getLbPrecio() {
		if (lbPrecio == null) {
			lbPrecio = new JLabel("Precio:");
			lbPrecio.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbPrecio.setBounds(63, 202, 96, 13);
		}
		return lbPrecio;
	}
	private JTextField getTxPrecio() {
		if (txPrecio == null) {
			txPrecio = new JTextField();
			txPrecio.setEditable(false);
			txPrecio.setFont(new Font("Tahoma", Font.PLAIN, 12));
			txPrecio.setColumns(10);
			txPrecio.setBounds(169, 199, 96, 19);
		}
		return txPrecio;
	}
	private JLabel getLbSala() {
		if (lbSala == null) {
			lbSala = new JLabel("Sala:");
			lbSala.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbSala.setBounds(338, 170, 96, 13);
		}
		return lbSala;
	}
	private JComboBox<String> getCbSalas() {
		if (cbSalas == null) {
			cbSalas = new JComboBox<String>();
			cbSalas.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					actualizarPrecio();
					
				}
			});
			cbSalas.setFont(new Font("Tahoma", Font.PLAIN, 12));
			cbSalas.setBounds(338, 198, 158, 21);
			inicializarComboSalas();
		}
		return cbSalas;
	}
	
	private void actualizarPrecio() {
		String salaSeleccionada = getCbSalas().getSelectedItem().toString();
		int idSala = sDao.getIdSalaPorNombre(salaSeleccionada);
		int idInstalacion = sDao.getIdInstalacionBySala(idSala);
		double precio = iDao.getPrecioById(idInstalacion);
		getTxPrecio().setText(String.valueOf(precio));
	}

	private void inicializarComboSalas() {
		for (String s : sDao.getNombresSalas()) {
            cbSalas.addItem(s);
        }
	}
}
