package giis.demo.tkrun.view;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.border.EmptyBorder;

import giis.demo.tkrun.model.ActividadDto;
import giis.demo.tkrun.model.TrimestreDTO;
import giis.demo.tkrun.service.ActividadDao;
import giis.demo.tkrun.service.TrimestreDao;

public class VentanaPublicarActividadesTrimestre extends JFrame {

    private static final long serialVersionUID = 1L;

    
    private JPanel contentPane;
    private JComboBox<ComboItem> comboBoxTrimestres;
    private JComboBox<ComboItem> comboBoxActividades;
    private JLabel lblTrimestre;
    private JLabel lblActividades;
    private JTextPane textPaneActividades;
    private JButton btnCancelar;
    private JButton btnPublicar;
    private JCheckBox chckbxActividades;

    
    private final TrimestreDao trimestreDao = new TrimestreDao();
    private final ActividadDao actividadDao = new ActividadDao();

    
    private int trimestreActualId = -1;
    private final List<ActividadDto> actividadesTrimestre = new ArrayList<>();
    private final List<Integer> seleccionadas = new ArrayList<>();

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                VentanaPublicarActividadesTrimestre frame = new VentanaPublicarActividadesTrimestre();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public VentanaPublicarActividadesTrimestre() {
        setTitle("Publicar Actividades Trimestre");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 787, 465);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        contentPane.add(getChckbxActividades());
        contentPane.add(getLblTrimestre());
        contentPane.add(getComboBoxTrimestres());
        contentPane.add(getLblActividades());
        contentPane.add(getComboBoxActividades());
        contentPane.add(getTextPaneActividades());
        contentPane.add(getBtnCancelar());
        contentPane.add(getBtnPublicar());

        // Eventos
        getBtnCancelar().addActionListener(e -> iniciar());
        getBtnPublicar().addActionListener(e -> onPublicar());
        getComboBoxTrimestres().addActionListener(e -> onTrimestreSeleccionado());

        // Selección una-a-una (cuando NO está marcado “todas”)
        getComboBoxActividades().addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (getChckbxActividades().isSelected()) return;
                ComboItem it = (ComboItem) getComboBoxActividades().getSelectedItem();
                if (it == null) return;
                if (!seleccionadas.contains(it.getId())) {
                    seleccionadas.add(it.getId());
                    renderSeleccionadas();
                }
            }
        });

        iniciar();
    }

    private void iniciar() {
        iniciarEnCero();
        cargarTrimestresEnCombo();
    }

    // ---------- Getters UI ----------
    private JCheckBox getChckbxActividades() {
        if (chckbxActividades == null) {
            chckbxActividades = new JCheckBox("Seleccionar todas las actividades");
            chckbxActividades.setFont(new Font("Tahoma", Font.PLAIN, 14));
            chckbxActividades.setBounds(336, 30, 233, 23);
            chckbxActividades.addActionListener(e -> {
                if (trimestreActualId <= 0) return;
                if (chckbxActividades.isSelected()) {
                    seleccionarTodas();
                } else {
                    limpiarSeleccion();
                }
            });
        }
        return chckbxActividades;
    }

    private JComboBox<ComboItem> getComboBoxTrimestres() {
        if (comboBoxTrimestres == null) {
            comboBoxTrimestres = new JComboBox<>();
            comboBoxTrimestres.setBounds(113, 74, 213, 22);
        }
        return comboBoxTrimestres;
    }

    private JLabel getLblTrimestre() {
        if (lblTrimestre == null) {
            lblTrimestre = new JLabel("Trimestre: ");
            lblTrimestre.setFont(new Font("Tahoma", Font.PLAIN, 14));
            lblTrimestre.setBounds(39, 72, 76, 22);
        }
        return lblTrimestre;
    }

    private JLabel getLblActividades() {
        if (lblActividades == null) {
            lblActividades = new JLabel("Actividades: ");
            lblActividades.setFont(new Font("Tahoma", Font.PLAIN, 14));
            lblActividades.setBounds(336, 72, 91, 22);
        }
        return lblActividades;
    }

    private JComboBox<ComboItem> getComboBoxActividades() {
        if (comboBoxActividades == null) {
            comboBoxActividades = new JComboBox<>();
            comboBoxActividades.setBounds(437, 74, 282, 22);
        }
        return comboBoxActividades;
    }

    private JTextPane getTextPaneActividades() {
        if (textPaneActividades == null) {
            textPaneActividades = new JTextPane();
            textPaneActividades.setEditable(false);
            textPaneActividades.setBounds(39, 144, 680, 194);
        }
        return textPaneActividades;
    }

    private JButton getBtnCancelar() {
        if (btnCancelar == null) {
            btnCancelar = new JButton("Cancelar");
            btnCancelar.setFont(new Font("Tahoma", Font.PLAIN, 14));
            btnCancelar.setBounds(525, 364, 194, 43);
        }
        return btnCancelar;
    }

    private JButton getBtnPublicar() {
        if (btnPublicar == null) {
            btnPublicar = new JButton("Publicar");
            btnPublicar.setFont(new Font("Tahoma", Font.PLAIN, 14));
            btnPublicar.setBounds(66, 364, 194, 43);
        }
        return btnPublicar;
    }

    
    private void iniciarEnCero() {
        getComboBoxTrimestres().setModel(new DefaultComboBoxModel<>());
        getComboBoxTrimestres().setSelectedIndex(-1);
        getComboBoxActividades().setModel(new DefaultComboBoxModel<>());
        getComboBoxActividades().setSelectedIndex(-1);
        getTextPaneActividades().setText("");
        getBtnPublicar().setEnabled(false);
        trimestreActualId = -1;
        actividadesTrimestre.clear();
        seleccionadas.clear();
        if (chckbxActividades != null) chckbxActividades.setSelected(false);
    }

    private void cargarTrimestresEnCombo() {
        getComboBoxTrimestres().removeAllItems();
        List<TrimestreDTO> trimestres;
        try {
            trimestres = trimestreDao.getAllTrimestres();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Error cargando trimestres: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (trimestres != null && !trimestres.isEmpty()) {
            for (TrimestreDTO t : trimestres) {
                String label = "ID " + t.getId();
                LocalDate ini = t.getFechaIni();
                LocalDate fin = t.getFechaFin();
                if (ini != null) label += " | " + ini;
                if (fin != null) label += " a " + fin;
                getComboBoxTrimestres().addItem(new ComboItem(t.getId(), label));
            }
            getComboBoxTrimestres().setSelectedIndex(0);
            getBtnPublicar().setEnabled(true);
            onTrimestreSeleccionado();
        } else {
            getBtnPublicar().setEnabled(false);
            getComboBoxActividades().removeAllItems();
            getTextPaneActividades().setText("");
        }
    }

    private void onTrimestreSeleccionado() {
        ComboItem item = (ComboItem) getComboBoxTrimestres().getSelectedItem();
        if (item == null) {
            getBtnPublicar().setEnabled(false);
            getComboBoxActividades().removeAllItems();
            getTextPaneActividades().setText("");
            trimestreActualId = -1;
            actividadesTrimestre.clear();
            seleccionadas.clear();
            return;
        }
        getBtnPublicar().setEnabled(true);
        trimestreActualId = item.getId();
        cargarActividadesDeTrimestre(trimestreActualId);
        if (getChckbxActividades().isSelected()) {
            seleccionarTodas();
        } else {
            limpiarSeleccion();
        }
    }

    private void cargarActividadesDeTrimestre(int idTrimestre) {
        List<ActividadDto> acts;
        try {
            acts = actividadDao.listarOfertaTrimestre(idTrimestre);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Error obteniendo actividades: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        actividadesTrimestre.clear();
        getComboBoxActividades().removeAllItems();

        if (acts != null && !acts.isEmpty()) {
            actividadesTrimestre.addAll(acts);
            for (ActividadDto a : acts) {
                String etiqueta = a.getNombre();
                LocalDate ini = a.getFechaIni();
                LocalDate fin = a.getFechaFin();
                if (ini != null) {
                    etiqueta += " (" + ini;
                    if (fin != null) etiqueta += " - " + fin;
                    etiqueta += ")";
                }
                getComboBoxActividades().addItem(new ComboItem(a.getIdActividad(), etiqueta));
            }
        } else {
            getTextPaneActividades().setText("");
            JOptionPane.showMessageDialog(this,
                "No hay actividades activas para el trimestre " + idTrimestre + ".",
                "Información", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void seleccionarTodas() {
        seleccionadas.clear();
        for (ActividadDto a : actividadesTrimestre) {
            if (!seleccionadas.contains(a.getIdActividad())) {
                seleccionadas.add(a.getIdActividad());
            }
        }
        renderSeleccionadas();
    }

    private void limpiarSeleccion() {
        seleccionadas.clear();
        getTextPaneActividades().setText("");
    }

    private void renderSeleccionadas() {
        StringBuilder sb = new StringBuilder();
        for (Integer id : seleccionadas) {
            ActividadDto a = getActividadById(id);
            if (a == null) continue;
            LocalDate ini = a.getFechaIni();
            LocalDate fin = a.getFechaFin();

            sb.append("• [").append(a.getIdActividad()).append("] ").append(a.getNombre());
            if (ini != null) {
                sb.append(" | ").append(ini);
                if (fin != null) sb.append(" - ").append(fin);
            }
            sb.append(" | PlazasMax: ").append(a.getPlazasMax());
            if (a.getTipo() != null) sb.append(" | Tipo: ").append(a.getTipo());
            if (a.getDniMonitores() != null) sb.append(" | Monitor: ").append(a.getDniMonitores());
            sb.append("\n");
        }
        getTextPaneActividades().setText(sb.toString());
    }

    private ActividadDto getActividadById(int id) {
        for (ActividadDto a : actividadesTrimestre) {
            if (a.getIdActividad() == id) return a;
        }
        return null;
    }

    private void onPublicar() {
        if (trimestreActualId <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un trimestre.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<ActividadDto> aPublicar = new ArrayList<>();
        if (getChckbxActividades().isSelected()) {
            aPublicar.addAll(actividadesTrimestre);
        } else {
            for (Integer id : seleccionadas) {
                ActividadDto a = getActividadById(id);
                if (a != null) aPublicar.add(a);
            }
        }

        if (aPublicar.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay actividades seleccionadas.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int n = aPublicar.size();
        try {
            
            actividadDao.guardarEnBaseDeDatos(aPublicar);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                "Error al publicar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Refrescar listado
        renderSeleccionadas();
        JOptionPane.showMessageDialog(this, "Oferta publicada: " + n + " actividad(es).",
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    // ------- Item para combos (id + etiqueta) -------
    private static class ComboItem {
        private final int id;
        private final String label;

        ComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        int getId() { return id; }

        @Override
        public String toString() { return label; }
    }
}
