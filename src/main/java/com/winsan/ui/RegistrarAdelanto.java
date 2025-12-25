package com.winsan.ui;

import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.Trabajador;
import com.winsan.service.PagoManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;

/**
 * Diálogo para el registro de adelantos a trabajadores
 */
public class RegistrarAdelanto extends javax.swing.JDialog {

    private TrabajadorDAO trabajadorDAO;
    private PagoManager pagoManager;

    // Colores para la interfaz
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color LIGHT_BG = new Color(250, 250, 250);
    private final Color PANEL_BG = new Color(245, 245, 245);

    // Variables de componentes
    private JComboBox<ComboItem> cboTrabajador;
    private JTextField txtMonto;
    private JSpinner smes;
    private JSpinner saño;
    private JButton btnProcesar;
    private JButton btnCancelar;

    /**
     * Creates new form RegistrarAdelanto
     */
    public RegistrarAdelanto(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        initComponentsCustom();
    }

    private void initComponentsCustom() {
        trabajadorDAO = new TrabajadorDAO();
        pagoManager = new PagoManager();
        cargarTrabajadores();
        aplicarEstilos();

        // Configurar valores por defecto (próximo mes)
        LocalDate nextMonth = LocalDate.now().plusMonths(1);
        smes.setValue(nextMonth.getMonthValue());
        saño.setValue(nextMonth.getYear());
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
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("💰 Registro de Adelanto");
        setResizable(false);
        setBackground(LIGHT_BG);

        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(LIGHT_BG);

        // Panel de datos del adelanto
        JPanel dataPanel = createStyledPanel("📋 Datos del Adelanto");
        dataPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Trabajador
        gbc.gridx = 0;
        gbc.gridy = 0;
        dataPanel.add(createStyledLabel("👤 Trabajador:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        cboTrabajador = new JComboBox<>();
        cboTrabajador.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dataPanel.add(cboTrabajador, gbc);

        // Monto
        gbc.gridx = 0;
        gbc.gridy = 1;
        dataPanel.add(createStyledLabel("💰 Monto:"), gbc);
        gbc.gridx = 1;
        txtMonto = createStyledTextField("Monto del adelanto");
        dataPanel.add(txtMonto, gbc);

        // Período de descuento
        gbc.gridx = 0;
        gbc.gridy = 2;
        dataPanel.add(createStyledLabel("📅 Mes de descuento:"), gbc);
        gbc.gridx = 1;

        JPanel periodoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        periodoPanel.setOpaque(false);

        smes = new JSpinner(new javax.swing.SpinnerNumberModel(1, 1, 12, 1));
        stylizeSpinner(smes);
        periodoPanel.add(smes);

        periodoPanel.add(createStyledLabel("de"));

        saño = new JSpinner(new javax.swing.SpinnerNumberModel(2024, 2024, 2100, 1));
        stylizeSpinner(saño);
        periodoPanel.add(saño);

        dataPanel.add(periodoPanel, gbc);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);

        btnProcesar = createPrimaryButton("💳 Registrar Adelanto", "Registrar el adelanto");
        btnCancelar = createSecondaryButton("❌ Cancelar", "Cerrar sin guardar");

        buttonPanel.add(btnProcesar);
        buttonPanel.add(btnCancelar);

        // Agregar componentes al panel principal
        mainPanel.add(dataPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Configurar diálogo
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(mainPanel, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null); // ← AQUÍ SE AGREGA ESTA LÍNEA
        // Configurar listeners
        setupEventListeners();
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

    private JButton createPrimaryButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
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
                BorderFactory.createEmptyBorder(12, 25, 12, 25)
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

    private void stylizeSpinner(JSpinner spinner) {
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor) editor).getTextField().setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(200, 200, 200)),
                            BorderFactory.createEmptyBorder(5, 8, 5, 8)
                    )
            );
        }
    }

    private void setupEventListeners() {
        btnProcesar.addActionListener(e -> btnProcesarActionPerformed());
        btnCancelar.addActionListener(e -> this.dispose());
    }

    private void btnProcesarActionPerformed() {
        try {
            // Validar selección de trabajador
            ComboItem item = (ComboItem) cboTrabajador.getSelectedItem();
            if (item == null || item.getId() == 0) {
                JOptionPane.showMessageDialog(this, "⚠️ Seleccione un trabajador válido");
                return;
            }

            // Validar monto
            BigDecimal monto;
            try {
                monto = new BigDecimal(txtMonto.getText().trim());
                if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                    JOptionPane.showMessageDialog(this, "❌ El monto debe ser mayor a cero");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "❌ Ingrese un monto válido");
                return;
            }

            // Obtener mes y año
            int mes = (Integer) smes.getValue();
            int año = (Integer) saño.getValue();

            // Validar fecha
            LocalDate fechaSeleccionada = LocalDate.of(año, mes, 1);
            LocalDate primerDiaMesActual = LocalDate.now().withDayOfMonth(1);

            if (fechaSeleccionada.isBefore(primerDiaMesActual)) {
                JOptionPane.showMessageDialog(this,
                        "❌ No se puede seleccionar un mes pasado",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (fechaSeleccionada.isEqual(primerDiaMesActual)) {
                JOptionPane.showMessageDialog(this,
                        "❌ No se puede seleccionar el mes actual\nSeleccione un mes futuro",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Formatear período
            String periodoDescuento = String.format("%02d/%d", mes, año);

            // Confirmar registro
            String mensajeConfirmacion = String.format(
                    "<html><div style='text-align: center;'>"
                    + "<h3 style='color: #2980b9;'>💰 Confirmar Adelanto</h3>"
                    + "<p><b>👤 Trabajador:</b> %s</p>"
                    + "<p><b>💰 Monto:</b> S/ %.2f</p>"
                    + "<p><b>📅 Se descontará en:</b> %s</p>"
                    + "<p>¿Desea registrar este adelanto?</p>"
                    + "</div></html>",
                    item.getTexto(), monto, periodoDescuento
            );

            JLabel confirmLabel = new JLabel(mensajeConfirmacion);
            confirmLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            int confirm = JOptionPane.showConfirmDialog(this, confirmLabel, "✅ Confirmar Adelanto", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                int resultado = pagoManager.registrarAdelanto(item.getId(), monto, periodoDescuento);
                if (resultado > 0) {
                    String mensajeExito = String.format(
                            "<html><div style='text-align: center;'>"
                            + "<h3 style='color: #27ae60;'>✅ Adelanto registrado exitosamente</h3>"
                            + "<p><b>👤 Trabajador:</b> %s</p>"
                            + "<p><b>💰 Monto:</b> S/ %.2f</p>"
                            + "<p><b>📅 Se descontará en:</b> %s</p>"
                            + "</div></html>",
                            item.getTexto(), monto, periodoDescuento
                    );

                    JLabel successLabel = new JLabel(mensajeExito);
                    successLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

                    JOptionPane.showMessageDialog(this, successLabel, "✅ Éxito", JOptionPane.INFORMATION_MESSAGE);
                    limpiarCampos();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "❌ Error al registrar el adelanto",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "❌ Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarCampos() {
        cboTrabajador.setSelectedIndex(0);
        txtMonto.setText("");

        // Restablecer al próximo mes
        LocalDate nextMonth = LocalDate.now().plusMonths(1);
        smes.setValue(nextMonth.getMonthValue());
        saño.setValue(nextMonth.getYear());
    }

    private void cargarTrabajadores() {
        try {
            List<Trabajador> trabajadores = trabajadorDAO.obtenerTodos();
            cboTrabajador.removeAllItems();
            cboTrabajador.addItem(new ComboItem(0, "👥 Seleccione trabajador"));

            for (Trabajador trabajador : trabajadores) {
                cboTrabajador.addItem(new ComboItem(
                        trabajador.getIdTrabajador(),
                        trabajador.getNombres() + " " + trabajador.getApellidos()
                ));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error al cargar trabajadores: " + e.getMessage());
        }
    }

    // Clase interna para el ComboItem
    public static class ComboItem {

        private int id;
        private String texto;

        public ComboItem(int id, String texto) {
            this.id = id;
            this.texto = texto;
        }

        public int getId() {
            return id;
        }

        public String getTexto() {
            return texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }
}
