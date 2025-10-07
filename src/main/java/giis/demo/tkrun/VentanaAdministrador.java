package giis.demo.tkrun;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Ventana principal del administrador.
 * Desde aquí se accede a la planificación de actividades.
 */
public class VentanaAdministrador extends JFrame {
    private static final long serialVersionUID = 1L;

    public VentanaAdministrador() {
        setTitle("Panel de Administración");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3, 1, 10, 10));

        JLabel lblTitulo = new JLabel("Menú de Administrador", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

        JButton btnPlanificar = new JButton("Planificar actividades");
        JButton btnSalir = new JButton("Cerrar sesión");

        btnPlanificar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new VentanaPlanificarTrimestre().setVisible(true);
            }
        });

        btnSalir.addActionListener(e -> dispose());

        panel.add(lblTitulo);
        panel.add(btnPlanificar);
        panel.add(btnSalir);

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaAdministrador().setVisible(true));
    }
}
