package giis.demo.tkrun.view.administrador;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import giis.demo.tkrun.model.SolicitudReservaDto;
import giis.demo.tkrun.service.InstalacionesDao;
import giis.demo.tkrun.service.ReservasSalasDao;
import giis.demo.tkrun.service.SalasDao;
import giis.demo.tkrun.service.SolicitudReservaDao;
import giis.demo.tkrun.service.TarjetaDao;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.util.List;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JButton;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class VentanaSolicitudesReserva extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JLabel lbTitulo;
	private JScrollPane spSolicitudes;
	private JPanel pnBotones;
	private JTable table;
	private JButton btAceptar;
	private JButton btRechazar;
	private SolicitudReservaDao srDao = new SolicitudReservaDao();
	private ReservasSalasDao rsDao = new ReservasSalasDao();
	private TarjetaDao tDao = new TarjetaDao();
	private SalasDao sDao = new SalasDao();
	private InstalacionesDao iDao = new InstalacionesDao();

	/**
	 * Create the frame.
	 */
	public VentanaSolicitudesReserva() {
		setTitle("Solicitudes de reserva pendientes");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(0, 0));
		contentPane.add(getLbTitulo(), BorderLayout.NORTH);
		contentPane.add(getSpSolicitudes(), BorderLayout.CENTER);
		contentPane.add(getPnBotones(), BorderLayout.SOUTH);
		setLocationRelativeTo(null);
		cargarTabla();
	}

	private JLabel getLbTitulo() {
		if (lbTitulo == null) {
			lbTitulo = new JLabel("Solicitudes pendientes");
			lbTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
			lbTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		}
		return lbTitulo;
	}
	private JScrollPane getSpSolicitudes() {
		if (spSolicitudes == null) {
			spSolicitudes = new JScrollPane(getTable());
			spSolicitudes.setViewportView(getTable());
		}
		return spSolicitudes;
	}
	private JPanel getPnBotones() {
		if (pnBotones == null) {
			pnBotones = new JPanel();
			FlowLayout flowLayout = (FlowLayout) pnBotones.getLayout();
			flowLayout.setHgap(50);
			pnBotones.add(getBtAceptar());
			pnBotones.add(getBtRechazar());
		}
		return pnBotones;
	}
	private JTable getTable() {
		if (table == null) {
			table = new JTable();
		}
		return table;
	}
	private JButton getBtAceptar() {
		if (btAceptar == null) {
			btAceptar = new JButton("Aceptar");
			btAceptar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					aceptar();
				}
			});
			btAceptar.setFont(new Font("Tahoma", Font.PLAIN, 16));
		}
		return btAceptar;
	}
	private JButton getBtRechazar() {
		if (btRechazar == null) {
			btRechazar = new JButton("Rechazar");
			btRechazar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					rechazar();
				}
			});
			btRechazar.setFont(new Font("Tahoma", Font.PLAIN, 16));
		}
		return btRechazar;
	}
	
	private void cargarTabla() {
		List<SolicitudReservaDto> lista = srDao.getSolicitudesPendientes();

        String[] columnas = { "ID", "Solicitante", "Sala", "Fecha Inicio", "Fecha Fin", "Hora Inicio", "Hora Fin" };
        Object[][] datos = new Object[lista.size()][6];

        for (int i = 0; i < lista.size(); i++) {
            SolicitudReservaDto s = lista.get(i);
            datos[i][0] = s.getIdSolicitud();
            datos[i][1] = s.getDniSolicitante();
            datos[i][2] = s.getNombreSala();
            datos[i][3] = s.getFechaIni();
            datos[i][4] = s.getFechaFin();
            datos[i][4] = s.getHoraInicio();
            datos[i][5] = s.getHoraFin();
        }

        getTable().setModel(new DefaultTableModel(datos, columnas));
	}
	
	private void aceptar() {
		int row = getTable().getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una solicitud.");
            return;
        }

        int idSolicitud = (int) getTable().getValueAt(row, 0);

        SolicitudReservaDto sol = srDao.getSolicitudesPendientes().stream()
                .filter(s -> s.getIdSolicitud() == idSolicitud)
                .findFirst()
                .orElse(null);

        if (sol == null) return;

        srDao.actualizarEstado(idSolicitud, "aceptada");
        rsDao.crearReservaPuntual(sol.getIdSala(), sol.getFechaIni(), sol.getFechaFin(), sol.getHoraInicio()
        		, sol.getHoraFin(), "Reserva por identidad", 0, sol.getDniSolicitante());

        JOptionPane.showMessageDialog(this, "Solicitud aceptada y reserva creada.");
        cargarTabla();
	}
	
	private void rechazar() {
		int row = getTable().getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una solicitud.");
            return;
        }

        int idSolicitud = (int) getTable().getValueAt(row, 0);
        SolicitudReservaDto sol = srDao.getSolicitudesPendientes().stream()
                .filter(s -> s.getIdSolicitud() == idSolicitud)
                .findFirst()
                .orElse(null);

        srDao.actualizarEstado(idSolicitud, "rechazada");
        
        
        String tarjeta = tDao.obtenerTarjetaPorSolicitante(sol.getDniSolicitante());
        int idInstalacion = sDao.getIdInstalacionBySala(sol.getIdSala());
        double precio = iDao.getPrecioById(idInstalacion);
        
        tDao.simularDevolucion(tarjeta, precio);

        JOptionPane.showMessageDialog(this, "Solicitud rechazada.");
        cargarTabla();
	}
}
