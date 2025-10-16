package giis.demo.tkrun.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.SolicitanteService;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VentanaSolicitanteOpciones extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private SolicitanteDto solicitante;

    public VentanaSolicitanteOpciones(SolicitanteDto solicitante) {
        this.solicitante = solicitante;

        setTitle("Panel del Solicitante");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 500, 350);
        setLocationRelativeTo(null);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPane.setLayout(new GridLayout(4, 1, 10, 10));
        setContentPane(contentPane);

        JLabel lblTitulo = new JLabel("Bienvenido, " + solicitante.getNombre());
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
        contentPane.add(lblTitulo);

        JButton btnVerHorario = new JButton("Ver horario trimestral");
        btnVerHorario.setFont(new Font("Tahoma", Font.PLAIN, 16));
        btnVerHorario.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new VentanaSolicitanteHorarios(solicitante).setVisible(true);
            }
        });
        contentPane.add(btnVerHorario);

        JButton btnMisActividades = new JButton("Ver mis actividades");
        btnMisActividades.setFont(new Font("Tahoma", Font.PLAIN, 16));
        btnMisActividades.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
               // new VentanaSolicitanteHorarios(solicitante).setVisible(true);
            }
        });
        contentPane.add(btnMisActividades);

        JButton btnSalir = new JButton("Cerrar sesión");
        btnSalir.setFont(new Font("Tahoma", Font.PLAIN, 16));
        btnSalir.addActionListener(e -> dispose());
        contentPane.add(btnSalir);
    }
}
