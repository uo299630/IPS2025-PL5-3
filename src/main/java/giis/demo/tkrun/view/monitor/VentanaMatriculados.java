package giis.demo.tkrun.view.monitor;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.MatriculaDisplayDto;
import giis.demo.tkrun.service.ActividadDao;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.util.List;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class VentanaMatriculados extends JFrame {
	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane;
	private JLabel lbTitulo;
	private JPanel pnListado;
	private JScrollPane sPMatriculados;
	private JTable tablaMatriculados;
	DefaultTableModel model;
	private ActividadDto aDto;
	private ActividadDao aDao = new ActividadDao();
	private JButton btPasarLista;

	/**
	 * Create the frame.
	 */
	public VentanaMatriculados(ActividadDto aDto) {
		this.aDto = aDto;
		setTitle("Matriculados en la actividad " + aDto.getNombre());
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 944, 539);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setLocationRelativeTo(null);

		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(0, 0));
		contentPane.add(getLbTitulo(), BorderLayout.NORTH);
		contentPane.add(getPnListado(), BorderLayout.CENTER);
		contentPane.add(getBtPasarLista(), BorderLayout.SOUTH);
	}

	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Matriculados");
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
			lbTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		}
		return lbTitulo;
	}
	private JPanel getPnListado() {
		if (pnListado == null) {
			pnListado = new JPanel();
			pnListado.setLayout(new BorderLayout(0, 0));
			pnListado.add(getSPMatriculados());
		}
		return pnListado;
	}
	private JScrollPane getSPMatriculados() {
		if (sPMatriculados == null) {
			sPMatriculados = new JScrollPane(getTablaMatriculados());
			sPMatriculados.setViewportView(getTablaMatriculados());
		}
		return sPMatriculados;
	}
	private JTable getTablaMatriculados() {
		if (tablaMatriculados == null) {
			String[] columnas = {"DNI", "Nombre", "Apellido", "Tiene Tarjeta", "Estado de la matricula"};
			model = new DefaultTableModel(columnas, 0) {
		    	 private static final long serialVersionUID = 1L;

				@Override
		        public boolean isCellEditable(int row, int column) {
		            return false; // Ninguna celda editable
		        }
		     };
			tablaMatriculados = new JTable(model);
			tablaMatriculados.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
			cargarDatos();
		}
		return tablaMatriculados;
	}
	
	private void cargarDatos() {
		List<MatriculaDisplayDto> matriculados = aDao.getMatriculadosPorActividad(aDto.getIdActividad());
		
		for(MatriculaDisplayDto m : matriculados) {
			model.addRow(new Object[] {
				m.getSolicitante().getDniSolicitantes(),
				m.getSolicitante().getNombre(),
				m.getSolicitante().getApellido(),
				m.getSolicitante().isTieneTarjeta() ? "Sí" : "No",
				m.getEstadoActSolicitante()
			});
		}
	}
	private JButton getBtPasarLista() {
		if (btPasarLista == null) {
			btPasarLista = new JButton("Pasar Lista");
			btPasarLista.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					new VentanaPasarLista(aDto).setVisible(true);
				}
			});
			btPasarLista.setFont(new Font("Tahoma", Font.PLAIN, 18));
		}
		return btPasarLista;
	}
}
