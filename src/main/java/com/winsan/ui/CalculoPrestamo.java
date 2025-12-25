package com.winsan.ui;
import com.mysql.cj.x.protobuf.MysqlxNotice.Frame;
import com.winsan.ui.DetallePrestamoDialog;
import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.Trabajador;
import com.winsan.model.Prestamo;
import com.winsan.service.PagoManager;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Diálogo para el cálculo y registro de préstamos a trabajadores
 */
public class CalculoPrestamo extends JFrame {

    private TrabajadorDAO trabajadorDAO;
    private PagoManager pagoManager;

    // Colores para la interfaz
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(231, 76, 60);
    private final Color LIGHT_BG = new Color(250, 250, 250);
    private final Color PANEL_BG = new Color(245, 245, 245);

    // Variables de componentes
    private JComboBox<ComboItem> cboTrabajadores;
    private JTextField txtMonto;
    private JTextField txtMeses;
    private JButton btnRegistrar;
    private JButton btnCancelar;
    private JButton btnPagarCuota;
    private JLabel lblMontoMaximo;
    private JLabel lblCuotaMensual;
    private JTable tblPrestamos;
    private JScrollPane scrollPrestamos;
    private JTabbedPane tabbedPane;

    /**
     * Creates new form CalculoPrestamo
     */
    public CalculoPrestamo(java.awt.Frame parent, boolean modal) {
        initComponents();
        initComponentsCustom();

        // 🔹 Al iniciar, mostrar todos los préstamos activos
        cargarTodosLosPrestamos();

        cboTrabajadores.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ComboItem item = (ComboItem) cboTrabajadores.getSelectedItem();
                if (item != null && item.getId() != 0) {
                    verificarPrestamosActivos(item.getId());
                    actualizarMontoMaximo(item.getId());
                    cargarPrestamosTrabajador(item.getId());
                } else {
                    // 🔹 Si no hay trabajador seleccionado → mostrar todos
                    cargarTodosLosPrestamos();
                }
            }
        });

        // Listener para calcular cuota automáticamente
        ActionListener calcularCuotaListener = e -> calcularCuotaMensual();
        txtMonto.addActionListener(calcularCuotaListener);
        txtMeses.addActionListener(calcularCuotaListener);
    }

    private void initComponentsCustom() {
        trabajadorDAO = new TrabajadorDAO();
        pagoManager = new PagoManager();
        cargarTrabajadores();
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

        cboTrabajadores.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtMonto.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtMeses.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        stylizeTextField(txtMonto);
        stylizeTextField(txtMeses);
    }

    private void stylizeTextField(JTextField field) {
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    private void cargarTrabajadores() {
        try {
            List<Trabajador> trabajadores = trabajadorDAO.obtenerTodos();
            cboTrabajadores.removeAllItems();
            cboTrabajadores.addItem(new ComboItem(0, "👤 Seleccione trabajador"));

            for (Trabajador trabajador : trabajadores) {
                cboTrabajadores.addItem(new ComboItem(
                        trabajador.getIdTrabajador(),
                        trabajador.getNombres() + " " + trabajador.getApellidos()
                ));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar trabajadores: " + e.getMessage());
        }
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("💰 Gestión de Préstamos");
        setResizable(true);
        setSize(900, 600);
        setMinimumSize(new Dimension(800, 500));
        setBackground(LIGHT_BG);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(LIGHT_BG);

        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        selectionPanel.setOpaque(false);
        selectionPanel.add(createStyledLabel("👤 Trabajador:"));
        cboTrabajadores = new JComboBox<>();
        cboTrabajadores.setPreferredSize(new Dimension(250, 30));
        selectionPanel.add(cboTrabajadores);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel newLoanPanel = createNewLoanPanel();
        tabbedPane.addTab("➕ Nuevo Préstamo", newLoanPanel);

        JPanel activeLoansPanel = createActiveLoansPanel();
        tabbedPane.addTab("📋 Préstamos Activos", activeLoansPanel);

        mainPanel.add(selectionPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(mainPanel, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);

        setupEventListeners();
    }

    private JPanel createNewLoanPanel() {
        JPanel panel = createStyledPanel("📋 Datos del Nuevo Préstamo");
        panel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStyledLabel("💰 Límite de Préstamo:"), gbc);
        gbc.gridx = 1;
        lblMontoMaximo = createInfoLabel("Seleccione un trabajador");
        panel.add(lblMontoMaximo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("💵 Monto Solicitado:"), gbc);
        gbc.gridx = 1;
        txtMonto = new JTextField();
        txtMonto.setPreferredSize(new Dimension(200, 30));
        panel.add(txtMonto, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("📅 Cuotas (Meses):"), gbc);
        gbc.gridx = 1;
        txtMeses = new JTextField();
        txtMeses.setPreferredSize(new Dimension(100, 30));
        panel.add(txtMeses, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createStyledLabel("📊 Cuota Mensual Estimada:"), gbc);
        gbc.gridx = 1;
        lblCuotaMensual = createInfoLabel("S/ 0.00");
        lblCuotaMensual.setForeground(PRIMARY_COLOR);
        lblCuotaMensual.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lblCuotaMensual, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        buttonPanel.setOpaque(false);

        btnRegistrar = createPrimaryButton("💳 Registrar Préstamo", "Registrar el préstamo seleccionado");
        btnCancelar = createSecondaryButton("❌ Cancelar", "Cerrar sin guardar");

        buttonPanel.add(btnRegistrar);
        buttonPanel.add(btnCancelar);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel createActiveLoansPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setBackground(PANEL_BG);

        String[] columnNames = {"ID", "Fecha", "Monto Total", "Cuotas", "Pagadas", "Saldo", "Cuota Mensual", "Estado"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tblPrestamos = new JTable(model);
        tblPrestamos.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tblPrestamos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tblPrestamos.setRowHeight(25);
        tblPrestamos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        scrollPrestamos = new JScrollPane(tblPrestamos);
        scrollPrestamos.setBorder(BorderFactory.createTitledBorder("📊 Préstamos Activos"));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        actionPanel.setOpaque(false);

        btnPagarCuota = createPrimaryButton("💵 Pagar Cuota", "Registrar pago de cuota del préstamo seleccionado");
        JButton btnVerDetalles = createSecondaryButton("👁 Ver Detalles", "Ver detalles del préstamo seleccionado");
        btnVerDetalles.addActionListener(e -> verDetallesPrestamo());

        actionPanel.add(btnPagarCuota);
        actionPanel.add(btnVerDetalles);

        panel.add(scrollPrestamos, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        btnPagarCuota.addActionListener(e -> pagarCuotaPrestamo());

        return panel;
    }

    private JPanel createStyledPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                title, 0, 0,
                new Font("Segoe UI", Font.BOLD, 12), PRIMARY_COLOR
        ));
        panel.setBackground(PANEL_BG);
        return panel;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(Color.DARK_GRAY);
        return label;
    }

    private JButton createPrimaryButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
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
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { button.setBackground(new Color(240, 240, 240)); }
            public void mouseExited(java.awt.event.MouseEvent evt) { button.setBackground(Color.WHITE); }
        });
        return button;
    }

    private void setupEventListeners() {
        btnCancelar.addActionListener(e -> this.dispose());
        btnRegistrar.addActionListener(e -> registrarPrestamo());
    }

    private void calcularCuotaMensual() {
        try {
            BigDecimal monto = new BigDecimal(txtMonto.getText().trim());
            int cuotas = Integer.parseInt(txtMeses.getText().trim());
            if (monto.compareTo(BigDecimal.ZERO) > 0 && cuotas > 0) {
                BigDecimal cuotaMensual = pagoManager.calcularCuotaMensual(monto, cuotas);
                lblCuotaMensual.setText("S/ " + cuotaMensual);
                lblCuotaMensual.setForeground(ACCENT_COLOR);
            }
        } catch (Exception e) {
            lblCuotaMensual.setText("S/ 0.00");
            lblCuotaMensual.setForeground(Color.GRAY);
        }
    }

    private void actualizarMontoMaximo(int idTrabajador) {
        try {
            BigDecimal montoMaximo = pagoManager.obtenerMontoMaximoPrestamo(idTrabajador);
            lblMontoMaximo.setText("S/ " + montoMaximo);
            lblMontoMaximo.setForeground(PRIMARY_COLOR);
        } catch (Exception e) {
            lblMontoMaximo.setText("Error al calcular");
            lblMontoMaximo.setForeground(Color.RED);
        }
    }

    private void cargarPrestamosTrabajador(int idTrabajador) {
        try {
            List<Prestamo> prestamos = pagoManager.obtenerPrestamosActivos(idTrabajador);
            cargarPrestamosEnTabla(prestamos);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar préstamos: " + e.getMessage());
        }
    }

    private void cargarTodosLosPrestamos() {
        try {
            List<Prestamo> prestamos = pagoManager.listarPrestamos(0); // 0 = todos

            cargarPrestamosEnTabla(prestamos);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar préstamos: " + e.getMessage());
        }
    }

    private void cargarPrestamosEnTabla(List<Prestamo> prestamos) {
        DefaultTableModel model = (DefaultTableModel) tblPrestamos.getModel();
        model.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Prestamo prestamo : prestamos) {
            Object[] row = {
                prestamo.getIdPrestamo(),
                prestamo.getFechaPrestamo().format(formatter),
                "S/ " + prestamo.getMontoTotal(),
                prestamo.getCuotas(),
                prestamo.getCuotasPagadas(),
                "S/ " + prestamo.getSaldoPendiente(),
                "S/ " + prestamo.getMontoPorCuota(),
                prestamo.getEstado()
            };
            model.addRow(row);
        }
    }

    private void registrarPrestamo() {
        try {
            ComboItem item = (ComboItem) cboTrabajadores.getSelectedItem();
            if (item == null || item.getId() == 0) {
                JOptionPane.showMessageDialog(this, "Seleccione un trabajador válido");
                return;
            }
            boolean puedeSolicitar = pagoManager.puedeSolicitarPrestamo(item.getId());
            if (!puedeSolicitar) {
                JOptionPane.showMessageDialog(this,
                        "❌ No puede solicitar préstamo. El trabajador tiene préstamos activos.",
                        "Préstamos Activos", JOptionPane.ERROR_MESSAGE);
                return;
            }
            BigDecimal monto;
            try {
                monto = new BigDecimal(txtMonto.getText().trim());
                if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                    JOptionPane.showMessageDialog(this, "El monto debe ser mayor a cero");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Ingrese un monto válido");
                return;
            }
            BigDecimal montoMaximo = pagoManager.obtenerMontoMaximoPrestamo(item.getId());
            if (monto.compareTo(montoMaximo) > 0) {
                JOptionPane.showMessageDialog(this,
                        "❌ El monto excede el límite permitido.\nMáximo: S/ " + montoMaximo,
                        "Límite Excedido", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int cuotas;
            try {
                cuotas = Integer.parseInt(txtMeses.getText().trim());
                if (cuotas <= 0) {
                    JOptionPane.showMessageDialog(this, "Las cuotas deben ser mayor a cero");
                    return;
                }
                if (cuotas > 36) {
                    JOptionPane.showMessageDialog(this, "El máximo es 36 meses");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Ingrese un número válido de cuotas");
                return;
            }
            BigDecimal cuotaMensual = pagoManager.calcularCuotaMensual(monto, cuotas);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Registrar préstamo?\n\n"
                    + "👤 " + item.getTexto() + "\n"
                    + "💰 Monto: S/ " + monto + "\n"
                    + "📅 Cuotas: " + cuotas + " meses\n"
                    + "📊 Cuota mensual: S/ " + cuotaMensual,
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                int resultado = pagoManager.registrarPrestamo(item.getId(), monto, cuotas);
                if (resultado > 0) {
                    JOptionPane.showMessageDialog(this,
                            "✅ Préstamo registrado exitosamente");
                    limpiarCampos();
                    cargarPrestamosTrabajador(item.getId());
                    tabbedPane.setSelectedIndex(1);
                } else {
                    JOptionPane.showMessageDialog(this, "❌ No se pudo registrar el préstamo");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

       private void pagarCuotaPrestamo() {
        int selectedRow = tblPrestamos.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un préstamo para pagar cuota");
            return;
        }

        try {
            int idPrestamo = (Integer) tblPrestamos.getValueAt(selectedRow, 0);
            BigDecimal cuotaMensual = new BigDecimal(tblPrestamos.getValueAt(selectedRow, 6).toString().replace("S/ ", ""));
            String estado = tblPrestamos.getValueAt(selectedRow, 7).toString();

            if ("Pagado".equalsIgnoreCase(estado)) {
                JOptionPane.showMessageDialog(this, "✅ Este préstamo ya está completamente pagado");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Registrar pago de cuota?\n\n"
                    + "ID Préstamo: " + idPrestamo + "\n"
                    + "Monto de la cuota: " + cuotaMensual,
                    "Confirmar Pago", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // 🔹 Aquí usamos PagoManager para registrar el pago
                pagoManager.registrarPagoCuota(idPrestamo);

                JOptionPane.showMessageDialog(this, "✅ Pago registrado exitosamente");

                // 🔹 Refrescar tabla según trabajador seleccionado
                ComboItem item = (ComboItem) cboTrabajadores.getSelectedItem();
                if (item != null && item.getId() != 0) {
                    cargarPrestamosTrabajador(item.getId());
                } else {
                    cargarTodosLosPrestamos();
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al registrar pago: " + e.getMessage());
        }
    }

    private void limpiarCampos() {
        txtMonto.setText("");
        txtMeses.setText("");
        lblCuotaMensual.setText("S/ 0.00");
        lblCuotaMensual.setForeground(Color.GRAY);
    }

    private void verificarPrestamosActivos(int idTrabajador) {
        try {
            boolean puedeSolicitar = pagoManager.puedeSolicitarPrestamo(idTrabajador);
            if (!puedeSolicitar) {
                JOptionPane.showMessageDialog(this,
                        "⚠ El trabajador ya tiene un préstamo activo",
                        "Préstamo Activo", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al verificar préstamos: " + e.getMessage());
        }
    }

    
    private void verDetallesPrestamo() {
    int selectedRow = tblPrestamos.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Seleccione un préstamo");
        return;
    }

    int idPrestamo = (Integer) tblPrestamos.getValueAt(selectedRow, 0);

    try {
        Prestamo prestamo = pagoManager.obtenerDetallePrestamo(idPrestamo);

        DetallePrestamoDialog dialog =
                new DetallePrestamoDialog( this, true, prestamo);
        dialog.setVisible(true);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Error al obtener detalles: " + e.getMessage());
    }
}

    // 🔹 Clase interna para manejar combo de trabajadores
    private class ComboItem {
        private int id;
        private String texto;

        public ComboItem(int id, String texto) {
            this.id = id;
            this.texto = texto;
        }

        public int getId() { return id; }

        public String getTexto() { return texto; }

        @Override
        public String toString() { return texto; }
    }
}