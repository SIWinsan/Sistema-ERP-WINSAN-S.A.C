package com.winsan.ui;

import com.winsan.model.EPP;
import com.winsan.model.Trabajador;
import com.winsan.model.AsignacionEPP;
import com.winsan.service.InventarioManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class AsignacionEPPForm extends JFrame {

    private InventarioManager inventarioManager;
    private JTable tablaAsignaciones;
    private JTable tablaHistorial;
    private DefaultTableModel tableModelAsignaciones;
    private DefaultTableModel tableModelHistorial;
    private JComboBox<Trabajador> cmbTrabajadores;
    private JList<EPP> lstEPPs;
    private DefaultListModel<EPP> listModelEPP;

    // Colores para la interfaz
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color LIGHT_BG = new Color(250, 250, 250);
    private final Color PANEL_BG = new Color(245, 245, 245);

    public AsignacionEPPForm() {
        this.inventarioManager = new InventarioManager();
        initComponents();
        cargarDatos();
        applyModernStyle();
    }

    private void applyModernStyle() {
        try {
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 6);
            UIManager.put("ProgressBar.arc", 8);
            UIManager.put("ScrollBar.thumbArc", 8);
            UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initComponents() {
        setTitle("Asignación de EPP");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));

        tabbedPane.addTab("📦 Asignaciones", crearPanelAsignaciones());
        tabbedPane.addTab("📋 Historial", crearPanelHistorial());

        add(tabbedPane);
    }

    private JPanel crearPanelAsignaciones() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(LIGHT_BG);

        JPanel controlPanel = new JPanel(new BorderLayout(10, 10));
        controlPanel.setPreferredSize(new Dimension(350, 0));
        controlPanel.setBackground(PANEL_BG);
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel trabajadorPanel = createStyledPanel("👤 Seleccionar Trabajador");
        trabajadorPanel.setLayout(new BorderLayout(5, 5));

        cmbTrabajadores = new JComboBox<>();
        cmbTrabajadores.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbTrabajadores.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Trabajador) {
                    Trabajador t = (Trabajador) value;
                    setText(t.getNombreCompleto() + " - " + t.getCargo());
                }
                return this;
            }
        });

        JButton btnRefreshTrabajadores = createStyledButton("↻", "Actualizar lista de trabajadores");
        btnRefreshTrabajadores.addActionListener(e -> cargarTrabajadores());

        JPanel panelTrabajador = new JPanel(new BorderLayout(5, 5));
        panelTrabajador.setOpaque(false);
        panelTrabajador.add(new JLabel("Trabajador:"), BorderLayout.NORTH);
        panelTrabajador.add(cmbTrabajadores, BorderLayout.CENTER);
        panelTrabajador.add(btnRefreshTrabajadores, BorderLayout.EAST);

        trabajadorPanel.add(panelTrabajador, BorderLayout.NORTH);

        JPanel eppPanel = createStyledPanel("📦 EPPs Disponibles");
        eppPanel.setLayout(new BorderLayout(5, 5));

        listModelEPP = new DefaultListModel<>();
        lstEPPs = new JList<>(listModelEPP);
        lstEPPs.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstEPPs.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lstEPPs.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof EPP) {
                    EPP epp = (EPP) value;
                    setText(epp.getNombre() + " (" + epp.getStockDisponible() + " " + epp.getUnidadMedida() + ")");
                    setForeground(epp.getStockDisponible() <= 0 ? Color.GRAY : Color.BLACK);
                }
                return this;
            }
        });

        JScrollPane scrollEPPs = new JScrollPane(lstEPPs);
        scrollEPPs.setBorder(BorderFactory.createEmptyBorder());
        eppPanel.add(scrollEPPs, BorderLayout.CENTER);

        controlPanel.add(trabajadorPanel, BorderLayout.NORTH);
        controlPanel.add(eppPanel, BorderLayout.CENTER);

        JPanel asignadosPanel = createStyledPanel("✅ EPPs Asignados al Trabajador");
        asignadosPanel.setLayout(new BorderLayout(5, 5));

        String[] columnNames = {"EPP", "Cantidad", "Unidad", "Stock Disponible"};
        tableModelAsignaciones = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 1) return Integer.class;
                return String.class;
            }
        };

        tablaAsignaciones = new JTable(tableModelAsignaciones);
        styleTable(tablaAsignaciones);
        JScrollPane scrollAsignaciones = new JScrollPane(tablaAsignaciones);
        scrollAsignaciones.setBorder(BorderFactory.createEmptyBorder());

        asignadosPanel.add(scrollAsignaciones, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);

        JButton btnAsignar = createPrimaryButton("📦 Asignar EPP", "Asignar EPP seleccionado al trabajador");
        JButton btnDevolver = createSecondaryButton("↩ Devolver EPP", "Devolver EPP seleccionado");
        JButton btnRefresh = createSecondaryButton("🔄 Actualizar", "Actualizar información");

        buttonPanel.add(btnAsignar);
        buttonPanel.add(btnDevolver);
        buttonPanel.add(btnRefresh);

        panel.add(controlPanel, BorderLayout.WEST);
        panel.add(asignadosPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        cmbTrabajadores.addActionListener(e -> actualizarDatosTrabajador());

        btnAsignar.addActionListener(e -> {
            Trabajador trabajador = (Trabajador) cmbTrabajadores.getSelectedItem();
            EPP eppSeleccionado = lstEPPs.getSelectedValue();

            if (trabajador != null && eppSeleccionado != null) {
                asignarEPP(trabajador, eppSeleccionado);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Seleccione un trabajador y un EPP",
                        "Advertencia", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnDevolver.addActionListener(e -> {
            Trabajador trabajador = (Trabajador) cmbTrabajadores.getSelectedItem();
            int selectedRow = tablaAsignaciones.getSelectedRow();

            if (trabajador != null && selectedRow != -1) {
                devolverEPP(trabajador, selectedRow);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Seleccione un trabajador y un EPP asignado",
                        "Advertencia", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnRefresh.addActionListener(e -> actualizarDatosTrabajador());

        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(LIGHT_BG);

        JPanel filterPanel = createStyledPanel("🔍 Filtros");
        filterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        JComboBox<Trabajador> cmbFiltroTrabajador = new JComboBox<>();
        cmbFiltroTrabajador.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbFiltroTrabajador.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Trabajador) {
                    Trabajador t = (Trabajador) value;
                    setText(t.getNombreCompleto() + " - " + t.getCargo());
                } else {
                    setText("Todos los trabajadores");
                }
                return this;
            }
        });

        JComboBox<String> cmbFiltroTipo = new JComboBox<>(new String[]{"Todos", "Entrega", "Devolución", "Cambio"});
        cmbFiltroTipo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton btnFiltrar = createPrimaryButton("🔍 Filtrar", "Aplicar filtros seleccionados");
        JButton btnLimpiar = createSecondaryButton("🗑️ Limpiar", "Limpiar todos los filtros");

        filterPanel.add(new JLabel("Trabajador:"));
        filterPanel.add(cmbFiltroTrabajador);
        filterPanel.add(new JLabel("Tipo:"));
        filterPanel.add(cmbFiltroTipo);
        filterPanel.add(btnFiltrar);
        filterPanel.add(btnLimpiar);

        String[] columnNames = {"Fecha", "Trabajador", "EPP", "Tipo", "Cantidad", "Observaciones"};
        tableModelHistorial = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 4) return Integer.class;
                return String.class;
            }
        };

        tablaHistorial = new JTable(tableModelHistorial);
        styleTable(tablaHistorial);
        aplicarRendererResumenHistorial(); // Aplica el renderer para fila resumen

        JScrollPane scrollHistorial = new JScrollPane(tablaHistorial);
        scrollHistorial.setBorder(BorderFactory.createEmptyBorder());

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollHistorial, BorderLayout.CENTER);

        cargarTrabajadoresCombo(cmbFiltroTrabajador);
        cargarHistorialCompleto();

        btnFiltrar.addActionListener(e -> filtrarHistorial(
                (Trabajador) cmbFiltroTrabajador.getSelectedItem(),
                (String) cmbFiltroTipo.getSelectedItem()
        ));

        btnLimpiar.addActionListener(e -> {
            cmbFiltroTrabajador.setSelectedIndex(0);
            cmbFiltroTipo.setSelectedIndex(0);
            cargarHistorialCompleto();
        });

        return panel;
    }

    private void aplicarRendererResumenHistorial() {
        tablaHistorial.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Color resumenBg = new Color(220, 240, 255);
            private final Font resumenFont = new Font("Segoe UI", Font.BOLD, 12);

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (row == table.getRowCount() - 1) { // Última fila = resumen
                    c.setBackground(resumenBg);
                    c.setFont(resumenFont);
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        });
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

    private JButton createPrimaryButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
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
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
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

    private JButton createStyledButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(25);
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

        if (table == tablaAsignaciones) {
            table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
            table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        } else if (table == tablaHistorial) {
            table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
            table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        }
    }

    private void cargarTrabajadores() {
        cmbTrabajadores.removeAllItems();
        List<Trabajador> trabajadores = inventarioManager.obtenerTrabajadoresActivos();
        for (Trabajador trabajador : trabajadores) {
            cmbTrabajadores.addItem(trabajador);
        }
    }

    private void cargarTrabajadoresCombo(JComboBox<Trabajador> comboBox) {
        comboBox.removeAllItems();
        comboBox.addItem(null); // Opción "Todos"
        List<Trabajador> trabajadores = inventarioManager.obtenerTrabajadoresActivos();
        for (Trabajador trabajador : trabajadores) {
            comboBox.addItem(trabajador);
        }
    }

    private void actualizarDatosTrabajador() {
        Trabajador selected = (Trabajador) cmbTrabajadores.getSelectedItem();
        if (selected != null) {
            actualizarEPPsAsignados(selected.getIdTrabajador());
            actualizarEPPsDisponibles(selected);
        }
    }

    private void actualizarEPPsAsignados(int idTrabajador) {
        tableModelAsignaciones.setRowCount(0);
        Map<Integer, Integer> eppsAsignados = inventarioManager.obtenerEPPsAsignadosPorTrabajador(idTrabajador);

        for (Map.Entry<Integer, Integer> entry : eppsAsignados.entrySet()) {
            EPP epp = inventarioManager.obtenerEPPPorId(entry.getKey());
            if (epp != null) {
                tableModelAsignaciones.addRow(new Object[]{
                        epp.getNombre(),
                        entry.getValue(),
                        epp.getUnidadMedida(),
                        epp.getStockDisponible()
                });
            }
        }
    }

    private void actualizarEPPsDisponibles(Trabajador trabajador) {
        listModelEPP.clear();
        List<EPP> eppsDisponibles = inventarioManager.obtenerEPPsConStockDisponible();

        for (EPP epp : eppsDisponibles) {
            listModelEPP.addElement(epp);
        }

        lstEPPs.setModel(listModelEPP);
    }

    private void asignarEPP(Trabajador trabajador, EPP epp) {
        if (epp.getStockDisponible() <= 0) {
                        JOptionPane.showMessageDialog(this,
                    "No hay stock disponible de " + epp.getNombre(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String cantidadStr = JOptionPane.showInputDialog(this,
                "Cantidad a asignar de " + epp.getNombre() + " (Máximo: " + epp.getStockDisponible() + " " + epp.getUnidadMedida() + "):",
                "1");

        if (cantidadStr == null) {
            return; // Usuario canceló
        }
        try {
            int cantidad = Integer.parseInt(cantidadStr);
            if (cantidad > 0 && cantidad <= epp.getStockDisponible()) {
                String observaciones = JOptionPane.showInputDialog(this,
                        "Observaciones (opcional):");

                if (observaciones == null) {
                    observaciones = "";
                }

                if (inventarioManager.entregarEPP(
                        trabajador.getIdTrabajador(),
                        epp.getIdEpp(),
                        cantidad,
                        observaciones)) {

                    JOptionPane.showMessageDialog(this, "✅ EPP asignado exitosamente");
                    actualizarDatosTrabajador();
                    cargarHistorialCompleto(); // Actualizar historial para reflejar cambios
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Error al asignar EPP");
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Cantidad inválida. Debe ser entre 1 y " + epp.getStockDisponible());
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un número válido");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void devolverEPP(Trabajador trabajador, int rowIndex) {
        String eppNombre = (String) tableModelAsignaciones.getValueAt(rowIndex, 0);
        int cantidadAsignada = (Integer) tableModelAsignaciones.getValueAt(rowIndex, 1);

        String cantidadStr = JOptionPane.showInputDialog(this,
                "Cantidad a devolver de " + eppNombre + " (Máximo: " + cantidadAsignada + "):",
                String.valueOf(cantidadAsignada));

        if (cantidadStr == null) {
            return;
        }

        try {
            int cantidad = Integer.parseInt(cantidadStr);
            if (cantidad > 0 && cantidad <= cantidadAsignada) {
                String observaciones = JOptionPane.showInputDialog(this,
                        "Observaciones (opcional):");

                if (observaciones == null) {
                    observaciones = "";
                }

                List<EPP> epps = inventarioManager.buscarEPPsPorNombre(eppNombre);
                if (!epps.isEmpty()) {
                    EPP epp = epps.get(0);

                    if (inventarioManager.devolverEPP(
                            trabajador.getIdTrabajador(),
                            epp.getIdEpp(),
                            cantidad,
                            observaciones)) {

                        JOptionPane.showMessageDialog(this, "✅ EPP devuelto exitosamente");
                        actualizarDatosTrabajador();
                        cargarHistorialCompleto(); // Actualizar historial para reflejar cambios
                    } else {
                        JOptionPane.showMessageDialog(this, "❌ Error al devolver EPP");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "EPP no encontrado");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Cantidad inválida");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un número válido");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void cargarHistorialCompleto() {
        try {
            tableModelHistorial.setRowCount(0);
            List<AsignacionEPP> historial = inventarioManager.obtenerHistorialCompleto();

            if (historial.isEmpty()) {
                tableModelHistorial.addRow(new Object[]{"No hay registros en el historial", "", "", "", "", ""});
                return;
            }

            int totalRegistros = 0;
            int totalCantidad = 0;

            for (AsignacionEPP asignacion : historial) {
                Trabajador trabajador = inventarioManager.obtenerTrabajadorPorId(asignacion.getIdTrabajador());
                String nombreTrabajador = (trabajador != null) ? trabajador.getNombreCompleto() : "Desconocido";

                EPP epp = inventarioManager.obtenerEPPPorId(asignacion.getIdEpp());
                String nombreEPP = (epp != null) ? epp.getNombre() : "Desconocido";

                String tipoMovimiento;
                switch (asignacion.getTipoMovimiento()) {
                    case AsignacionEPP.TIPO_ENTREGA:
                        tipoMovimiento = "Entrega";
                        break;
                    case AsignacionEPP.TIPO_DEVOLUCION:
                        tipoMovimiento = "Devolución";
                        break;
                    case AsignacionEPP.TIPO_CAMBIO:
                        tipoMovimiento = "Cambio";
                        break;
                    default:
                        tipoMovimiento = "Desconocido";
                }

                tableModelHistorial.addRow(new Object[]{
                        asignacion.getFechaEntrega(),
                        nombreTrabajador,
                        nombreEPP,
                        tipoMovimiento,
                        asignacion.getCantidad(),
                        asignacion.getObservaciones()
                });

                totalRegistros++;
                totalCantidad += asignacion.getCantidad();
            }

            // Agregar fila resumen al final
            tableModelHistorial.addRow(new Object[]{
                    "Resumen:",
                    "Total Registros: " + totalRegistros,
                    "",
                    "",
                    "Total Cantidad: " + totalCantidad,
                    ""
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar el historial: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void filtrarHistorial(Trabajador trabajador, String tipo) {
        try {
            tableModelHistorial.setRowCount(0);
            List<AsignacionEPP> historialFiltrado;

            String tipoMovimiento = null;
            if (!"Todos".equals(tipo)) {
                switch (tipo) {
                    case "Entrega":
                        tipoMovimiento = AsignacionEPP.TIPO_ENTREGA;
                        break;
                    case "Devolución":
                        tipoMovimiento = AsignacionEPP.TIPO_DEVOLUCION;
                        break;
                    case "Cambio":
                        tipoMovimiento = AsignacionEPP.TIPO_CAMBIO;
                        break;
                }
            }

            if (trabajador == null && tipoMovimiento == null) {
                historialFiltrado = inventarioManager.obtenerHistorialCompleto();
            } else if (trabajador != null && tipoMovimiento == null) {
                historialFiltrado = inventarioManager.obtenerHistorialPorTrabajador(trabajador.getIdTrabajador());
            } else if (trabajador == null && tipoMovimiento != null) {
                historialFiltrado = inventarioManager.obtenerHistorialPorTipo(tipoMovimiento);
            } else {
                historialFiltrado = inventarioManager.obtenerHistorialPorTrabajador(trabajador.getIdTrabajador());
              
            }

            if (historialFiltrado.isEmpty()) {
                tableModelHistorial.addRow(new Object[]{"No hay registros con los filtros aplicados", "", "", "", "", ""});
                return;
            }

            int totalRegistros = 0;
            int totalCantidad = 0;

            for (AsignacionEPP asignacion : historialFiltrado) {
                Trabajador trabajadorObj = inventarioManager.obtenerTrabajadorPorId(asignacion.getIdTrabajador());
                String nombreTrabajador = (trabajadorObj != null) ? trabajadorObj.getNombreCompleto() : "Desconocido";

                EPP epp = inventarioManager.obtenerEPPPorId(asignacion.getIdEpp());
                String nombreEPP = (epp != null) ? epp.getNombre() : "Desconocido";

                String tipoMovimientoStr;
                switch (asignacion.getTipoMovimiento()) {
                    case AsignacionEPP.TIPO_ENTREGA:
                        tipoMovimientoStr = "Entrega";
                        break;
                    case AsignacionEPP.TIPO_DEVOLUCION:
                        tipoMovimientoStr = "Devolución";
                        break;
                    case AsignacionEPP.TIPO_CAMBIO:
                        tipoMovimientoStr = "Cambio";
                        break;
                    default:
                        tipoMovimientoStr = "Desconocido";
                }

                tableModelHistorial.addRow(new Object[]{
                        asignacion.getFechaEntrega(),
                        nombreTrabajador,
                        nombreEPP,
                        tipoMovimientoStr,
                        asignacion.getCantidad(),
                        asignacion.getObservaciones()
                });

                totalRegistros++;
                totalCantidad += asignacion.getCantidad();
            }

            // Agregar fila resumen al final
            tableModelHistorial.addRow(new Object[]{
                    "Resumen:",
                    "Total Registros: " + totalRegistros,
                    "",
                    "",
                    "Total Cantidad: " + totalCantidad,
                    ""
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al filtrar el historial: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void cargarDatos() {
        try {
            cargarTrabajadores();

            if (cmbTrabajadores.getItemCount() > 0) {
                cmbTrabajadores.setSelectedIndex(0);
                actualizarDatosTrabajador();
            }

            cargarHistorialCompleto();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar datos iniciales: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
        