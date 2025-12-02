package giis.demo.tkrun.view.administrador;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.ConflictoHorario;
import giis.demo.tkrun.service.InstalacionesDao;
import giis.demo.tkrun.service.ReservasSalasDao;
import giis.demo.tkrun.service.SalasDao;
import giis.demo.tkrun.service.TrimestreDao;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.Time;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;

public class VentanaPlanificarActividad extends JFrame {
	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane;
	private JLabel lbTitulo;
	private JPanel panel;
	private JTextField txNombre;
	private JTextField txDuracion;
	private JLabel lbNombre;
	private JLabel lbDuracion;
	private JTextField txPrecio;
	private JLabel lbPrecio;
	private JSpinner spFechaIni;
	private JComboBox<String> cbSalas;
	private JSpinner spHoraIni;
	private JSpinner spHoraFin;
	private JPanel pnDias;
	private JButton btCrear;
	private JCheckBox[] chbDias;
	private SalasDao sDao = new SalasDao();
	private ReservasSalasDao rsDao = new ReservasSalasDao();
    private ActividadDao aDao = new ActividadDao();
    private TrimestreDao tDao = new TrimestreDao();
    private InstalacionesDao iDao = new InstalacionesDao();
    private JLabel lbFechaIni;
    private JLabel lbFechaFin;
    private JLabel lbTipoActividad;
    private JComboBox<String> cbTipoActividad;
    private JLabel lbHoraInicio;
    private JLabel lbHoraFin;
    private JLabel lbSala;
    private JLabel lbDias;
    private JSpinner spFechaFin;
    private JCheckBox chQuincenal;

	/**
	 * Create the frame.
	 */
	public VentanaPlanificarActividad() {
		setTitle("Planificación Actividad");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 599, 521);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setLocationRelativeTo(null);

		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(0, 0));
		contentPane.add(getLbTitulo(), BorderLayout.NORTH);
		contentPane.add(getPanel(), BorderLayout.CENTER);
		contentPane.add(getBtCrear(), BorderLayout.SOUTH);
	}

	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Nueva Actividad");
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
			lbTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		}
		return lbTitulo;
	}
	private JPanel getPanel() {
		if (panel == null) {
			panel = new JPanel();
			panel.setLayout(null);
			panel.add(getTxNombre());
			panel.add(getTxDuracion());
			panel.add(getLbNombre());
			panel.add(getLbDuracion());
			panel.add(getTxPrecio());
			panel.add(getLbPrecio());
			panel.add(getSpFechaIni());
			panel.add(getCbSalas());
			panel.add(getSpHoraIni());
			panel.add(getSpHoraFin());
			panel.add(getPnDias());
			panel.add(getLbFechaIni());
			panel.add(getLbFechaFin());
			panel.add(getLbTipoActividad());
			panel.add(getCbTipoActividad());
			panel.add(getLbHoraInicio());
			panel.add(getLbHoraFin());
			panel.add(getLbSala());
			panel.add(getLbDias());
			panel.add(getSpFechaFin());
			panel.add(getChQuincenal());
		}
		return panel;
	}
	private JButton getBtCrear() {
		if (btCrear == null) {
			btCrear = new JButton("Crear Actividad");
			btCrear.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					crearYReservar();
				}
			});
			btCrear.setFont(new Font("Tahoma", Font.PLAIN, 16));
		}
		return btCrear;
	}
	private JTextField getTxNombre() {
		if (txNombre == null) {
			txNombre = new JTextField();
			txNombre.setFont(new Font("Tahoma", Font.PLAIN, 12));
			txNombre.setBounds(231, 23, 96, 19);
			txNombre.setColumns(10);
		}
		return txNombre;
	}
	private JTextField getTxDuracion() {
		if (txDuracion == null) {
			txDuracion = new JTextField();
			txDuracion.setFont(new Font("Tahoma", Font.PLAIN, 12));
			txDuracion.setEditable(false);
			txDuracion.setBounds(470, 157, 82, 19);
			txDuracion.setColumns(10);
		}
		return txDuracion;
	}
	private JLabel getLbNombre() {
		if (lbNombre == null) {
			lbNombre = new JLabel("Nombre:");
			lbNombre.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbNombre.setBounds(86, 25, 135, 13);
		}
		return lbNombre;
	}
	private JLabel getLbDuracion() {
		if (lbDuracion == null) {
			lbDuracion = new JLabel("Duración (minutos):");
			lbDuracion.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbDuracion.setBounds(332, 160, 110, 13);
		}
		return lbDuracion;
	}
	private JTextField getTxPrecio() {
		if (txPrecio == null) {
			txPrecio = new JTextField();
			txPrecio.setFont(new Font("Tahoma", Font.PLAIN, 12));
			txPrecio.setBounds(192, 223, 96, 19);
			txPrecio.setColumns(10);
		}
		return txPrecio;
	}
	private JLabel getLbPrecio() {
		if (lbPrecio == null) {
			lbPrecio = new JLabel("Precio:");
			lbPrecio.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbPrecio.setBounds(86, 225, 96, 13);
		}
		return lbPrecio;
	}
	private JSpinner getSpFechaIni() {
		if (spFechaIni == null) {
			spFechaIni = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
			spFechaIni.addChangeListener(new ChangeListener() {
				public void stateChanged(ChangeEvent e) {
					if(getChQuincenal().isSelected()) {
						actualizarFechaFinQuincenal();
					}
				}
			});
			spFechaIni.setFont(new Font("Tahoma", Font.PLAIN, 12));
			JSpinner.DateEditor editor = new JSpinner.DateEditor(spFechaIni, "yyyy-MM-dd");
	        spFechaIni.setEditor(editor);
			spFechaIni.setBounds(231, 63, 96, 20);
		}
		return spFechaIni;
	}
	private JSpinner getSpFechaFin() {
		if (spFechaFin == null) {
			spFechaFin = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
			spFechaFin.setFont(new Font("Tahoma", Font.PLAIN, 12));
			JSpinner.DateEditor editor = new JSpinner.DateEditor(spFechaFin, "yyyy-MM-dd");
			spFechaFin.setEditor(editor);
			spFechaFin.setBounds(433, 63, 96, 20);
		}
		return spFechaFin;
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
			spHoraIni.setBounds(192, 143, 96, 20);
		}
		return spHoraIni;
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
			spHoraFin.setBounds(192, 183, 96, 20);
		}
		return spHoraFin;
	}
	private JComboBox<String> getCbSalas() {
		if (cbSalas == null) {
			cbSalas = new JComboBox<>();
			cbSalas.setFont(new Font("Tahoma", Font.PLAIN, 12));
			cbSalas.setBounds(192, 262, 158, 21);
			inicializarComboSalas();
		}
		return cbSalas;
	}
	private JPanel getPnDias() {
	    if (pnDias == null) {
	        pnDias = new JPanel();
	        pnDias.setBounds(86, 335, 309, 46);
	        pnDias.setLayout(new GridLayout(1, 7));
	        String[] nombresDias = {"L", "M", "X", "J", "V", "S", "D"};
	        chbDias = new JCheckBox[nombresDias.length];

	        for (int i = 0; i < nombresDias.length; i++) {
	            chbDias[i] = new JCheckBox(nombresDias[i]);
	            pnDias.add(chbDias[i]);
	        }
	    }
	    return pnDias;
	}
	
	private String obtenerDiasSeleccionados() {
		StringBuilder diasSeleccionados = new StringBuilder();
		String[] nombresCompletos = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
		
		for (int i = 0; i < chbDias.length; i++) {
		    if (chbDias[i].isSelected()) {
		    	if(diasSeleccionados.length()>0) {
		    		diasSeleccionados.append(", ");
		    	}
		        diasSeleccionados.append(nombresCompletos[i]);
		    }
		}
		return diasSeleccionados.toString();
	}
	private void inicializarComboSalas() {
        for (String s : sDao.getNombresSalas()) {
            cbSalas.addItem(s);
        }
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
	
	private void crearYReservar() {
		try {
			String nombre = getTxNombre().getText().trim();
			if(nombre.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Debe indicar un nombre.");
	            return;
			}
			
			String duracion = getTxDuracion().getText().trim();
			if(duracion.isEmpty()) {
			    JOptionPane.showMessageDialog(this, "Debe indicar una duración.");
			    return;
			}

			try {
			    Integer.parseInt(duracion);
			} catch (NumberFormatException e) {
			    JOptionPane.showMessageDialog(this, "La duración debe ser un número entero.");
			    return;
			}
			
			String diasSel = obtenerDiasSeleccionados();
			if (diasSel.length() == 0) {
	            JOptionPane.showMessageDialog(this, "Debe seleccionar al menos un día.");
	            return;
	        }
			
			if (getCbSalas().getSelectedItem() == null) {
		        JOptionPane.showMessageDialog(this, "Debe seleccionar una sala.");
		        return;
		    }
			
			if(getTxPrecio().getText().isEmpty()) {
				JOptionPane.showMessageDialog(this, "Debe indicar un precio.");
	            return;
			}
			BigDecimal precio = new BigDecimal(getTxPrecio().getText());
			
			
			String salaSeleccionada = getCbSalas().getSelectedItem().toString();
			int idSala = sDao.getIdSalaPorNombre(salaSeleccionada);
			
			List<String> listaDiasSeleccionados = Arrays.stream(diasSel.split(",")).map(String::trim).collect(Collectors.toList());
			
			LocalDate fechaIni = ((Date)getSpFechaIni().getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
			LocalDate fechaFin;
			if(getChQuincenal().isSelected()) {
				fechaFin = fechaIni.plusDays(14);
			}
			else {
				fechaFin = ((Date)getSpFechaFin().getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
			}
			
			LocalTime horaIni = ((Date) getSpHoraIni().getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
	        LocalTime horaFin = ((Date) getSpHoraFin().getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
	        
	        
	        if(horaFin.isBefore(horaIni)) {
	        	JOptionPane.showMessageDialog(this, "La hora final es anterior que la inicial");
		        return;
	        }
	        
	        List<ConflictoHorario> conflictosTotales = new ArrayList<>();
	        for(LocalDate fecha = fechaIni; !fecha.isAfter(fechaFin); fecha=fecha.plusDays(1)) {
	        	String diaSemana = fecha.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("es", "ES"));
	        	 diaSemana = diaSemana.substring(0, 1).toUpperCase() + diaSemana.substring(1);
	        	 
	        	 if(listaDiasSeleccionados.contains(diaSemana)) {
	        		 List<ConflictoHorario> conflictos = rsDao.obtenerConflictosSala(idSala, fecha, horaIni, horaFin);
	        		 conflictosTotales.addAll(conflictos);
	        	 }
	        }
	        
	        if (!conflictosTotales.isEmpty()) {
	            VentanaConflictos ventana = new VentanaConflictos(conflictosTotales);
	            ventana.setVisible(true);
	            return;
	        }
	        
	        int trimestreIni = tDao.getTrimestreByFecha(fechaIni);
	        int trimestreFin = tDao.getTrimestreByFecha(fechaFin);
	        
	        if(trimestreIni!=trimestreFin) {
	        	JOptionPane.showMessageDialog(this,
	        	        "La duración de la actividad abarca más de un trimestre. No es posible crearla.",
	        	        "Error de trimestre", JOptionPane.ERROR_MESSAGE);
	        	    return;
	        }
	        
	        if(trimestreIni==-1 || trimestreFin==-1) {
	        	JOptionPane.showMessageDialog(this,
	        	        "La fecha no se corresponde a un trimestre existente.",
	        	        "Error de trimestre", JOptionPane.ERROR_MESSAGE);
	        	    return;
	        }
	        
	        ActividadDto act = new ActividadDto();
	        act.setNombre(nombre);
	        
	        act.setPlazasMin(5);
	        act.setPlazasMax(20);
	        act.setFechaIni(fechaIni);
	        act.setFechaFin(fechaFin);
	        act.setTipo((String) getCbTipoActividad().getSelectedItem());
	        act.setDniMonitores(null);
	        act.setDuracion(duracion);
	        act.setDias(diasSel);
	        act.setResponsable(null);
	        act.setHoraIni(Time.valueOf(horaIni));
	        System.out.println(Time.valueOf(horaIni));
	        act.setHoraFin(Time.valueOf(horaFin));
	        System.out.println(Time.valueOf(horaFin));
	        act.setEstado("activo");
	        act.setIdTrimestre(trimestreIni);
	        act.setPrecio(precio);
	        aDao.crearActividad(act);
	        
	        iDao.guardarEnBaseDeDatos(idSala, act.getIdActividad(), fechaIni.toString(), fechaFin.toString(), horaIni.toString(), horaFin.toString());
	        
	        
	        System.out.println(act.toString());
	        JOptionPane.showMessageDialog(this, "Actividad y reserva creadas correctamente.");
	        
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Formato numérico incorrecto en algún campo: " + ex.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al crear la actividad: " + e.getMessage());
        }
	}
	
	private JLabel getLbFechaIni() {
		if (lbFechaIni == null) {
			lbFechaIni = new JLabel("Fecha de comienzo:");
			lbFechaIni.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbFechaIni.setBounds(86, 65, 135, 13);
		}
		return lbFechaIni;
	}
	private JLabel getLbFechaFin() {
		if (lbFechaFin == null) {
			lbFechaFin = new JLabel("Fecha fin:");
			lbFechaFin.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbFechaFin.setBounds(350, 65, 73, 13);
		}
		return lbFechaFin;
	}
	private JLabel getLbTipoActividad() {
		if (lbTipoActividad == null) {
			lbTipoActividad = new JLabel("Tipo de actividad:");
			lbTipoActividad.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbTipoActividad.setBounds(86, 105, 135, 13);
		}
		return lbTipoActividad;
	}
	private JComboBox<String> getCbTipoActividad() {
		if (cbTipoActividad == null) {
			cbTipoActividad = new JComboBox<>();
			cbTipoActividad.setFont(new Font("Tahoma", Font.PLAIN, 12));
			cbTipoActividad.setModel(new DefaultComboBoxModel<>(new String[] {"Aire libre","Deporte","Interior"}));
			cbTipoActividad.setBounds(231, 102, 96, 21);
		}
		return cbTipoActividad;
	}
	private JLabel getLbHoraInicio() {
		if (lbHoraInicio == null) {
			lbHoraInicio = new JLabel("Hora de inicio:");
			lbHoraInicio.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbHoraInicio.setBounds(86, 145, 96, 13);
		}
		return lbHoraInicio;
	}
	private JLabel getLbHoraFin() {
		if (lbHoraFin == null) {
			lbHoraFin = new JLabel("Hora final:");
			lbHoraFin.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbHoraFin.setBounds(86, 185, 96, 13);
		}
		return lbHoraFin;
	}
	private JLabel getLbSala() {
		if (lbSala == null) {
			lbSala = new JLabel("Sala:");
			lbSala.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbSala.setBounds(86, 265, 96, 13);
		}
		return lbSala;
	}
	private JLabel getLbDias() {
		if (lbDias == null) {
			lbDias = new JLabel("Dias:");
			lbDias.setFont(new Font("Tahoma", Font.PLAIN, 12));
			lbDias.setBounds(86, 305, 45, 13);
		}
		return lbDias;
	}
	private JCheckBox getChQuincenal() {
		if (chQuincenal == null) {
			chQuincenal = new JCheckBox("Quincenal");
			chQuincenal.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					onQuincenalChange();
				}
			});
			chQuincenal.setBounds(409, 22, 120, 20);
		}
		return chQuincenal;
	}
	
	private void onQuincenalChange() {
		if (getChQuincenal().isSelected()) {
	        // Bloquear fecha fin y calcularla
			getSpFechaFin().setEnabled(false);
	        actualizarFechaFinQuincenal();
	    } else {
	        // Activar fecha fin editable
	    	getSpFechaFin().setEnabled(true);
	    }
	}
	
	private void actualizarFechaFinQuincenal() {
		LocalDate fechaIni = ((Date) getSpFechaIni().getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		LocalDate fechaFin = fechaIni.plusDays(14);
		getSpFechaFin().setValue(Date.from(fechaFin.atStartOfDay(ZoneId.systemDefault()).toInstant()));
	}
}
