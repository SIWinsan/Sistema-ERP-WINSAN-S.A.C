package com.winsan.ui;

import com.toedter.calendar.JDateChooser;
import com.winsan.model.Trabajador;
import com.winsan.dao.TrabajadorDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.table.TableRowSorter;

/**
 * Formulario para la gestión de trabajadores. Permite crear, editar, eliminar y
 */
public class TrabajadorForm extends JFrame {

    private TrabajadorDAO trabajadorDAO;
    private JTable tablaTrabajadores;
    private DefaultTableModel modeloTabla;
    private TableRowSorter<DefaultTableModel> sorter;
private JTextField txtBuscar;
    // Colores para la interfaz
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color LIGHT_BG = new Color(250, 250, 250);
    private final Color PANEL_BG = new Color(245, 245, 245);

    // Campos del formulario
    private JTextField txtDni;
    private JTextField txtNombres;
    private JTextField txtApellidos;
    private JComboBox<String> cboCargo;
    private JDateChooser dcFechaContratacion;
    private JDateChooser dcFechaFin;
    private JComboBox<String> cboEstado;
    private JTextField txtSueldoBase;

    // Botones
    private JButton btnNuevo;
    private JButton btnGuardar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnCancelar;

    private Trabajador trabajadorSeleccionado;
    private boolean modoEdicion = false;
    private JTextField txtDevicePersonId; // 🔥 Nuevo campo para ID del sensor

    public TrabajadorForm() {
        super("👥 Gestión de Trabajadores");
        this.trabajadorDAO = new TrabajadorDAO();

        initializeComponents();
        setupLayout();
        setupEventListeners();
        cargarTrabajadores();
        aplicarEstilos();

        // Configuración ventana principal
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximizar ventana
        setMinimumSize(new Dimension(800, 600)); // Tamaño mínimo para buena usabilidad
        setLocationRelativeTo(null); // Centrar en pantalla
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
        // Campos del formulario
        txtDevicePersonId = createStyledTextField("ID del dispositivo (Sensor)");
        txtDevicePersonId.setToolTipText("Ingrese el ID del dispositivo asociado al trabajador");
        txtDni = createStyledTextField("Número de DNI (8 dígitos)");
        txtNombres = createStyledTextField("Nombres del trabajador");
        txtApellidos = createStyledTextField("Apellidos del trabajador");
        dcFechaContratacion = new JDateChooser();
        dcFechaContratacion.setDateFormatString("dd/MM/yyyy");

        dcFechaFin = new JDateChooser();
        dcFechaFin.setDateFormatString("dd/MM/yyyy");

        cboCargo = new JComboBox<>(new String[]{
            "🔧 Mecanico",
            "🔥 Soldador",
            "🎨 Pintor",
            "⚙ Operario",
            "👷 Ayudante",
            "📊 Ingeniero",
            "🏗 Residente",
            "👔 Administrador"
        });
        cboCargo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        cboEstado = new JComboBox<>(new String[]{"✅ Activo", "❌ Inactivo"});
        cboEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        txtSueldoBase = createStyledTextField("Sueldo base diario");
        txtSueldoBase.setToolTipText("Sueldo base diario");
        
        txtBuscar = createStyledTextField("Buscar por DNI, nombre, apellido o cargo...");

        // Botones
        btnNuevo = createPrimaryButton("➕ Nuevo", "Crear nuevo trabajador");
        btnGuardar = createPrimaryButton("💾 Guardar", "Guardar cambios");
        btnEditar = createSecondaryButton("✏ Editar", "Editar trabajador seleccionado");
        btnEliminar = createSecondaryButton("🗑 Eliminar", "Eliminar trabajador seleccionado");
        btnCancelar = createSecondaryButton("❌ Cancelar", "Cancelar operación");

        // Tabla
        String[] columnas = {"ID", "DNI", "Nombres", "Apellidos", "Cargo", "Fecha Contratación", "Fecha fin de Contrato", "Estado", "Sueldo Base", "Id Device"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hacer la tabla no editable
            }

            @Override

            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 8) {
                    return BigDecimal.class;
                }
                return String.class;
            }

        };

        tablaTrabajadores = new JTable(modeloTabla);
        styleTable(tablaTrabajadores);
        tablaTrabajadores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaTrabajadores.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarTrabajador();
            }
        });
        
        sorter = new TableRowSorter<>(modeloTabla);
tablaTrabajadores.setRowSorter(sorter);
        // Estado inicial
        habilitarCampos(false);
        btnGuardar.setEnabled(false);
        btnCancelar.setEnabled(false);
        btnEditar.setEnabled(false);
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
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(SECONDARY_COLOR);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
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
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(240, 240, 240));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
            }
        });

        return button;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(220, 240, 255));
        table.setSelectionForeground(Color.BLACK);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setIntercellSpacing(new Dimension(1, 1));

        // Centrar contenido en algunas columnas
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 0 || i == 1 || i == 5 || i == 6 || i == 7) {

                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        // Aplicar renderer a todas las columnas para pintar fila completa
        // Renderer para fechas (todas las columnas)
        FechaFinContratoRenderer renderer = new FechaFinContratoRenderer();
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

// Renderer SOLO para columna Estado (7)
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                String estado = value != null ? value.toString() : "";

                if (!isSelected) {

                    if (estado.contains("Activo")) {
                        c.setForeground(new Color(39, 174, 96)); // Verde elegante
                    } else if (estado.contains("Inactivo")) {
                        c.setForeground(new Color(192, 57, 43)); // Rojo elegante
                    } else {
                        c.setForeground(Color.BLACK);
                    }
                }

                ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });

    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(LIGHT_BG);

        // Panel del formulario
        JPanel panelFormulario = createStyledPanel("📝 Datos del Trabajador");
        panelFormulario.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 1
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelFormulario.add(createStyledLabel("📋 DNI:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(txtDni, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("👤 Nombres:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1.0;
        panelFormulario.add(txtNombres, gbc);

        // Fila 2
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("👥 Apellidos:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(txtApellidos, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("💼 Cargo:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1.0;
        panelFormulario.add(cboCargo, gbc);

        // Fila 3
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("📅 Fecha Contratación:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(dcFechaContratacion, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("📊 Estado:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1.0;
        panelFormulario.add(cboEstado, gbc);

        // Fila 4
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("💰 Sueldo Base Diario:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(txtSueldoBase, gbc);

        // Fila 5f
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("📅 Fecha Fin:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(dcFechaFin, gbc);
        // Fila 5 (nuevo campo)
        gbc.gridx = 2;
        gbc.gridy = 4;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("🔢 ID Device:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1.0;
        panelFormulario.add(txtDevicePersonId, gbc);
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setOpaque(false);
        panelBotones.add(btnNuevo);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnCancelar);
        
        // Panel buscador
JPanel panelBusqueda = new JPanel(new BorderLayout());
panelBusqueda.setBackground(LIGHT_BG);
panelBusqueda.setBorder(new EmptyBorder(5, 10, 5, 10));

JLabel lblBuscar = createStyledLabel("🔍 Buscar:");
panelBusqueda.add(lblBuscar, BorderLayout.WEST);
panelBusqueda.add(txtBuscar, BorderLayout.CENTER);
        
        // Panel superior (formulario + botones)
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(new EmptyBorder(10, 10, 10, 10));
        panelSuperior.setBackground(LIGHT_BG);
        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        // Panel de la tabla
        JScrollPane scrollPane = new JScrollPane(tablaTrabajadores);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                "👥 Lista de Trabajadores",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 12),
                PRIMARY_COLOR
        ));

        // Layout principal
        add(panelSuperior, BorderLayout.NORTH);
        JPanel panelCentro = new JPanel(new BorderLayout());
panelCentro.setBackground(LIGHT_BG);
panelCentro.add(panelBusqueda, BorderLayout.NORTH);
panelCentro.add(scrollPane, BorderLayout.CENTER);

add(panelCentro, BorderLayout.CENTER);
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
        btnNuevo.addActionListener(e -> nuevoTrabajador());
        btnGuardar.addActionListener(e -> guardarTrabajador());
        btnEditar.addActionListener(e -> editarTrabajador());
        btnEliminar.addActionListener(e -> eliminarTrabajador());
        btnCancelar.addActionListener(e -> cancelarOperacion());
        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

    private void filtrar() {
        String texto = txtBuscar.getText().trim();

        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
        }
    }

    public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
    public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
    public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
});
        cboEstado.addActionListener(e -> {

            boolean inactivo = cboEstado.getSelectedItem().toString().contains("Inactivo");
            dcFechaFin.setEnabled(inactivo);
        });
    }

    private void cargarTrabajadores() {
        modeloTabla.setRowCount(0);
        List<Trabajador> trabajadores = trabajadorDAO.obtenerTodos();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Trabajador trabajador : trabajadores) {
            String fechaFin = trabajador.getFechaFin() != null
                    ? trabajador.getFechaFin().format(formatter)
                    : "";

            Object[] fila = {
                trabajador.getIdTrabajador(),
                trabajador.getDni(),
                trabajador.getNombres(),
                trabajador.getApellidos(),
                trabajador.getCargo(),
                trabajador.getFechaContratacion().format(formatter),
                fechaFin,
                trabajador.getEstado(),
                "S/ " + trabajador.getSueldoBase(),
                trabajador.getDevicePersonId() != null ? trabajador.getDevicePersonId() : ""
            };

            modeloTabla.addRow(fila);
        }
    }

    private void seleccionarTrabajador() {
        int filaSeleccionada = tablaTrabajadores.getSelectedRow();
        if (filaSeleccionada >= 0) {
            int idTrabajador = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
            trabajadorSeleccionado = trabajadorDAO.buscarPorId(idTrabajador);

            if (trabajadorSeleccionado != null) {
                mostrarDatosTrabajador(trabajadorSeleccionado);
                btnEditar.setEnabled(true);
                btnEliminar.setEnabled(false);
            }
        } else {
            trabajadorSeleccionado = null;
            limpiarCampos();
            btnEditar.setEnabled(false);
            btnEliminar.setEnabled(false);
        }
    }

    private void mostrarDatosTrabajador(Trabajador trabajador) {
        txtDni.setText(trabajador.getDni());
        txtNombres.setText(trabajador.getNombres());
        txtApellidos.setText(trabajador.getApellidos());
        cboCargo.setSelectedItem(trabajador.getCargo());
        cboEstado.setSelectedItem(trabajador.getEstado());
        txtSueldoBase.setText(trabajador.getSueldoBase().toString());

        if (trabajador.getFechaContratacion() != null) {
            dcFechaContratacion.setDate(
                    java.sql.Date.valueOf(trabajador.getFechaContratacion())
            );
        } else {
            dcFechaContratacion.setDate(null);
        }

        if (trabajador.getDevicePersonId() != null) {
            txtDevicePersonId.setText(trabajador.getDevicePersonId().toString());
        } else {
            txtDevicePersonId.setText("");
        }

        if (trabajador.getFechaFin() != null) {
            dcFechaFin.setDate(
                    java.sql.Date.valueOf(trabajador.getFechaFin())
            );
        } else {
            dcFechaFin.setDate(null);
        }
    }

    private void limpiarCampos() {
        txtDni.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        cboCargo.setSelectedIndex(0);
        dcFechaContratacion.setDate(null);
        cboEstado.setSelectedIndex(0);
        txtSueldoBase.setText("");
        dcFechaFin.setDate(null);

    }

    private void habilitarCampos(boolean habilitar) {
        txtDni.setEnabled(habilitar);
        txtNombres.setEnabled(habilitar);
        txtApellidos.setEnabled(habilitar);
        cboCargo.setEnabled(habilitar);
        dcFechaContratacion.setEnabled(habilitar);
        txtDevicePersonId.setEnabled(habilitar);

        cboEstado.setEnabled(habilitar);
        txtSueldoBase.setEnabled(habilitar);
        dcFechaFin.setEnabled(habilitar);

    }

    private void nuevoTrabajador() {
        modoEdicion = false;
        trabajadorSeleccionado = null;
        limpiarCampos();
        habilitarCampos(true);

        btnNuevo.setEnabled(false);
        btnGuardar.setEnabled(true);
        btnEditar.setEnabled(false);
        btnEliminar.setEnabled(false);
        btnCancelar.setEnabled(true);

        txtDni.requestFocus();
    }

    private void editarTrabajador() {
        if (trabajadorSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "⚠ Seleccione un trabajador para editar.");
            return;
        }

        modoEdicion = true;
        habilitarCampos(true);

        btnNuevo.setEnabled(false);
        btnGuardar.setEnabled(true);
        btnEditar.setEnabled(false);
        btnEliminar.setEnabled(false);
        btnCancelar.setEnabled(true);

        txtDni.requestFocus();
    }

    private void guardarTrabajador() {
        if (!validarCampos()) {
            return;
        }

        try {
            Trabajador trabajador = modoEdicion ? trabajadorSeleccionado : new Trabajador();

            trabajador.setDni(txtDni.getText().trim());
            trabajador.setNombres(txtNombres.getText().trim());
            trabajador.setApellidos(txtApellidos.getText().trim());
            trabajador.setCargo(((String) cboCargo.getSelectedItem()).replaceAll("[^a-zA-Z]", ""));

            LocalDate fechaContratacion = dcFechaContratacion.getDate()
                    .toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            trabajador.setFechaContratacion(fechaContratacion);

            if (dcFechaFin.getDate() != null) {
                LocalDate fechaFin = dcFechaFin.getDate()
                        .toInstant()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate();

                trabajador.setFechaFin(fechaFin);
            } else {
                trabajador.setFechaFin(null);
            }

            trabajador.setEstado(((String) cboEstado.getSelectedItem()).replaceAll("[^a-zA-Z]", ""));
            trabajador.setSueldoBase(new BigDecimal(txtSueldoBase.getText().trim()));

            String deviceIdText = txtDevicePersonId.getText().trim();
            if (!deviceIdText.isEmpty()) {
                try {
                    trabajador.setDevicePersonId(Integer.valueOf(deviceIdText));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "❌ El ID del dispositivo debe ser un número válido.");
                    txtDevicePersonId.requestFocus();
                    return;
                }
            } else {
                trabajador.setDevicePersonId(null);
            }

            boolean exito;
            if (modoEdicion) {
                exito = trabajadorDAO.actualizar(trabajador);
            } else {
                int id = trabajadorDAO.insertar(trabajador);
                exito = id != -1;
            }

            if (exito) {
                JOptionPane.showMessageDialog(this,
                        modoEdicion ? "✅ Trabajador actualizado correctamente." : "✅ Trabajador guardado correctamente.");
                cargarTrabajadores();
                cancelarOperacion();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Error al guardar el trabajador.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarTrabajador() {
        if (trabajadorSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "⚠ Seleccione un trabajador para eliminar.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de que desea eliminar al trabajador:\n\"" + trabajadorSeleccionado.getNombreCompleto() + "\"?",
                "⚠ Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirmacion == JOptionPane.YES_OPTION) {
            boolean exito = trabajadorDAO.eliminar(trabajadorSeleccionado.getIdTrabajador());

            if (exito) {
                JOptionPane.showMessageDialog(this, "✅ Trabajador eliminado correctamente.");
                cargarTrabajadores();
                cancelarOperacion();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Error al eliminar el trabajador.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cancelarOperacion() {
        modoEdicion = false;
        trabajadorSeleccionado = null;
        limpiarCampos();
        habilitarCampos(false);

        btnNuevo.setEnabled(true);
        btnGuardar.setEnabled(false);
        btnEditar.setEnabled(false);
        btnEliminar.setEnabled(false);
        btnCancelar.setEnabled(false);

        tablaTrabajadores.clearSelection();
    }

    private boolean validarCampos() {

        if (txtDni.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "❌ El DNI es obligatorio.");
            txtDni.requestFocus();
            return false;
        }

        if (txtDni.getText().trim().length() != 8) {
            JOptionPane.showMessageDialog(this, "❌ El DNI debe tener 8 dígitos.");
            txtDni.requestFocus();
            return false;
        }

        if (txtNombres.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "❌ Los nombres son obligatorios.");
            txtNombres.requestFocus();
            return false;
        }

        if (txtApellidos.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "❌ Los apellidos son obligatorios.");
            txtApellidos.requestFocus();
            return false;
        }

        if (dcFechaContratacion.getDate() == null) {
            JOptionPane.showMessageDialog(this,
                    "❌ Debe seleccionar la fecha de contratación.");
            dcFechaContratacion.requestFocus();
            return false;
        }

        try {
            BigDecimal sueldo = new BigDecimal(txtSueldoBase.getText().trim());
            if (sueldo.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "❌ El sueldo base debe ser mayor a cero.");
                txtSueldoBase.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "❌ El sueldo base debe ser un número válido.");
            txtSueldoBase.requestFocus();
            return false;
        }

        if (cboEstado.getSelectedItem().toString().contains("Inactivo")) {

            if (dcFechaFin.getDate() == null) {
                JOptionPane.showMessageDialog(this,
                        "❌ Debe ingresar la fecha fin si el trabajador está inactivo.");
                dcFechaFin.requestFocus();
                return false;
            }

            LocalDate fechaInicio = dcFechaContratacion.getDate()
                    .toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            LocalDate fechaFin = dcFechaFin.getDate()
                    .toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            if (fechaFin.isBefore(fechaInicio)) {
                JOptionPane.showMessageDialog(this,
                        "❌ La fecha fin no puede ser menor a la fecha de contratación.");
                dcFechaFin.requestFocus();
                return false;
            }
        }

        if (!modoEdicion || !txtDni.getText().trim().equals(trabajadorSeleccionado.getDni())) {
            Trabajador existente = trabajadorDAO.buscarPorDni(txtDni.getText().trim());
            if (existente != null) {
                JOptionPane.showMessageDialog(this, "❌ Ya existe un trabajador con este DNI.");
                txtDni.requestFocus();
                return false;
            }
        }

        return true;
    }

    /**
     * Renderer profesional para colorear fila según fecha fin de contrato
     */
    private class FechaFinContratoRenderer extends DefaultTableCellRenderer {

        private final Color COLOR_ADVERTENCIA = new Color(255, 255, 204);   // Amarillo suave
        private final Color COLOR_CRITICO = new Color(255, 230, 153);       // Naranja suave
        private final Color COLOR_VENCIDO = new Color(255, 204, 204);       // Rojo suave

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int column) {

            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            if (!isSelected) {
                try {
                    String fechaFinStr = table.getValueAt(row, 6).toString();

                    if (fechaFinStr != null && !fechaFinStr.trim().isEmpty()) {

                        LocalDate fechaFin = LocalDate.parse(
                                fechaFinStr,
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        );

                        long diasRestantes = java.time.temporal.ChronoUnit.DAYS
                                .between(LocalDate.now(), fechaFin);

                        if (diasRestantes < 0) {
                            c.setBackground(COLOR_VENCIDO);
                        } else if (diasRestantes <= 7) {
                            c.setBackground(COLOR_CRITICO);
                        } else if (diasRestantes <= 30) {
                            c.setBackground(COLOR_ADVERTENCIA);
                        } else {
                            c.setBackground(table.getBackground());
                        }

                    } else {
                        c.setBackground(table.getBackground());
                    }

                } catch (Exception e) {
                    c.setBackground(table.getBackground());
                }
            }

            return c;
        }
    }

}
