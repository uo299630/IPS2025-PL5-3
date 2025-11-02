package giis.demo.tkrun.view.monitor;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MonitorDto;
import giis.demo.tkrun.model.TrimestreDTO;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.TrimestreDao;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.ActionEvent;
import java.awt.GridLayout;

public class VentanaMonitorHorario extends JFrame {
	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane;
	private JPanel pnSuperior;
	private JLabel lbTrimestre;
	private JComboBox<TrimestreDTO> cbTrimestres;
	private JPanel pnHorario;
	private MonitorDto mD;
	
	private TrimestreDao tDao = new TrimestreDao();
    private ActividadDao aDao = new ActividadDao();

	/**
	 * Create the frame.
	 */
	public VentanaMonitorHorario(MonitorDto mD) {
		this.mD = mD;
		setTitle("Horario");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 699, 433);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setLocationRelativeTo(null);

		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout());
		contentPane.add(getPnSuperior(), BorderLayout.NORTH);
		contentPane.add(getPnHorario(), BorderLayout.CENTER);
	}

	private JPanel getPnSuperior() {
		if (pnSuperior == null) {
			pnSuperior = new JPanel();
			pnSuperior.setLayout(new FlowLayout(FlowLayout.LEFT));
			pnSuperior.add(getLbTrimestre());
			pnSuperior.add(getCbTrimestres());
		}
		return pnSuperior;
	}
	private JLabel getLbTrimestre() {
		if (lbTrimestre == null) {
			lbTrimestre = new JLabel("Selecciona un trimestre:");
			lbTrimestre.setFont(new Font("Tahoma", Font.PLAIN, 18));
		}
		return lbTrimestre;
	}
	private JComboBox<TrimestreDTO> getCbTrimestres() {
		if (cbTrimestres == null) {
			cbTrimestres = new JComboBox<>();
			cargarComboBox();
			cbTrimestres.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					mostrarActividades();
				}
			});
		}
		return cbTrimestres;
	}

	private void cargarComboBox() {
		getCbTrimestres().removeAllItems();
		
		List<TrimestreDTO> trimestres = tDao.getAllTrimestres();
		if(trimestres.isEmpty()) {
			getCbTrimestres().setEnabled(false);
			getPnSuperior().add(new JLabel("No existen trimestres"));
			return;
		}
		
		for(TrimestreDTO t : trimestres) {
			getCbTrimestres().addItem(t);
		}
		getCbTrimestres().setSelectedIndex(-1);
	}
	private JPanel getPnHorario() {
		if (pnHorario == null) {
			pnHorario = new JPanel();
			pnHorario.setLayout(new GridLayout(0, 1, 5, 5));
		}
		return pnHorario;
	}
	
	private void mostrarActividades() {
		
	    
		TrimestreDTO seleccionado = (TrimestreDTO) getCbTrimestres().getSelectedItem();
		if (seleccionado == null)
            return;
		
		List<ActividadDto> actividades = aDao.getActividadesPorMonitorYTrimestre(mD.getDniMonitores(), 
				seleccionado.getId());
		getPnHorario().removeAll();
		
		if(actividades.isEmpty()) {
			getPnHorario().add(new JLabel("No tiene actividades para este trimestre.", JLabel.CENTER));
		}
		else {
			for(ActividadDto a : actividades) {
				JPanel p = new JPanel(new BorderLayout());
				p.setBorder(BorderFactory.createLineBorder(Color.GRAY));
				p.add(new JLabel(a.getNombre() + " (" + a.getDias() + ")"), BorderLayout.CENTER);
				p.add(new JLabel("Duración: " + a.getDuracion() + " min"), BorderLayout.EAST);
				getPnHorario().add(p);
			}
		}
		getPnHorario().revalidate();
		getPnHorario().repaint();
	}
}
