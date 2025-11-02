package giis.demo.tkrun.view;

import javax.swing.*;

import giis.demo.tkrun.view.administrador.VentanaAdministrador;
import giis.demo.tkrun.view.monitor.VentanaMonitor;
import giis.demo.tkrun.view.solicitante.VentanaSolicitante;

import java.awt.*;

/**
 * Pantalla inicial de la aplicación donde se elige el rol del usuario.
 */
public class VentanaInicio extends JFrame {
    private static final long serialVersionUID = 1L;

    public VentanaInicio() {
        setTitle("Sistema de Actividades - Pantalla Inicial");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JLabel lblTitulo = new JLabel("Seleccione cómo desea entrar", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

        JButton btnSolicitante = new JButton("Entrar como solicitante");
        JButton btnMonitor = new JButton("Entrar como monitor");
        JButton btnAdmin = new JButton("Entrar como administrador");

        // Por ahora, solo el administrador tiene funcionalidad
        btnSolicitante.addActionListener(e ->{
        	VentanaSolicitante ventanasoli = new VentanaSolicitante();
        	ventanasoli.setVisible(true);
        });

        btnMonitor.addActionListener(e -> {
        	VentanaMonitor ventanaMonitor = new VentanaMonitor();
        	ventanaMonitor.setVisible(true);
        });

        btnAdmin.addActionListener(e -> {
            VentanaAdministrador ventanaAdmin = new VentanaAdministrador();
            ventanaAdmin.setVisible(true);
        });

        panel.add(lblTitulo);
        panel.add(btnSolicitante);
        panel.add(btnMonitor);
        panel.add(btnAdmin);

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaInicio().setVisible(true));
    }
}
