package com.winsan.ui;

import com.winsan.model.Defense;
import com.winsan.model.Trabajador;
import com.winsan.service.DefenserManager;
import com.winsan.dao.TrabajadorDAO;
import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class DefenseForm extends JFrame {

    private DefenserManager manager;
    private TrabajadorDAO trabajadorDAO;

    private JTable tabla;
    private DefaultTableModel modelo;

    private JComboBox<Trabajador> cboTrabajador;
    private JTextField txtDelito;
    private JComboBox<String> cboObservaciones;
    private JDateChooser dcFechaSolicitud;
    private JDateChooser dcFechaRespuesta;

    private JButton btnNuevo, btnGuardar, btnEditar, btnEliminar, btnCancelar;

    private Defense defenseSeleccionado;
    private boolean modoEdicion = false;

    public DefenseForm() {

        super("⚖ Gestión de Procesos Legales");

        manager = new DefenserManager();
        trabajadorDAO = new TrabajadorDAO();

        inicializarComponentes();
        configurarLayout();
        cargarTrabajadores();
        cargarTabla();
        configurarEventos();

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }

    private void inicializarComponentes() {

        cboTrabajador = new JComboBox<>();
        txtDelito = new JTextField();

        cboObservaciones = new JComboBox<>(new String[]{
                "SIN OBSERVACIONES",
                "VER"
        });

        dcFechaSolicitud = new JDateChooser();
        dcFechaSolicitud.setDateFormatString("dd/MM/yyyy");

        dcFechaRespuesta = new JDateChooser();
        dcFechaRespuesta.setDateFormatString("dd/MM/yyyy");

        btnNuevo = new JButton("➕ Nuevo");
        btnGuardar = new JButton("💾 Guardar");
        btnEditar = new JButton("✏ Editar");
        btnEliminar = new JButton("🗑 Eliminar");
        btnCancelar = new JButton("❌ Cancelar");

        String[] columnas = {
                "ID", "Trabajador", "DNI", "Cargo",
                "Delito", "Observaciones",
                "Fecha Solicitud", "Fecha Respuesta"
        };

        modelo = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setRowHeight(28);

        deshabilitarCampos();
        btnGuardar.setEnabled(false);
        btnCancelar.setEnabled(false);

        // Renderer elegante para trabajador
        cboTrabajador.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                if (value instanceof Trabajador) {
                    Trabajador t = (Trabajador) value;
                    value = t.getNombres() + " " +
                            t.getApellidos() + " - " +
                            t.getDni() + " - " +
                            t.getCargo();
                }

                return super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
            }
        });
    }

    private void configurarLayout() {

        setLayout(new BorderLayout());

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(new JLabel("Trabajador:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(cboTrabajador, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulario.add(new JLabel("Delito / Proceso:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtDelito, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulario.add(new JLabel("Observaciones:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(cboObservaciones, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulario.add(new JLabel("Fecha Solicitud:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(dcFechaSolicitud, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        panelFormulario.add(new JLabel("Fecha Respuesta:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(dcFechaRespuesta, gbc);

        JPanel panelBotones = new JPanel();
        panelBotones.add(btnNuevo);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnCancelar);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Lista de Procesos Legales"));

        add(panelFormulario, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void configurarEventos() {

        btnNuevo.addActionListener(e -> nuevo());
        btnGuardar.addActionListener(e -> guardar());
        btnEditar.addActionListener(e -> editar());
        btnEliminar.addActionListener(e -> eliminar());
        btnCancelar.addActionListener(e -> cancelar());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) seleccionar();
        });
    }

    private void cargarTrabajadores() {
        List<Trabajador> lista = trabajadorDAO.obtenerTodos();
        for (Trabajador t : lista) {
            cboTrabajador.addItem(t);
        }
    }

    private void cargarTabla() {

        modelo.setRowCount(0);

        List<Defense> lista = manager.obtenerTodos();

        for (Defense d : lista) {

            modelo.addRow(new Object[]{
                    d.getIdDefense(),
                    d.getNombreTrabajador() + " " + d.getApellidosTrabajador(),
                    d.getDni(),
                    d.getCargo(),
                    d.getDelitoProceso(),
                    d.getObservaciones(),
                    d.getFechaSolicitud(),
                    d.getFechaRespuesta()
            });
        }
    }

    private void guardar() {

        try {

            Defense defense = modoEdicion ? defenseSeleccionado : new Defense();
            Trabajador t = (Trabajador) cboTrabajador.getSelectedItem();

            defense.setIdTrabajador(t.getIdTrabajador());
            defense.setNombreTrabajador(t.getNombres());
            defense.setApellidosTrabajador(t.getApellidos());
            defense.setDni(t.getDni());
            defense.setCargo(t.getCargo());

            defense.setDelitoProceso(txtDelito.getText());
            defense.setObservaciones(cboObservaciones.getSelectedItem().toString());

            if (dcFechaSolicitud.getDate() != null)
                defense.setFechaSolicitud(convertToLocalDate(dcFechaSolicitud.getDate()));

            if (dcFechaRespuesta.getDate() != null)
                defense.setFechaRespuesta(convertToLocalDate(dcFechaRespuesta.getDate()));

            if (modoEdicion)
                manager.actualizarDefense(defense);
            else
                manager.registrarDefense(defense);

            JOptionPane.showMessageDialog(this, "Proceso legal guardado correctamente");

            cargarTabla();
            cancelar();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private LocalDate convertToLocalDate(Date date) {
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private void nuevo() {
        modoEdicion = false;
        defenseSeleccionado = null;
        habilitarCampos();
        btnGuardar.setEnabled(true);
        btnCancelar.setEnabled(true);
    }

    private void cancelar() {
        modoEdicion = false;
        defenseSeleccionado = null;
        deshabilitarCampos();
        btnGuardar.setEnabled(false);
        btnCancelar.setEnabled(false);
    }

    private void habilitarCampos() {
        cboTrabajador.setEnabled(true);
        txtDelito.setEnabled(true);
        cboObservaciones.setEnabled(true);
        dcFechaSolicitud.setEnabled(true);
        dcFechaRespuesta.setEnabled(true);
    }

    private void deshabilitarCampos() {
        cboTrabajador.setEnabled(false);
        txtDelito.setEnabled(false);
        cboObservaciones.setEnabled(false);
        dcFechaSolicitud.setEnabled(false);
        dcFechaRespuesta.setEnabled(false);
    }

    private void editar() {
        if (defenseSeleccionado == null) return;
        modoEdicion = true;
        habilitarCampos();
        btnGuardar.setEnabled(true);
        btnCancelar.setEnabled(true);
    }

    private void eliminar() {
        if (defenseSeleccionado == null) return;
        manager.eliminarDefense(defenseSeleccionado.getIdDefense());
        cargarTabla();
        cancelar();
    }

    private void seleccionar() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            int id = (int) modelo.getValueAt(fila, 0);
            defenseSeleccionado = manager.buscarPorId(id);
            btnEditar.setEnabled(true);
            btnEliminar.setEnabled(false);
        }
    }
}