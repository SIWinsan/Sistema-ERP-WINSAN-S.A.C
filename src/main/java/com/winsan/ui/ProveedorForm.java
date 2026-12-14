package com.winsan.ui;

import com.winsan.model.Proveedor;
import com.winsan.service.ProveedorManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Formulario para la gestión de proveedores. Permite crear, editar, eliminar y
 * consultar proveedores.
 */
public class ProveedorForm extends JFrame {

    private ProveedorManager proveedorManager;
    private JTable tablaProveedores;
    private DefaultTableModel modeloTabla;

    // Colores para la interfaz (similar estilo a TrabajadorForm)
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color LIGHT_BG = new Color(250, 250, 250);
    private final Color PANEL_BG = new Color(245, 245, 245);

    // Campos del formulario
    private JTextField txtNombre;
    private JComboBox<String> cboTipo;
    private JTextField txtDocumento;
    private JTextField txtContacto;
    private JComboBox<String> cboEstado;
    private JCheckBox chkEsCliente;

    // Botones
    private JButton btnNuevo;
    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnBuscar;
    private JButton btnActualizarLista;

    private Proveedor proveedorSeleccionado;
    private boolean modoEdicion = false;

    public ProveedorForm() {
        super("📦 Gestión de Proveedores");
        try {
            this.proveedorManager = new ProveedorManager();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al inicializar gestor de proveedores: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        initializeComponents();
        setupLayout();
        setupEventListeners();
        cargarProveedores();
        aplicarEstilos();

        // Configuración ventana principal
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximizar ventana
        setMinimumSize(new Dimension(900, 600)); // Tamaño mínimo para buena usabilidad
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
        txtNombre = createStyledTextField("Nombre del proveedor");
        txtDocumento = createStyledTextField("RUC o DNI");
        txtContacto = createStyledTextField("Contacto");

        cboTipo = new JComboBox<>(new String[]{"MATERIAL", "SERVICIO", "SUBCONTRATO", "CLIENTE", "MIXTO"});
        cboTipo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        cboEstado = new JComboBox<>(new String[]{"ACTIVO", "OBSERVADO", "INACTIVO"});
        cboEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        chkEsCliente = new JCheckBox("¿Es Cliente también?");
        chkEsCliente.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Botones
        btnNuevo = createPrimaryButton("➕ Nuevo", "Crear nuevo proveedor");
        btnGuardar = createPrimaryButton("💾 Guardar", "Guardar proveedor");
        btnEliminar = createSecondaryButton("🗑 Eliminar", "Eliminar proveedor seleccionado");
        btnBuscar = createSecondaryButton("🔍 Buscar", "Buscar proveedor por nombre o documento");
        btnActualizarLista = createSecondaryButton("🔄 Actualizar lista", "Actualizar listado de proveedores");

        // Tabla
        String[] columnas = {"ID", "Nombre", "Tipo", "Documento", "Contacto", "Estado", "Cliente"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // No editable
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) {
                    return Integer.class;
                }
                if (columnIndex == 6) {
                    return Boolean.class;
                }
                return String.class;
            }
        };

        tablaProveedores = new JTable(modeloTabla);
        styleTable(tablaProveedores);
        tablaProveedores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProveedores.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarProveedor();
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

        int[] centerCols = {0, 2, 5, 6};
        for (int col : centerCols) {
            table.getColumnModel().getColumn(col).setCellRenderer(centerRenderer);
        }

        // Renderer para columna estado
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null && "ACTIVO".equalsIgnoreCase(value.toString())) {
                    c.setForeground(ACCENT_COLOR);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if (value != null) {
                    c.setForeground(Color.RED);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
                ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(LIGHT_BG);

        // Panel formulario
        JPanel panelFormulario = createStyledPanel("📝 Datos del Proveedor");
        panelFormulario.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 1
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelFormulario.add(createStyledLabel("📦 Nombre:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(txtNombre, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("🔖 Tipo:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1.0;
        panelFormulario.add(cboTipo, gbc);

        // Fila 2
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("🆔 Documento:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(txtDocumento, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("📞 Contacto:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1.0;
        panelFormulario.add(txtContacto, gbc);

        // Fila 3
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        panelFormulario.add(createStyledLabel("📋 Estado:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelFormulario.add(cboEstado, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panelFormulario.add(chkEsCliente, gbc);

        // Panel botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setOpaque(false);
        panelBotones.add(btnNuevo);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnBuscar);
        panelBotones.add(btnActualizarLista);

        // Panel superior (formulario + botones)
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(new EmptyBorder(10, 10, 10, 10));
        panelSuperior.setBackground(LIGHT_BG);
        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        // Panel tabla
        JScrollPane scrollPane = new JScrollPane(tablaProveedores);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                "📋 Lista de Proveedores",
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
        btnNuevo.addActionListener(e -> nuevoProveedor());
        btnGuardar.addActionListener(e -> guardarProveedor());
        btnEliminar.addActionListener(e -> eliminarProveedor());
        btnBuscar.addActionListener(e -> abrirDialogoBusqueda());
        btnActualizarLista.addActionListener(e -> cargarProveedores());

        cboTipo.addActionListener(e -> {
            String tipo = (String) cboTipo.getSelectedItem();
            if ("CLIENTE".equalsIgnoreCase(tipo)) {
                chkEsCliente.setSelected(true);
                chkEsCliente.setEnabled(false);
            } else {
                chkEsCliente.setEnabled(true);
            }
        });
    }

    private void cargarProveedores() {
        modeloTabla.setRowCount(0);
        List<Proveedor> proveedores = proveedorManager.obtenerTodosProveedores();

        for (Proveedor p : proveedores) {
            modeloTabla.addRow(new Object[]{
                p.getId(),
                p.getNombre(),
                p.getTipo(),
                p.getDocumento(),
                p.getContacto(),
                p.getEstado(),
                p.isEsCliente()
            });
        }
        limpiarFormulario();
    }

    private void seleccionarProveedor() {
        int filaSeleccionada = tablaProveedores.getSelectedRow();
        if (filaSeleccionada >= 0) {
            int modeloFila = tablaProveedores.convertRowIndexToModel(filaSeleccionada);
            Integer id = (Integer) modeloTabla.getValueAt(modeloFila, 0);
            proveedorSeleccionado = proveedorManager.obtenerProveedor(id);

            if (proveedorSeleccionado != null) {
                mostrarDatosProveedor(proveedorSeleccionado);
                modoEdicion = true;
                btnGuardar.setEnabled(true);
                btnEliminar.setEnabled(true);
            }
        } else {
            proveedorSeleccionado = null;
            limpiarFormulario();
            modoEdicion = false;
            btnGuardar.setEnabled(false);
            btnEliminar.setEnabled(false);
        }
    }

    private void mostrarDatosProveedor(Proveedor p) {
        txtNombre.setText(p.getNombre());
        cboTipo.setSelectedItem(p.getTipo().toUpperCase(Locale.ROOT));
        txtDocumento.setText(p.getDocumento());
        txtContacto.setText(p.getContacto());
        cboEstado.setSelectedItem(p.getEstado().toUpperCase(Locale.ROOT));
        chkEsCliente.setSelected(p.isEsCliente());

        if ("CLIENTE".equalsIgnoreCase(p.getTipo())) {
            chkEsCliente.setSelected(true);
            chkEsCliente.setEnabled(false);
        } else {
            chkEsCliente.setEnabled(true);
        }

        habilitarCampos(true);
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        cboTipo.setSelectedIndex(0);
        txtDocumento.setText("");
        txtContacto.setText("");
        cboEstado.setSelectedIndex(0);
        chkEsCliente.setSelected(false);
        chkEsCliente.setEnabled(true);
        proveedorSeleccionado = null;
        modoEdicion = false;
        habilitarCampos(false);
        tablaProveedores.clearSelection();
        btnGuardar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }

    private void habilitarCampos(boolean habilitar) {
        txtNombre.setEnabled(habilitar);
        cboTipo.setEnabled(habilitar);
        txtDocumento.setEnabled(habilitar);
        txtContacto.setEnabled(habilitar);
        cboEstado.setEnabled(habilitar);
        chkEsCliente.setEnabled(habilitar && !"CLIENTE".equalsIgnoreCase((String) cboTipo.getSelectedItem()));
    }

    private void nuevoProveedor() {
        limpiarFormulario();
        habilitarCampos(true);
        modoEdicion = false;
        btnGuardar.setEnabled(true);
        btnEliminar.setEnabled(false);
        txtNombre.requestFocus();
    }

    private void guardarProveedor() {
        try {
            String nombre = txtNombre.getText().trim();
            String tipo = ((String) cboTipo.getSelectedItem()).toUpperCase(Locale.ROOT);
            String documento = txtDocumento.getText().trim();
            String contacto = txtContacto.getText().trim();
            String estado = ((String) cboEstado.getSelectedItem()).toUpperCase(Locale.ROOT);
            boolean esCliente = chkEsCliente.isSelected();

            Proveedor p = new Proveedor();
            p.setNombre(nombre);
            p.setTipo(tipo);
            p.setDocumento(documento);
            p.setContacto(contacto);
            p.setEstado(estado);
            p.setEsCliente(esCliente);

            if (modoEdicion && proveedorSeleccionado != null) {
                p.setId(proveedorSeleccionado.getId());
                boolean exito = proveedorManager.actualizarProveedor(p);
                if (exito) {
                    JOptionPane.showMessageDialog(this, "Proveedor actualizado correctamente.");
                    cargarProveedores();
                } else {
                    JOptionPane.showMessageDialog(this, "Error al actualizar proveedor.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                boolean exito = proveedorManager.registrarProveedor(p);
                if (exito) {
                    JOptionPane.showMessageDialog(this, "Proveedor registrado correctamente.");
                    cargarProveedores();
                } else {
                    JOptionPane.showMessageDialog(this, "Error al registrar proveedor.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error inesperado: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarProveedor() {
        if (proveedorSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un proveedor para eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro que desea eliminar el proveedor seleccionado?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = proveedorManager.proveedorDAO.eliminarProveedor(proveedorSeleccionado.getId());
            if (exito) {
                JOptionPane.showMessageDialog(this, "Proveedor eliminado correctamente.");
                cargarProveedores();
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar el proveedor.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void abrirDialogoBusqueda() {
        String busqueda = JOptionPane.showInputDialog(this,
                "Ingrese nombre o documento para buscar:",
                "Buscar Proveedor", JOptionPane.QUESTION_MESSAGE);

        if (busqueda != null && !busqueda.trim().isEmpty()) {
            busqueda = busqueda.trim().toLowerCase(Locale.ROOT);
            List<Proveedor> todos = proveedorManager.obtenerTodosProveedores();
            for (Proveedor p : todos) {
                if (p.getNombre().toLowerCase(Locale.ROOT).contains(busqueda)
                        || p.getDocumento().toLowerCase(Locale.ROOT).contains(busqueda)) {
                    seleccionarProveedorEnTabla(p.getId());
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "No se encontró ningún proveedor con ese criterio.", "Buscar", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void seleccionarProveedorEnTabla(int id) {
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            if (((Integer) modeloTabla.getValueAt(i, 0)) == id) {
                int vistaIndex = tablaProveedores.convertRowIndexToView(i);
                tablaProveedores.setRowSelectionInterval(vistaIndex, vistaIndex);
                tablaProveedores.scrollRectToVisible(tablaProveedores.getCellRect(vistaIndex, 0, true));
                return;
            }
        }
    }

}



