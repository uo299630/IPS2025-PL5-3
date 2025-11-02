package giis.demo.tkrun.view.administrador;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.model.TrimestreDTO;
import giis.demo.tkrun.service.MatriculaDao;
import giis.demo.tkrun.service.SolicitanteDao;
import giis.demo.tkrun.service.TrimestreDao;
import javax.swing.JButton;

public class VentanaEstadoSolicitante extends JFrame {
    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private JLabel lblSeleccionarTrimestre;
    private JComboBox<TrimestreDTO> comboBoxTrimestres;
    private JLabel lblSolicitante;
    private JComboBox<SolicitanteDto> comboBoxSolicitantes;
    private JTextArea textAreaEstadoActividades;

    private final TrimestreDao trimestreDao = new TrimestreDao();
    private final SolicitanteDao solicitanteDao = new SolicitanteDao();
    private MatriculaDao matricula = new MatriculaDao();

    private boolean cargando = false;
    private JButton btnVolver;
    
   

    public VentanaEstadoSolicitante() {
        setTitle("Ventana Estado Solicitante");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 929, 459);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5,5,5,5));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        contentPane.add(getLblSeleccionarTrimestre());
        contentPane.add(getComboBoxTrimestres());
        contentPane.add(getLblSolicitante());
        contentPane.add(getComboBoxSolicitantes());
        contentPane.add(getTextAreaEstadoActividades());
        contentPane.add(getBtnVolver());

     

        // Carga inicial (ya existen ambos combos)
        cargarTrimestres();
    }

    // --- Componentes (sin llamadas a cargar*) ---
    private JLabel getLblSeleccionarTrimestre() {
        if (lblSeleccionarTrimestre == null) {
            lblSeleccionarTrimestre = new JLabel("Seleccione el trimestre:");
            lblSeleccionarTrimestre.setFont(new Font("Tahoma", Font.PLAIN, 14));
            lblSeleccionarTrimestre.setBounds(36, 48, 170, 34);
        }
        return lblSeleccionarTrimestre;
    }

    private JComboBox<SolicitanteDto> getComboBoxSolicitantes() {
	    if (comboBoxSolicitantes == null) {
	        comboBoxSolicitantes = new JComboBox<>();
	        comboBoxSolicitantes.addActionListener(new ActionListener() {
	        	public void actionPerformed(ActionEvent e) {
	        		if (!cargando) onCambioSolicitante();
	        	}
	        });
	        comboBoxSolicitantes.setFont(new Font("Tahoma", Font.PLAIN, 14));
	        comboBoxSolicitantes.setBounds(578, 48, 300, 34);
	    }
	    return comboBoxSolicitantes;
	}

	private JComboBox<TrimestreDTO> getComboBoxTrimestres() {
        if (comboBoxTrimestres == null) {
            comboBoxTrimestres = new JComboBox<>();
            comboBoxTrimestres.addActionListener(new ActionListener() {
            	public void actionPerformed(ActionEvent e) {
            		if(!cargando) onCambioTrimestre();
            	}
            });
            comboBoxTrimestres.setFont(new Font("Tahoma", Font.PLAIN, 14));
            comboBoxTrimestres.setBounds(184, 48, 230, 34);
        }
        return comboBoxTrimestres;
    }

    private JLabel getLblSolicitante() {
        if (lblSolicitante == null) {
            lblSolicitante = new JLabel("Seleccione solicitante:");
            lblSolicitante.setFont(new Font("Tahoma", Font.PLAIN, 14));
            lblSolicitante.setBounds(424, 48, 160, 34);
        }
        return lblSolicitante;
    }

    private JTextArea getTextAreaEstadoActividades() {
        if (textAreaEstadoActividades == null) {
            textAreaEstadoActividades = new JTextArea();
            textAreaEstadoActividades.setEditable(false);
            textAreaEstadoActividades.setBounds(36, 165, 852, 174);
        }
        return textAreaEstadoActividades;
    }

    // --- Carga de datos ---
    private void cargarTrimestres() {
    	 cargando = true;
    	    try {
    	        JComboBox<TrimestreDTO> cbTri = getComboBoxTrimestres();
    	        cbTri.removeAllItems();

    	        List<TrimestreDTO> trimestres = trimestreDao.getAllTrimestres();
    	        if (trimestres == null || trimestres.isEmpty()) {
    	            JOptionPane.showMessageDialog(this, "No hay trimestres.", "Info",
    	                    JOptionPane.INFORMATION_MESSAGE);
    	            textAreaEstadoActividades.setText(""); // limpia por si acaso
    	            return;
    	        }

    	        for (TrimestreDTO t : trimestres) {
    	            cbTri.addItem(t);
    	        }

    	        if (cbTri.getItemCount() > 0) {
    	            cbTri.setSelectedIndex(0);
    	        }

    	        // Carga dependiente
    	        cargarSolicitantesDelTrimestreSeleccionado();

    	    } catch (RuntimeException ex) {
    	        JOptionPane.showMessageDialog(this, "Error cargando trimestres: " + ex.getMessage(),
    	                "Error", JOptionPane.ERROR_MESSAGE);
    	    } finally {
    	        cargando = false; // <-- IMPORTANTE
    	    }
    }

    private void cargarSolicitantesDelTrimestreSeleccionado() {
    	
    	cargando = true;
        try {
            JComboBox<SolicitanteDto> cbSol = getComboBoxSolicitantes();
            cbSol.removeAllItems();

            TrimestreDTO sel = (TrimestreDTO) getComboBoxTrimestres().getSelectedItem();
            if (sel == null) {
                textAreaEstadoActividades.setText("");
                return;
            }

            List<SolicitanteDto> lista = solicitanteDao.listarPorTrimestre(sel.getId());
            if (lista == null || lista.isEmpty()) {
                textAreaEstadoActividades.setText(
                    "No hay solicitantes con matrícula en este trimestre."
                );
                return;
            }

            for (SolicitanteDto s : lista) {
                cbSol.addItem(s);
            }

            if (cbSol.getItemCount() > 0) {
                cbSol.setSelectedIndex(0);
            }

            // Solo mostramos si ya terminó la carga
            mostrarEstadoSolicitanteSeleccionado();

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Error cargando solicitantes: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            cargando = false; // <-- IMPORTANTE
        }
    }

    // --- Eventos ---
    private void onCambioTrimestre() {
        cargarSolicitantesDelTrimestreSeleccionado();
    }

    private void onCambioSolicitante() {
        mostrarEstadoSolicitanteSeleccionado();
    }

    // --- Mostrar estado (rellena el textarea). Implementa aquí tu consulta real ---
    private void mostrarEstadoSolicitanteSeleccionado() {
    	 // Limpia por si acaso
        textAreaEstadoActividades.setText("");

        // Selecciones actuales
        SolicitanteDto s = (SolicitanteDto) getComboBoxSolicitantes().getSelectedItem();
        TrimestreDTO  t = (TrimestreDTO)  getComboBoxTrimestres().getSelectedItem();
        if (s == null || t == null) return;

        try {
            // Tu DAO: actividades del solicitante en el trimestre
            List<ActividadDto> actividades =
                matricula.listarActividadesDeSolicitanteEnTrimestre_actividades(
                    s.getDniSolicitantes(), t.getId()
                );

            StringBuilder sb = new StringBuilder();
            sb.append("Solicitante: ")
              .append(s.getNombre()).append(" ").append(s.getApellido())
              .append(" (").append(s.getDniSolicitantes()).append(")\n");
            sb.append("Trimestre: ")
              .append(t.getId()).append("  ")
              .append(t.getFechaIni()).append(" - ").append(t.getFechaFin())
              .append("\n\n");

            if (actividades == null || actividades.isEmpty()) {
                sb.append("No tiene inscripciones en este trimestre.");
            } else {
                sb.append("Actividades:\n");
                for (ActividadDto a : actividades) {
                    
                    sb.append("• ").append(a.toString()).append("\n");
                }
            }

            textAreaEstadoActividades.setText(sb.toString());

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Error cargando estado: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
	private JButton getBtnVolver() {
		if (btnVolver == null) {
			btnVolver = new JButton("Volver");
			btnVolver.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					dispose();
				}
			});
			btnVolver.setBounds(741, 367, 147, 46);
		}
		return btnVolver;
	}
}
