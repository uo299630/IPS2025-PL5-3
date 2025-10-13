package giis.demo.tkrun.view;

import javax.swing.*;

import giis.demo.tkrun.service.SolicitanteService;

import java.awt.*;
import java.awt.event.*;

/**
 * Ventana principal del administrador.
 * Desde aquí se accede a la planificación de actividades.
 */
public class VentanaSolicitanteHorarios extends JFrame {
    private static final long serialVersionUID = 1L;
    private JLabel lbHorario;
    private JLabel lbTrimestr;
    private JRadioButton rdButtonTrimestre1;
    private final ButtonGroup buttonGroup = new ButtonGroup();
    private JRadioButton rdButtonTrimestre2;
    private JRadioButton rdButtonTrimestre3;
    private JScrollPane scrollPane;
    private JTextArea txtAreaActividades;
    private SolicitanteService ss;

    public VentanaSolicitanteHorarios() {
    	ss = new SolicitanteService();
        setTitle("Panel de Administración");
        setSize(700, 492);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();

        JLabel lblTitulo = new JLabel("Menú Solicitante", SwingConstants.CENTER);
        lblTitulo.setBounds(100, 0, 520, 103);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        JButton btnSalir = new JButton("Cerrar sesión");
        btnSalir.setBounds(27, 369, 226, 76);

        btnSalir.addActionListener(e -> dispose());
        panel.setLayout(null);

        panel.add(lblTitulo);
        panel.add(btnSalir);

        getContentPane().add(panel);
        panel.add(getLbHorario());
        panel.add(getLbTrimestr());
        panel.add(getRdButtonTrimestre1());
        panel.add(getRdButtonTrimestre2());
        panel.add(getRdButtonTrimestre3());
        panel.add(getScrollPane());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaSolicitanteHorarios().setVisible(true));
    }
	private JLabel getLbHorario() {
		if (lbHorario == null) {
			lbHorario = new JLabel("Horario semanal de actividades deportivas:");
			lbHorario.setFont(new Font("Tahoma", Font.PLAIN, 14));
			lbHorario.setHorizontalAlignment(SwingConstants.CENTER);
			lbHorario.setBounds(197, 80, 333, 33);
		}
		return lbHorario;
	}
	private JLabel getLbTrimestr() {
		if (lbTrimestr == null) {
			lbTrimestr = new JLabel("Seleccione un trimestre:");
			lbTrimestr.setFont(new Font("Tahoma", Font.PLAIN, 16));
			lbTrimestr.setBounds(27, 113, 178, 22);
		}
		return lbTrimestr;
	}
	private JRadioButton getRdButtonTrimestre1() {
		if (rdButtonTrimestre1 == null) {
			rdButtonTrimestre1 = new JRadioButton("Trimestre 1");
			rdButtonTrimestre1.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					writeActividades(1);
				}
			});
			buttonGroup.add(rdButtonTrimestre1);
			rdButtonTrimestre1.setBounds(27, 147, 102, 20);
		}
		return rdButtonTrimestre1;
	}
	protected void writeActividades(int trimestre) {
		getTxtAreaActividades().setText(ss.getActividades(trimestre));
		
		
	}

	private JRadioButton getRdButtonTrimestre2() {
		if (rdButtonTrimestre2 == null) {
			rdButtonTrimestre2 = new JRadioButton("Trimestre 2");
			rdButtonTrimestre2.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					writeActividades(2);
				}
			});
			buttonGroup.add(rdButtonTrimestre2);
			rdButtonTrimestre2.setBounds(143, 147, 102, 20);
		}
		return rdButtonTrimestre2;
	}
	private JRadioButton getRdButtonTrimestre3() {
		if (rdButtonTrimestre3 == null) {
			rdButtonTrimestre3 = new JRadioButton("Trimestre 3");
			rdButtonTrimestre3.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					writeActividades(3);
				}
			});
			buttonGroup.add(rdButtonTrimestre3);
			rdButtonTrimestre3.setBounds(269, 147, 102, 20);
		}
		return rdButtonTrimestre3;
	}
	private JScrollPane getScrollPane() {
		if (scrollPane == null) {
			scrollPane = new JScrollPane();
			scrollPane.setBounds(27, 173, 649, 192);
			scrollPane.setViewportView(getTxtAreaActividades());
		}
		return scrollPane;
	}
	private JTextArea getTxtAreaActividades() {
		if (txtAreaActividades == null) {
			txtAreaActividades = new JTextArea();
			txtAreaActividades.setFont(new Font("Monospaced", Font.PLAIN, 15));
			txtAreaActividades.setEditable(false);
		}
		return txtAreaActividades;
	}
}
