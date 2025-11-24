package giis.demo.tkrun.view.administrador;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.SolicitanteDto;
import giis.demo.tkrun.service.SolicitanteDao;

public class VentanaGenerarJustificante extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    private JLabel lblSeleccionar;
    private JScrollPane scrollPane;
    private JList<String> listSolicitantes;
    private DefaultListModel<String> modeloLista;

    private JLabel lblTituloLista;
    private JButton btnGenerar;
    private JButton btnCancelar;

    private SolicitanteDao solicitanteDao = new SolicitanteDao();

    public static void main(String[] args) {
	EventQueue.invokeLater(() -> {
	    try {
		VentanaGenerarJustificante frame = new VentanaGenerarJustificante();
		frame.setVisible(true);
	    } catch (Exception e) {
		e.printStackTrace();
	    }
	});
    }

    public VentanaGenerarJustificante() {
	setTitle("Ventana generar justificante");
	setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
	setBounds(100, 100, 620, 360);

	contentPane = new JPanel();
	contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
	setContentPane(contentPane);
	contentPane.setLayout(null);

	contentPane.add(getLblSeleccionar());
	contentPane.add(getScrollPane());
	contentPane.add(getBtnGenerar());
	contentPane.add(getBtnCancelar());

	cargarSolicitantes();
	listeners();
    }

    // ------------------------------------------------------------
    // COMPONENTES
    // ------------------------------------------------------------

    private JLabel getLblSeleccionar() {
	if (lblSeleccionar == null) {
	    lblSeleccionar = new JLabel("Seleccionar solicitante:");
	    lblSeleccionar.setFont(new Font("Tahoma", Font.PLAIN, 14));
	    lblSeleccionar.setBounds(40, 60, 180, 40);
	}
	return lblSeleccionar;
    }

    private JScrollPane getScrollPane() {
	if (scrollPane == null) {
	    scrollPane = new JScrollPane();
	    scrollPane.setBounds(240, 50, 320, 120);
	    scrollPane.setViewportView(getListSolicitantes());
	    scrollPane.setColumnHeaderView(getLblTituloLista());
	}
	return scrollPane;
    }

    private JList<String> getListSolicitantes() {
	if (listSolicitantes == null) {
	    modeloLista = new DefaultListModel<>();
	    listSolicitantes = new JList<>(modeloLista);
	    listSolicitantes.setFont(new Font("Tahoma", Font.PLAIN, 14));
	}
	return listSolicitantes;
    }

    private JLabel getLblTituloLista() {
	if (lblTituloLista == null) {
	    lblTituloLista = new JLabel("Lista solicitantes");
	}
	return lblTituloLista;
    }

    private JButton getBtnGenerar() {
	if (btnGenerar == null) {
	    btnGenerar = new JButton("Generar justificante");
	    btnGenerar.setFont(new Font("Tahoma", Font.PLAIN, 14));
	    btnGenerar.setBounds(40, 240, 180, 45);
	}
	return btnGenerar;
    }

    private JButton getBtnCancelar() {
	if (btnCancelar == null) {
	    btnCancelar = new JButton("Cancelar");
	    btnCancelar.setFont(new Font("Tahoma", Font.PLAIN, 14));
	    btnCancelar.setBounds(380, 240, 180, 45);

	    btnCancelar.addActionListener(e -> dispose());
	}
	return btnCancelar;
    }

    // ------------------------------------------------------------
    // CARGAR DATOS EN JLIST
    // ------------------------------------------------------------

    private void cargarSolicitantes() {
	modeloLista.clear();

	List<SolicitanteDto> lista = solicitanteDao.findAll();

	for (SolicitanteDto s : lista) {
	    modeloLista.addElement(s.getNombre() + " " + s.getApellido() + " - "
		+ s.getDniSolicitantes());
	}
    }

    // ------------------------------------------------------------
    // LISTENERS
    // ------------------------------------------------------------

    private void listeners() {

	btnGenerar.addActionListener(new ActionListener() {

	    @Override
	    public void actionPerformed(ActionEvent e) {

		String seleccionado = listSolicitantes.getSelectedValue();

		if (seleccionado == null) {
		    JOptionPane.showMessageDialog(
			VentanaGenerarJustificante.this,
			"Debe seleccionar un solicitante.", "Aviso",
			JOptionPane.WARNING_MESSAGE);
		    return;
		}

		// --- EXTRAER DNI DEL TEXTO DE LA LISTA ---
		String dni = seleccionado.substring(
		    seleccionado.lastIndexOf(" ") + 1);

		try {
		    // --- GENERAR PDF ---
		    giis.demo.tkrun.service.GenerarJustificanteService.generarJustificante(
			dni);

		    JOptionPane.showMessageDialog(
			VentanaGenerarJustificante.this,
			"Justificante generado correctamente.\n\n" + "DNI: "
			    + dni + "\n",
			"PDF Listo", JOptionPane.INFORMATION_MESSAGE);

		} catch (Exception ex) {
		    ex.printStackTrace();
		    JOptionPane.showMessageDialog(
			VentanaGenerarJustificante.this,
			"Error generando el justificante:\n" + ex.getMessage(),
			"Error", JOptionPane.ERROR_MESSAGE);
		}
	    }
	});
    }
}