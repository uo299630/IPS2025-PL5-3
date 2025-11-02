package giis.demo.tkrun.view.administrador;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.ListaEsperaDto;
import giis.demo.tkrun.model.MatriculaDto;
import giis.demo.tkrun.service.ListaEsperaDao;
import giis.demo.tkrun.service.MatriculaDao;

public class VentanaAnularMatricula extends JFrame {

    private static final long serialVersionUID = 1L;

    private final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // DAOs
    private final MatriculaDao mDao = new MatriculaDao();
    private final ListaEsperaDao leDao = new ListaEsperaDao();

    // UI
    private JPanel contentPane;
    private JCheckBox chckbxCausaJustificada;
    private JLabel lblMatricula;
    private JComboBox<ComboItem> comboMatriculas;
    private JLabel lblMotivoAnulacion;
    private JTextField txtMotivo;
    private JButton btnAnularMatricula;
    private JButton btnVolver;

    /**
     * Launch.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                VentanaAnularMatricula frame = new VentanaAnularMatricula();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public VentanaAnularMatricula() {
        setTitle("Anular matrícula");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 636, 320);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(8, 8, 8, 8));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        contentPane.add(getLblMatricula());
        contentPane.add(getComboMatriculas());
        contentPane.add(getChckbxCausaJustificada());
        contentPane.add(getLblMotivoAnulacion());
        contentPane.add(getTxtMotivo());
        contentPane.add(getBtnAnularMatricula());
        contentPane.add(getBtnVolver());

        // Cargar matrículas activas
        cargarMatriculasActivasEnCombo();
    }

    // ---------- Componentes ----------
    private JLabel getLblMatricula() {
        if (lblMatricula == null) {
            lblMatricula = new JLabel("Seleccione la matrícula a anular:");
            lblMatricula.setFont(new Font("Tahoma", Font.PLAIN, 14));
            lblMatricula.setBounds(20, 20, 250, 25);
        }
        return lblMatricula;
    }

    private JComboBox<ComboItem> getComboMatriculas() {
        if (comboMatriculas == null) {
            comboMatriculas = new JComboBox<>();
            comboMatriculas.setBounds(241, 20, 355, 25);
        }
        return comboMatriculas;
    }

    private JCheckBox getChckbxCausaJustificada() {
        if (chckbxCausaJustificada == null) {
            chckbxCausaJustificada = new JCheckBox("Anulación con causa justificada");
            chckbxCausaJustificada.setFont(new Font("Tahoma", Font.PLAIN, 14));
            chckbxCausaJustificada.setBounds(20, 70, 260, 25);
        }
        return chckbxCausaJustificada;
    }

    private JLabel getLblMotivoAnulacion() {
        if (lblMotivoAnulacion == null) {
            lblMotivoAnulacion = new JLabel("Motivo de la anulación:");
            lblMotivoAnulacion.setFont(new Font("Tahoma", Font.PLAIN, 14));
            lblMotivoAnulacion.setBounds(20, 120, 200, 25);
        }
        return lblMotivoAnulacion;
    }

    private JTextField getTxtMotivo() {
        if (txtMotivo == null) {
            txtMotivo = new JTextField();
            txtMotivo.setBounds(220, 120, 376, 28);
        }
        return txtMotivo;
    }

    private JButton getBtnAnularMatricula() {
        if (btnAnularMatricula == null) {
            btnAnularMatricula = new JButton("Anular matrícula");
            btnAnularMatricula.setFont(new Font("Tahoma", Font.PLAIN, 14));
            btnAnularMatricula.setBounds(20, 210, 180, 40);
            btnAnularMatricula.addActionListener(new ActionListener() {
                @Override public void actionPerformed(ActionEvent e) {
                	
                    anularYReasignar();
                }
            });
        }
        return btnAnularMatricula;
    }

    private JButton getBtnVolver() {
        if (btnVolver == null) {
            btnVolver = new JButton("Volver");
            btnVolver.setFont(new Font("Tahoma", Font.PLAIN, 14));
            btnVolver.setBounds(399, 210, 180, 40);
            btnVolver.addActionListener(ev -> dispose());
        }
        return btnVolver;
    }

    // ---------- Lógica ----------
    private void cargarMatriculasActivasEnCombo() {
        getComboMatriculas().removeAllItems();
        try {
            // Necesitas tener en MatriculaDao un método como:
            // List<MatriculaDto> listarActivas()
            List<MatriculaDto> lista = mDao.listarActivas();
            if (lista == null || lista.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay matrículas activas.", "Info",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            for (MatriculaDto m : lista) {
                String label = etiquetaMatricula(m);
                getComboMatriculas().addItem(new ComboItem(m.getIdMatricula(), label));
            }
            // Selección por defecto
            if (getComboMatriculas().getItemCount() > 0) {
                getComboMatriculas().setSelectedIndex(0);
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Error cargando matrículas: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String etiquetaMatricula(MatriculaDto m) {
        StringBuilder sb = new StringBuilder();
        sb.append("[Id ").append(m.getIdMatricula()).append("] ")
          .append(m.getDniSolicitante() != null ? m.getDniSolicitante() : "?")
          .append(" | Act: ").append(m.getIdActividad());

        if (m.getFechaIni() != null) {
            sb.append(" | ").append(FMT.format(m.getFechaIni()));
        }
        if (m.getFechaFin() != null) {
            sb.append(" - ").append(FMT.format(m.getFechaFin()));
        }
        return sb.toString();
    }

    private void anularYReasignar() {
    	ComboItem sel = (ComboItem) getComboMatriculas().getSelectedItem();
        if (!validarSeleccion(sel)) return;

        int idMatricula = sel.id;

        MatriculaDto m = cargarMatriculaSegura(idMatricula);
        if (m == null) return; // ya mostró mensaje

        if (!darDeBajaSegura(idMatricula)) return; // ya mostró mensaje

        procesarDevolucionSiJustificada(m, idMatricula);

        reasignarSiguienteListaEspera(m, idMatricula);

        // refrescar UI
        cargarMatriculasActivasEnCombo();
    }
    private boolean validarSeleccion(ComboItem sel) {
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una matrícula.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private MatriculaDto cargarMatriculaSegura(int idMatricula) {
        try {
            MatriculaDto m = mDao.findById(idMatricula);
            if (m == null) {
                JOptionPane.showMessageDialog(this, "La matrícula " + idMatricula + " ya no existe.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
            }
            return m;
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Error leyendo matrícula id=" + idMatricula + ": " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private boolean darDeBajaSegura(int idMatricula) {
        try {
            mDao.darDeBaja(idMatricula);
            return true;
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Error al dar de baja la matrícula " + idMatricula + ":\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void procesarDevolucionSiJustificada(MatriculaDto m, int idMatricula) {
        if (!getChckbxCausaJustificada().isSelected()) return;

        BigDecimal importe = m.getPrecio();
        if (importe == null) { //  por si el DTO no trae precio
            try { importe = mDao.obtenerPrecioMatricula(idMatricula); }
            catch (RuntimeException ignore) { /* dejamos null */ }
        }
        if (importe == null) importe = BigDecimal.ZERO;

        // Caso sea necesario se puede invocar un metodo para devolver el importe a la base de datos.
        
        String motivo = getTxtMotivo().getText();
        if (motivo == null || motivo.isBlank()) motivo = "Causa justificada";

        JOptionPane.showMessageDialog(this,
            "Anulación con causa justificada.\n" +
            "Importe a devolver: " + importe + " €\n" +
            "Motivo: " + motivo,
            "Devolución", JOptionPane.INFORMATION_MESSAGE);
    }

    private void reasignarSiguienteListaEspera(MatriculaDto m, int idMatricula) {
        final int idActividad = m.getIdActividad();

        try {
            List<ListaEsperaDto> cola = leDao.listarPorActividad(idActividad);
            if (cola == null || cola.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Matrícula anulada. No hay nadie en lista de espera para la actividad " + idActividad + ".",
                    "Información", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            ListaEsperaDto siguiente = cola.get(0);

            BigDecimal precio = m.getPrecio();
            if (precio == null) precio = mDao.obtenerPrecioMatricula(idMatricula);
            if (precio == null) {
                JOptionPane.showMessageDialog(this,
                    "Matrícula anulada. No se pudo determinar precio para reasignar desde la lista de espera.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            mDao.crearMatricula(siguiente.getDniSolicitante(), idActividad, precio);
            leDao.darDeBajaEnListaEspera(siguiente.getDniSolicitante(), idActividad);

            JOptionPane.showMessageDialog(this,
                "Reasignado " + siguiente.getDniSolicitante() +
                " a la actividad " + idActividad + ".",
                "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                "La matrícula se anuló, pero falló la reasignación desde la lista de espera:\n" + ex.getMessage(),
                "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }


    // --------- Item para combo (id + etiqueta) ----------
    private static class ComboItem {
        final int id;
        final String label;
        ComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }
        @Override public String toString() { return label; }
    }
}
