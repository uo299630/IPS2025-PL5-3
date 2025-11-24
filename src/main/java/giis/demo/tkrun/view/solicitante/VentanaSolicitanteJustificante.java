package giis.demo.tkrun.view.solicitante;

import java.awt.Desktop;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.SolicitanteService;

public class VentanaSolicitanteJustificante extends JFrame {
	private static final long serialVersionUID = 1L;

	private SolicitanteDto solicitante;
	private SolicitanteService ss;

	private JPanel panel;
	private JLabel lbJustificante;
	private JButton btGenerar;
	private JButton btSalir;
	private JLabel lbAño;
	private JComboBox<Integer> cbAños;

	public VentanaSolicitanteJustificante(SolicitanteDto solicitante) {
		this.solicitante = solicitante;
		this.ss = new SolicitanteService();
		ss.setSolicitante(solicitante.getDniSolicitantes());

		setTitle("Actividades admitidas");
		setSize(524, 269);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		getContentPane().add(getPanel());
		cargarAños();
	}

	private JPanel getPanel() {
		if (panel == null) {
			panel = new JPanel();
			panel.setLayout(null);
			panel.add(getLbJustificante());
			panel.add(getBtGenerar());
			panel.add(getBtSalir());
			panel.add(getLbAño());
			panel.add(getCbAños());
		}
		return panel;
	}

	private JLabel getLbJustificante() {
		if (lbJustificante == null) {
			lbJustificante = new JLabel("Justificante", SwingConstants.CENTER);
			lbJustificante.setFont(new Font("SansSerif", Font.BOLD, 18));
			lbJustificante.setBounds(51, 21, 400, 40);
		}
		return lbJustificante;
	}

	private JButton getBtGenerar() {
		if (btGenerar == null) {
			btGenerar = new JButton("Generar");
			btGenerar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					generar();
				}
			});
			btGenerar.setBounds(93, 157, 180, 40);
		}
		return btGenerar;
	}

	protected void generar() {
		int año = (int) getCbAños().getSelectedItem();
		if (año == 0) {
			JOptionPane.showMessageDialog(null, "Seleccione un año.");
			return;
		}
		File carpeta = new File("Justificantes/");
		for (File f : carpeta.listFiles()) {
			String nombreArchivo = solicitante.getDniSolicitantes() + "_" + año + ".pdf";
			if (f.getName().equals(nombreArchivo)) {
				try {
					Desktop.getDesktop().open(f);
				} catch (Exception ex) {
					ex.printStackTrace();
					JOptionPane.showMessageDialog(null, "No se pudo abrir el PDF.");
				}
			}
		}

	}

	private JButton getBtSalir() {
		if (btSalir == null) {
			btSalir = new JButton("Volver");
			btSalir.setBounds(293, 157, 120, 40);
			btSalir.addActionListener(e -> dispose());
		}
		return btSalir;
	}

	private JLabel getLbAño() {
		if (lbAño == null) {
			lbAño = new JLabel("Seleccione un año");
			lbAño.setBounds(51, 85, 101, 26);
		}
		return lbAño;
	}

	private JComboBox<Integer> getCbAños() {
		if (cbAños == null) {
			cbAños = new JComboBox<Integer>();
			cbAños.setBounds(162, 88, 87, 23);
		}
		return cbAños;
	}

	private void cargarAños() {
		File carpeta = new File("Justificantes/");
		String dni = solicitante.getDniSolicitantes();

		for (File f : carpeta.listFiles()) {
			String nombre = f.getName();
			if (nombre.startsWith(dni + "_")) {
				try {
					String[] partes = nombre.split("_");
					String añoString = partes[1].replace(".pdf", "");
					int año = Integer.parseInt(añoString);

					getCbAños().addItem(año);
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}

		}
	}

}
