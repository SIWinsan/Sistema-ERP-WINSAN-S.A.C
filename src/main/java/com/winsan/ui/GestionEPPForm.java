package com.winsan.ui;

import com.winsan.model.EPP;
import com.winsan.service.InventarioManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

public class GestionEPPForm extends JFrame {

    private InventarioManager inventarioManager;
    private JTable tablaEPP;
    private DefaultTableModel tableModel;

    // Colores para la interfaz
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color LIGHT_BG = new Color(250, 250, 250);
    private final Color PANEL_BG = new Color(245, 245, 245);

    public GestionEPPForm() {
        this.inventarioManager = new InventarioManager();
        initComponents();
        cargarDatosEPP();
        aplicarEstilos();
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

    private void initComponents() {
        setTitle("🛡️ Gestión de Inventario EPP");
         setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximizar ventana
        setMinimumSize(new Dimension(800, 600)); // Tamaño mínimo para buena usabilidad
        setLocationRelativeTo(null); // Centrar en pantalla

        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(LIGHT_BG);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        buttonPanel.setOpaque(false);
        
        JButton btnAgregar = createPrimaryButton("➕ Agregar EPP", "Agregar nuevo equipo de protección personal");
        JButton btnEditar = createSecondaryButton("✏️ Editar", "Editar EPP seleccionado");
        JButton btnEliminar = createSecondaryButton("🗑️ Eliminar", "Eliminar EPP seleccionado");
        JButton btnActualizar = createSecondaryButton("📦 Actualizar Stock", "Actualizar stock del EPP seleccionado");
        JButton btnRefresh = createSecondaryButton("🔄 Actualizar", "Actualizar lista de EPP");

        buttonPanel.add(btnAgregar);
        buttonPanel.add(btnEditar);
        buttonPanel.add(btnEliminar);
        buttonPanel.add(btnActualizar);
        buttonPanel.add(btnRefresh);

        // Tabla de EPP
        String[] columnNames = {"ID", "Nombre", "Descripción", "Stock Total", "Stock Disponible", "Unidad Medida", "Estado"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3 || columnIndex == 4) return Integer.class;
                return String.class;
            }
        };
        
        tablaEPP = new JTable(tableModel);
        styleTable(tablaEPP);
        JScrollPane scrollPane = new JScrollPane(tablaEPP);
        scrollPane.setBorder(BorderFactory.createTitledBorder("📋 Lista de Equipos de Protección Personal"));

        // Panel de estadísticas
        JPanel statsPanel = createStatsPanel();

        mainPanel.add(buttonPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(statsPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Listeners
        btnAgregar.addActionListener(e -> agregarEPP());
        btnEditar.addActionListener(e -> editarEPP());
        btnEliminar.addActionListener(e -> eliminarEPP());
        btnActualizar.addActionListener(e -> actualizarStock());
        btnRefresh.addActionListener(e -> cargarDatosEPP());
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder("📊 Estadísticas del Inventario"));
        
        JLabel totalLabel = createStatsLabel("Total EPP: 0");
        JLabel stockLabel = createStatsLabel("Stock Total: 0");
        JLabel disponLabel = createStatsLabel("Disponible: 0");
        
        panel.add(totalLabel);
        panel.add(stockLabel);
        panel.add(disponLabel);
        
        return panel;
    }

    private JLabel createStatsLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(PRIMARY_COLOR);
        label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        return label;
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
        
        // Centrar contenido en columnas numéricas
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 3 || i == 4) { // Columnas de stock
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
        
        // Renderer para columna de estado de stock
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                int stockDisponible = (Integer) table.getValueAt(row, 4);
                int stockTotal = (Integer) table.getValueAt(row, 3);
                
                if (stockDisponible == 0) {
                    c.setForeground(Color.RED);
                    ((JLabel) c).setText("❌ Agotado");
                } else if (stockDisponible < stockTotal * 0.2) {
                    c.setForeground(Color.ORANGE.darker());
                    ((JLabel) c).setText("⚠️ Bajo Stock");
                } else {
                    c.setForeground(ACCENT_COLOR);
                    ((JLabel) c).setText("✅ Disponible");
                }
                
                ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });
    }

    private void cargarDatosEPP() {
        System.out.println("Cargando datos EPP...");
        tableModel.setRowCount(0);
        List<EPP> epps = inventarioManager.obtenerTodosLosEPPs();

        System.out.println("EPPs encontrados: " + epps.size());

        int totalStock = 0;
        int totalDisponible = 0;

        for (EPP epp : epps) {
            System.out.println("EPP: " + epp.getNombre() + " - Stock: " + epp.getStockDisponible());
            
            totalStock += epp.getStockTotal();
            totalDisponible += epp.getStockDisponible();
            
            Object[] row = {
                epp.getIdEpp(),
                epp.getNombre(),
                epp.getDescripcion(),
                epp.getStockTotal(),
                epp.getStockDisponible(),
                epp.getUnidadMedida(),
                "" // Estado se calcula en el renderer
            };
            tableModel.addRow(row);
        }
        
        // Actualizar estadísticas
        actualizarEstadisticas(epps.size(), totalStock, totalDisponible);
    }

    private void actualizarEstadisticas(int totalEPP, int totalStock, int totalDisponible) {
        Component[] components = ((JPanel) ((JPanel) getContentPane().getComponent(0)).getComponent(2)).getComponents();
        ((JLabel) components[0]).setText("Total EPP: " + totalEPP);
        ((JLabel) components[1]).setText("Stock Total: " + totalStock);
        ((JLabel) components[2]).setText("Disponible: " + totalDisponible);
    }

    private void agregarEPP() {
        JDialog dialog = new JDialog(this, "➕ Agregar Nuevo EPP", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(LIGHT_BG);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(PANEL_BG);

        JTextField txtNombre = createStyledTextField();
        JTextField txtDescripcion = createStyledTextField();
        JSpinner spnStockTotal = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        JSpinner spnStockDisponible = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        JTextField txtUnidadMedida = createStyledTextField();

        panel.add(createStyledLabel("📝 Nombre:"));
        panel.add(txtNombre);
        panel.add(createStyledLabel("📋 Descripción:"));
        panel.add(txtDescripcion);
        panel.add(createStyledLabel("📦 Stock Total:"));
        panel.add(spnStockTotal);
        panel.add(createStyledLabel("✅ Stock Disponible:"));
        panel.add(spnStockDisponible);
        panel.add(createStyledLabel("📏 Unidad Medida:"));
        panel.add(txtUnidadMedida);

        JButton btnGuardar = createPrimaryButton("💾 Guardar", "Guardar nuevo EPP");
        JButton btnCancelar = createSecondaryButton("❌ Cancelar", "Cancelar operación");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnGuardar);
        buttonPanel.add(btnCancelar);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        btnGuardar.addActionListener(e -> {
            try {
                EPP nuevoEPP = new EPP(
                        txtNombre.getText(),
                        txtDescripcion.getText(),
                        (Integer) spnStockTotal.getValue(),
                        (Integer) spnStockDisponible.getValue(),
                        txtUnidadMedida.getText()
                );

                int id = inventarioManager.crearEPP(nuevoEPP);
                if (id != -1) {
                    JOptionPane.showMessageDialog(this, "✅ EPP agregado exitosamente");
                    cargarDatosEPP();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Error al agregar EPP");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        });

        btnCancelar.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private void editarEPP() {
        int selectedRow = tablaEPP.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Seleccione un EPP para editar");
            return;
        }

        int idEpp = (Integer) tableModel.getValueAt(selectedRow, 0);
        EPP epp = inventarioManager.obtenerTodosLosEPPs().stream()
                .filter(e -> e.getIdEpp() == idEpp)
                .findFirst()
                .orElse(null);

        if (epp == null) {
            JOptionPane.showMessageDialog(this, "❌ EPP no encontrado");
            return;
        }

        JDialog dialog = new JDialog(this, "✏️ Editar EPP", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(LIGHT_BG);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(PANEL_BG);

        JTextField txtNombre = createStyledTextField();
        txtNombre.setText(epp.getNombre());
        JTextField txtDescripcion = createStyledTextField();
        txtDescripcion.setText(epp.getDescripcion());
        JSpinner spnStockTotal = new JSpinner(new SpinnerNumberModel(epp.getStockTotal(), 0, 10000, 1));
        JSpinner spnStockDisponible = new JSpinner(new SpinnerNumberModel(epp.getStockDisponible(), 0, 10000, 1));
        JTextField txtUnidadMedida = createStyledTextField();
        txtUnidadMedida.setText(epp.getUnidadMedida());

        panel.add(createStyledLabel("📝 Nombre:"));
        panel.add(txtNombre);
        panel.add(createStyledLabel("📋 Descripción:"));
        panel.add(txtDescripcion);
        panel.add(createStyledLabel("📦 Stock Total:"));
        panel.add(spnStockTotal);
        panel.add(createStyledLabel("✅ Stock Disponible:"));
        panel.add(spnStockDisponible);
        panel.add(createStyledLabel("📏 Unidad Medida:"));
        panel.add(txtUnidadMedida);

        JButton btnGuardar = createPrimaryButton("💾 Guardar", "Guardar cambios");
        JButton btnCancelar = createSecondaryButton("❌ Cancelar", "Cancelar edición");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnGuardar);
        buttonPanel.add(btnCancelar);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        btnGuardar.addActionListener(e -> {
            try {
                epp.setNombre(txtNombre.getText());
                epp.setDescripcion(txtDescripcion.getText());
                epp.setStockTotal((Integer) spnStockTotal.getValue());
                epp.setStockDisponible((Integer) spnStockDisponible.getValue());
                epp.setUnidadMedida(txtUnidadMedida.getText());

                if (inventarioManager.actualizarEPP(epp)) {
                    JOptionPane.showMessageDialog(this, "✅ EPP actualizado exitosamente");
                    cargarDatosEPP();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Error al actualizar EPP");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        });

        btnCancelar.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void eliminarEPP() {
        int selectedRow = tablaEPP.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Seleccione un EPP para eliminar");
            return;
        }

        int idEpp = (Integer) tableModel.getValueAt(selectedRow, 0);
        String nombreEPP = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar el EPP:\n\"" + nombreEPP + "\"?", 
                "⚠️ Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (tieneAsignacionesActivas(idEpp)) {
                JOptionPane.showMessageDialog(this,
                        "❌ No se puede eliminar el EPP porque tiene asignaciones activas");
                return;
            }

            if (inventarioManager.obtenerTodosLosEPPs().stream()
                    .anyMatch(e -> e.getIdEpp() == idEpp && inventarioManager.eliminarEPP(idEpp))) {
                JOptionPane.showMessageDialog(this, "✅ EPP eliminado exitosamente");
                cargarDatosEPP();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Error al eliminar EPP");
            }
        }
    }

    private boolean tieneAsignacionesActivas(int idEpp) {
        // Implementar lógica para verificar asignaciones activas
        return false;
    }

    private void actualizarStock() {
        int selectedRow = tablaEPP.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Seleccione un EPP para actualizar stock");
            return;
        }

        int idEpp = (Integer) tableModel.getValueAt(selectedRow, 0);
        String nombreEPP = (String) tableModel.getValueAt(selectedRow, 1);
        int stockActual = (Integer) tableModel.getValueAt(selectedRow, 4);

        String input = JOptionPane.showInputDialog(this,
                "Agregar stock a: " + nombreEPP + "\nStock actual: " + stockActual + 
                "\n\nIngrese la cantidad a agregar:", "0");

        try {
            int cantidad = Integer.parseInt(input);
            if (cantidad > 0) {
                if (inventarioManager.agregarStock(idEpp, cantidad)) {
                    JOptionPane.showMessageDialog(this, "✅ Stock actualizado exitosamente");
                    cargarDatosEPP();
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Error al actualizar stock");
                }
            } else if (cantidad < 0) {
                JOptionPane.showMessageDialog(this, "⚠️ La cantidad debe ser positiva");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "❌ Ingrese un número válido");
        }
    }

    private boolean eliminarEPP(int idEpp) {
        // Implementar lógica de eliminación
        return false;
    }
}