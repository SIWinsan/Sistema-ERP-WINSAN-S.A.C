package com.winsan.ui;

import com.winsan.model.EvaluacionProveedor;
import com.winsan.model.Proveedor;
import com.winsan.service.EvaluacionProveedorManager;
import com.winsan.service.ProveedorManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Formulario para la gestión de evaluaciones de proveedores.
 */
public class EvaluacionProveedorForm extends JFrame {

    private EvaluacionProveedorManager evaluacionManager;
    private ProveedorManager proveedorManager;

    private JTable tablaEvaluaciones;
    private DefaultTableModel modeloTabla;

    // Colores para la interfaz
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color LIGHT_BG = new Color(250, 250, 250);
    private final Color PANEL_BG = new Color(245, 245, 245);

    // Campos formulario
    private JComboBox<Proveedor> cboProveedor;
    private JTextField txtFechaEvaluacion;
    private JComboBox<Integer> cboCalidad;
    private JComboBox<Integer> cboCumplimiento;
    private JComboBox<Integer> cboPrecio;
    private JTextArea txtObservaciones;
    private JTextField txtPuntajeTotal;
    private JTextField txtEvaluador;
    private JTextField txtSiguienteEvaluacion;

    // Botones
    private JButton btnNuevo;
    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnActualizarLista;

    private EvaluacionProveedor evaluacionSeleccionada;
    private boolean modoEdicion = false;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public EvaluacionProveedorForm() {
        super("📝 Gestión de Evaluaciones de Proveedores");
        try {
            evaluacionManager = new EvaluacionProveedorManager();
            proveedorManager = new ProveedorManager();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al inicializar gestores: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        initializeComponents();
        setupLayout();
        setupEventListeners();
        cargarProveedores();
        cargarEvaluaciones();
        aplicarEstilos();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }

    private void aplicarEstilos() {
        try {
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 6);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializeComponents() {
        // Combo Proveedor (mostrar nombre)
        cboProveedor = new JComboBox<>();
        cboProveedor.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Proveedor) {
                    Proveedor p = (Proveedor) value;
                    setText(p.getNombre() + " (" + p.getDocumento() + ")");
                }
                return this;
            }
        });
        cboProveedor.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        txtFechaEvaluacion = createStyledTextField("dd/MM/yyyy");
        txtEvaluador = createStyledTextField("Nombre del evaluador");
        txtSiguienteEvaluacion = createStyledTextField("dd/MM/yyyy (opcional)");
        txtSiguienteEvaluacion.setToolTipText("Fecha de siguiente evaluación (opcional)");

        // Combo puntajes 1 a 5
        Integer[] puntajes = {1, 2, 3, 4, 5};
        cboCalidad = new JComboBox<>(puntajes);
        cboCumplimiento = new JComboBox<>(puntajes);
        cboPrecio = new JComboBox<>(puntajes);

        cboCalidad.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cboCumplimiento.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cboPrecio.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        txtObservaciones = new JTextArea(4, 20);
        txtObservaciones.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setWrapStyleWord(true);
        txtObservaciones.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        txtPuntajeTotal = createStyledTextField("Automático");
        txtPuntajeTotal.setEditable(false);
        txtPuntajeTotal.setBackground(new Color(230, 230, 230));

        // Botones
        btnNuevo = createPrimaryButton("➕ Nuevo", "Crear nueva evaluación");
        btnGuardar = createPrimaryButton("💾 Guardar", "Guardar evaluación");
        btnEliminar = createSecondaryButton("🗑 Eliminar", "Eliminar evaluación seleccionada");
        btnActualizarLista = createSecondaryButton("🔄 Actualizar lista", "Actualizar listado de evaluaciones");

        // Tabla evaluaciones
        String[] columnas = {"ID", "Proveedor", "Fecha Eval.", "Calidad", "Cumplimiento", "Precio", "Puntaje Total", "Evaluador", "Siguiente Eval."};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex >= 3 && columnIndex <= 6) return Number.class;
                return String.class;
            }
        };

        tablaEvaluaciones = new JTable(modeloTabla);
        styleTable(tablaEvaluaciones);
        tablaEvaluaciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEvaluaciones.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarEvaluacion();
            }
        });

        // Estado inicial
        habilitarCampos(false);
        btnGuardar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }

    private JTextField createStyledTextField(String tooltip) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setToolTipText(tooltip);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private JButton createPrimaryButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { button.setBackground(SECONDARY_COLOR); }
            public void mouseExited(java.awt.event.MouseEvent evt) { button.setBackground(PRIMARY_COLOR); }
        });
        return button;
    }

    private JButton createSecondaryButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setBackground(Color.WHITE);
        button.setForeground(PRIMARY_COLOR);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { button.setBackground(new Color(240, 240, 240)); }
            public void mouseExited(java.awt.event.MouseEvent evt) { button.setBackground(Color.WHITE); }
        });
        return button;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(220, 240, 255));
        table.setSelectionForeground(Color.BLACK);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setIntercellSpacing(new Dimension(1, 1));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        int[] centerCols = {0, 2, 3, 4, 5, 6};
        for (int col : centerCols) {
            table.getColumnModel().getColumn(col).setCellRenderer(centerRenderer);
        }
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(LIGHT_BG);

        // Panel formulario
        JPanel panelFormulario = createStyledPanel("📝 Datos de Evaluación");
        panelFormulario.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 1
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(createStyledLabel("📦 Proveedor:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelFormulario.add(cboProveedor, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("📅 Fecha Evaluación:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        panelFormulario.add(txtFechaEvaluacion, gbc);

        // Fila 2
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("⭐ Calidad:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelFormulario.add(cboCalidad, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("✅ Cumplimiento:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        panelFormulario.add(cboCumplimiento, gbc);

        // Fila 3
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("💲 Precio:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelFormulario.add(cboPrecio, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("📝 Evaluador:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        panelFormulario.add(txtEvaluador, gbc);

        // Fila 4
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("🗒 Observaciones:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        JScrollPane scrollObs = new JScrollPane(txtObservaciones);
        scrollObs.setPreferredSize(new Dimension(300, 80));
        panelFormulario.add(scrollObs, gbc);
        gbc.gridwidth = 1;

        // Fila 5
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("📊 Puntaje Total:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelFormulario.add(txtPuntajeTotal, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("📆 Siguiente Evaluación:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        panelFormulario.add(txtSiguienteEvaluacion, gbc);

        // Panel botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setOpaque(false);
        panelBotones.add(btnNuevo);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnActualizarLista);

        // Panel superior (formulario + botones)
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(new EmptyBorder(10, 10, 10, 10));
        panelSuperior.setBackground(LIGHT_BG);
        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        // Panel tabla
        JScrollPane scrollPane = new JScrollPane(tablaEvaluaciones);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                "📋 Lista de Evaluaciones",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 12),
                PRIMARY_COLOR
        ));

        // Layout principal
        add(panelSuperior, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createStyledPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                title,
                0, 0,
                new Font("Segoe UI", Font.BOLD, 12),
                PRIMARY_COLOR
        ));
        panel.setBackground(PANEL_BG);
        return panel;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private void setupEventListeners() {
        btnNuevo.addActionListener(e -> nuevoRegistro());
        btnGuardar.addActionListener(e -> guardarEvaluacion());
        btnEliminar.addActionListener(e -> eliminarEvaluacion());
        btnActualizarLista.addActionListener(e -> cargarEvaluaciones());

        // Actualizar puntaje total al cambiar puntajes
        ActionListener recalcularPuntaje = e -> actualizarPuntajeTotal();
        cboCalidad.addActionListener(recalcularPuntaje);
        cboCumplimiento.addActionListener(recalcularPuntaje);
        cboPrecio.addActionListener(recalcularPuntaje);
    }

    private void cargarProveedores() {
        cboProveedor.removeAllItems();
        List<Proveedor> proveedores = proveedorManager.obtenerTodosProveedores();
        for (Proveedor p : proveedores) {
            cboProveedor.addItem(p);
        }
    }

//    private void cargarEvaluaciones() {
//        modeloTabla.setRowCount(0);
//        List<EvaluacionProveedor> evaluaciones = evaluacionManager.obtenerHistorialEvaluaciones(0); // 0 para todos
//        
        // Si quieres listar todas evaluaciones, deberías implementar método en manager/dao para eso.
        // Aquí listamos todas evaluaciones de todos proveedores (puedes adaptar según necesidad).

        // Como no hay método para todas evaluaciones, listaremos por cada proveedor:
//        List<Proveedor> proveedores = proveedorManager.obtenerTodosProveedores();
//        for (Proveedor p : proveedores) {
//            List<EvaluacionProveedor> evs = evaluacionManager.obtenerHistorialEvaluaciones(p.getId());
//            for (EvaluacionProveedor ev : evs) {
//                modeloTabla.addRow(new Object[]{
//                        ev.getId(),
//                        p.getNombre(),
//                        ev.getFechaEvaluacion().format(dateFormatter),
//                        ev.getCalidad(),
//                        ev.getCumplimiento(),
//                        ev.getPrecio(),
//                        String.format("%.2f", ev.getPuntajeTotal()),
//                        ev.getEvaluador(),
//                        ev.getSiguienteEvaluacion() != null ? ev.getSiguienteEvaluacion().format(dateFormatter) : ""
//                });
//            }
//        }
//        limpiarFormulario();
//    }

    private void cargarEvaluaciones() {
    modeloTabla.setRowCount(0);

    List<EvaluacionProveedor> evaluaciones =
            evaluacionManager.obtenerHistorialEvaluaciones(null);

    for (EvaluacionProveedor ev : evaluaciones) {
        Proveedor p = proveedorManager.obtenerProveedor(ev.getProveedorId());

        modeloTabla.addRow(new Object[]{
                ev.getId(),
                p != null ? p.getNombre() : "N/D",
                ev.getFechaEvaluacion().format(dateFormatter),
                ev.getCalidad(),
                ev.getCumplimiento(),
                ev.getPrecio(),
                String.format("%.2f", ev.getPuntajeTotal()),
                ev.getEvaluador(),
                ev.getSiguienteEvaluacion() != null
                        ? ev.getSiguienteEvaluacion().format(dateFormatter)
                        : ""
        });
    }

    limpiarFormulario();
}

    
    private void seleccionarEvaluacion() {
        int filaSeleccionada = tablaEvaluaciones.getSelectedRow();
        if (filaSeleccionada >= 0) {
            int modeloFila = tablaEvaluaciones.convertRowIndexToModel(filaSeleccionada);
            Integer id = (Integer) modeloTabla.getValueAt(modeloFila, 0);
            evaluacionSeleccionada = evaluacionManager.evaluacionDAO.obtenerEvaluacionPorId(id);

            if (evaluacionSeleccionada != null) {
                mostrarDatosEvaluacion(evaluacionSeleccionada);
                modoEdicion = true;
                btnGuardar.setEnabled(true);
                btnEliminar.setEnabled(true);
            }
        } else {
            evaluacionSeleccionada = null;
            limpiarFormulario();
            modoEdicion = false;
            btnGuardar.setEnabled(false);
            btnEliminar.setEnabled(false);
        }
    }

    private void mostrarDatosEvaluacion(EvaluacionProveedor ev) {
        // Seleccionar proveedor en combo
        for (int i = 0; i < cboProveedor.getItemCount(); i++) {
            if (cboProveedor.getItemAt(i).getId() == ev.getProveedorId()) {
                cboProveedor.setSelectedIndex(i);
                break;
            }
        }

        txtFechaEvaluacion.setText(ev.getFechaEvaluacion().format(dateFormatter));
        cboCalidad.setSelectedItem(ev.getCalidad());
        cboCumplimiento.setSelectedItem(ev.getCumplimiento());
        cboPrecio.setSelectedItem(ev.getPrecio());
        txtObservaciones.setText(ev.getObservaciones());
        txtPuntajeTotal.setText(String.format("%.2f", ev.getPuntajeTotal()));
        txtEvaluador.setText(ev.getEvaluador());
               txtSiguienteEvaluacion.setText(ev.getSiguienteEvaluacion() != null ? ev.getSiguienteEvaluacion().format(dateFormatter) : "");

        habilitarCampos(true);
    }

    private void limpiarFormulario() {
        cboProveedor.setSelectedIndex(-1);
        txtFechaEvaluacion.setText("");
        cboCalidad.setSelectedIndex(0);
        cboCumplimiento.setSelectedIndex(0);
        cboPrecio.setSelectedIndex(0);
        txtObservaciones.setText("");
        txtPuntajeTotal.setText("");
        txtEvaluador.setText("");
        txtSiguienteEvaluacion.setText("");

        habilitarCampos(false);
        evaluacionSeleccionada = null;
        modoEdicion = false;
        btnGuardar.setEnabled(false);
        btnEliminar.setEnabled(false);
        tablaEvaluaciones.clearSelection();
    }

    private void habilitarCampos(boolean habilitar) {
        cboProveedor.setEnabled(habilitar);
        txtFechaEvaluacion.setEnabled(habilitar);
        cboCalidad.setEnabled(habilitar);
        cboCumplimiento.setEnabled(habilitar);
        cboPrecio.setEnabled(habilitar);
        txtObservaciones.setEnabled(habilitar);
        txtEvaluador.setEnabled(habilitar);
        txtSiguienteEvaluacion.setEnabled(habilitar);
    }

    private void nuevoRegistro() {
        limpiarFormulario();
        habilitarCampos(true);
        modoEdicion = false;
        btnGuardar.setEnabled(true);
        btnEliminar.setEnabled(false);
        cboProveedor.requestFocus();
    }

    private void guardarEvaluacion() {
        try {
            if (cboProveedor.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un proveedor.", "Validación", JOptionPane.WARNING_MESSAGE);
                cboProveedor.requestFocus();
                return;
            }

            Proveedor proveedor = (Proveedor) cboProveedor.getSelectedItem();

            LocalDate fechaEval;
            try {
                fechaEval = LocalDate.parse(txtFechaEvaluacion.getText().trim(), dateFormatter);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Fecha de evaluación inválida. Use formato dd/MM/yyyy.", "Validación", JOptionPane.WARNING_MESSAGE);
                txtFechaEvaluacion.requestFocus();
                return;
            }

            int calidad = (Integer) cboCalidad.getSelectedItem();
            int cumplimiento = (Integer) cboCumplimiento.getSelectedItem();
            int precio = (Integer) cboPrecio.getSelectedItem();

            String observaciones = txtObservaciones.getText().trim();
            String evaluador = txtEvaluador.getText().trim();

            LocalDate siguienteEval = null;
            String siguienteEvalStr = txtSiguienteEvaluacion.getText().trim();
            if (!siguienteEvalStr.isEmpty()) {
                try {
                    siguienteEval = LocalDate.parse(siguienteEvalStr, dateFormatter);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Fecha de siguiente evaluación inválida. Use formato dd/MM/yyyy.", "Validación", JOptionPane.WARNING_MESSAGE);
                    txtSiguienteEvaluacion.requestFocus();
                    return;
                }
            }

            EvaluacionProveedor ev = modoEdicion && evaluacionSeleccionada != null ? evaluacionSeleccionada : new EvaluacionProveedor();

            ev.setProveedorId(proveedor.getId());
            ev.setFechaEvaluacion(fechaEval);
            ev.setCalidad(calidad);
            ev.setCumplimiento(cumplimiento);
            ev.setPrecio(precio);
            ev.setObservaciones(observaciones);
            ev.setEvaluador(evaluador);
            ev.setSiguienteEvaluacion(siguienteEval);

            // Calcular puntaje total
            ev.calcularPuntajeTotal();

            boolean exito;
            if (modoEdicion) {
                exito = evaluacionManager.actualizarEvaluacion(ev);
            } else {
                exito = evaluacionManager.registrarEvaluacion(ev);
            }

            if (exito) {
                JOptionPane.showMessageDialog(this, modoEdicion ? "Evaluación actualizada correctamente." : "Evaluación registrada correctamente.");
                cargarEvaluaciones();
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar la evaluación.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error inesperado: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarEvaluacion() {
        if (evaluacionSeleccionada == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una evaluación para eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro que desea eliminar la evaluación seleccionada?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = evaluacionManager.evaluacionDAO.eliminarEvaluacion(evaluacionSeleccionada.getId());
            if (exito) {
                JOptionPane.showMessageDialog(this, "Evaluación eliminada correctamente.");
                cargarEvaluaciones();
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar la evaluación.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void actualizarPuntajeTotal() {
        try {
            int calidad = (Integer) cboCalidad.getSelectedItem();
            int cumplimiento = (Integer) cboCumplimiento.getSelectedItem();
            int precio = (Integer) cboPrecio.getSelectedItem();

            double total = (calidad + cumplimiento + precio) / 3.0;
            txtPuntajeTotal.setText(String.format("%.2f", total));
        } catch (Exception e) {
            txtPuntajeTotal.setText("");
        }
    }

    
}