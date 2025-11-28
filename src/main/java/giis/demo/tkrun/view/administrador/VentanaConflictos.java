package giis.demo.tkrun.view.administrador;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import giis.demo.tkrun.service.ConflictoHorario;

public class VentanaConflictos extends JFrame {

	private static final long serialVersionUID = 1L;

	public VentanaConflictos(List<ConflictoHorario> conflictos) {

		setTitle("Conflictos de horario");
		setSize(400, 300);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(10, 10));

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

		JPanel pnBoton = new JPanel();
		JButton btnVolverConflictos = new JButton("Volver");
		btnVolverConflictos.addActionListener(e -> dispose());
		pnBoton.add(btnVolverConflictos);
		add(pnBoton, BorderLayout.SOUTH);
	}
}