package giis.demo.tkrun.view.monitor;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MonitorDto;
import giis.demo.tkrun.view.VentanaMatriculados;

import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.SwingConstants;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VentanaMonitorOpciones extends JFrame {
	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane;
	private MonitorDto mDto;
	private JLabel lblNewLabel;
	private JPanel pnActividades;
	private JButton btHorario;
	private JPanel pnPasarLista;

	/**
	 * Create the frame.
	 */
	public VentanaMonitorOpciones(MonitorDto mD) {
		setResizable(false);
		this.mDto = mD;
		setTitle("Opciones del Monitor");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 561, 350);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setLocationRelativeTo(null);

		setContentPane(contentPane);
		contentPane.setLayout(null);
		contentPane.add(getLblNewLabel());
		contentPane.add(getPnActividades());
		contentPane.add(getBtHorario());
		contentPane.add(getPnPasarLista());
	}
	private JLabel getLblNewLabel() {
		if (lblNewLabel == null) {
			lblNewLabel = new JLabel("Sus actividades, " + mDto.getNombre() + " " + mDto.getApellido());
			lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
			lblNewLabel.setFont(new Font("Tahoma", Font.PLAIN, 24));
			lblNewLabel.setBounds(10, 10, 527, 60);
		}
		return lblNewLabel;
	}
	private JPanel getPnActividades() {
		if (pnActividades == null) {
			pnActividades = new JPanel();
			pnActividades.setBounds(10, 80, 379, 166);
			pnActividades.setLayout(new GridLayout(0, 1, 0, 0));
			crearBotonesActividades();
		}
		return pnActividades;
	}
	
	private void crearBotonesActividades() {
		getPnActividades().removeAll();
		
		if(mDto.getActividadesQueImparte() != null) {
			for(ActividadDto a : mDto.getActividadesQueImparte()) {
				JButton btnActividad = new JButton(a.getNombre());
				JButton btnLista = new JButton("Pasar lista");
				btnActividad.setFont(new Font("Tahoma", Font.PLAIN, 18));
				
				btnActividad.addActionListener(new ActionListener(){
					public void actionPerformed(ActionEvent e) {
						new VentanaMatriculados(a).setVisible(true);
					}
				});
				btnLista.addActionListener(e -> new VentanaPasarLista(a).setVisible(true));
				getPnActividades().add(btnActividad);
				getPnPasarLista().add(btnLista);
			}
		}
		else {
			getPnActividades().add(new JLabel("No tiene actividades disponibles."));
		}
		
		pnActividades.revalidate();
		pnActividades.repaint();
	}
	private JButton getBtHorario() {
		if (btHorario == null) {
			btHorario = new JButton("Ver horario");
			btHorario.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					new VentanaMonitorHorario(mDto).setVisible(true);
				}
			});
			btHorario.setFont(new Font("Tahoma", Font.PLAIN, 18));
			btHorario.setBounds(155, 267, 234, 36);
		}
		return btHorario;
	}
	private JPanel getPnPasarLista() {
		if (pnPasarLista == null) {
			pnPasarLista = new JPanel();
			pnPasarLista.setBounds(412, 80, 125, 166);
			pnPasarLista.setLayout(new GridLayout(0, 1, 0, 0));
		}
		return pnPasarLista;
	}
}
