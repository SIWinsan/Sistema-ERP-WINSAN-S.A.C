package com.winsan.ui;

import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.Pago;
import com.winsan.model.Trabajador;
import com.winsan.service.PagoManager;
import com.winsan.util.LogHelper;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;

/**
 * Diálogo para el cálculo y registro de pagos mensuales a trabajadores
 */
public class PagosBetaGUI extends javax.swing.JDialog {
    private TrabajadorDAO trabajadorDAO;
    private PagoManager pagoManager;
    private Trabajador traba;
    // Colores para la interfaz
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color LIGHT_BG = new Color(250, 250, 250);
    private final Color PANEL_BG = new Color(245, 245, 245);
    
    // Variables de componentes
    private JComboBox<ComboItem> cboTrabajador;
    private JSpinner Smes;
    private JSpinner Saño;
    private JButton CalcularPago;
    private JButton btnCancelar;
    private JRadioButton rbVacaciones; // 🔘 Nuevo: para pago por vacaciones
    
    /**
     * Creates new form PagosBetaGUI
     */
    public PagosBetaGUI(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        initComponentsCustom();
    }
    
    private void initComponentsCustom() {
        trabajadorDAO = new TrabajadorDAO();
        pagoManager = new PagoManager();
        cargarTrabajadores();
        aplicarEstilos();
        
        // Configurar título y comportamiento
        setTitle("💰 Cálculo de Pagos");
        setResizable(false);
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

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("💰 Cálculo de Pagos");
        setResizable(false);
        setBackground(LIGHT_BG);

        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(LIGHT_BG);

        // Panel de datos del pago
        JPanel dataPanel = createStyledPanel("📋 Datos del Pago");
        dataPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Trabajador
        gbc.gridx = 0; gbc.gridy = 0;
        dataPanel.add(createStyledLabel("👤 Trabajador:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cboTrabajador = new JComboBox<>();
        cboTrabajador.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dataPanel.add(cboTrabajador, gbc);

        // Mes y Año
        gbc.gridx = 0; gbc.gridy = 1;
        dataPanel.add(createStyledLabel("📅 Período:"), gbc);
        gbc.gridx = 1;
        
        JPanel periodoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        periodoPanel.setOpaque(false);
        
        Smes = new JSpinner(new javax.swing.SpinnerNumberModel(1, 1, 12, 1));
        stylizeSpinner(Smes);
        periodoPanel.add(Smes);
        
        periodoPanel.add(createStyledLabel("de"));
        
        Saño = new JSpinner(new javax.swing.SpinnerNumberModel(2025, 2025, 2100, 1));
        stylizeSpinner(Saño);
        periodoPanel.add(Saño);
        
        dataPanel.add(periodoPanel, gbc);

        // 🔘 RadioButton para pago de vacaciones
        gbc.gridx = 1; gbc.gridy = 2;
        rbVacaciones = new JRadioButton("Pago por Vacaciones");
        rbVacaciones.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        rbVacaciones.setBackground(PANEL_BG);
        rbVacaciones.setForeground(PRIMARY_COLOR);
        dataPanel.add(rbVacaciones, gbc);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);
        
        CalcularPago = createPrimaryButton("💰 Calcular y Registrar Pago", "Calcular y registrar el pago mensual");
        btnCancelar = createSecondaryButton("❌ Cancelar", "Cerrar sin guardar");
        
        buttonPanel.add(CalcularPago);
        buttonPanel.add(btnCancelar);

        // Agregar componentes al panel principal
        mainPanel.add(dataPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Configurar diálogo
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(mainPanel, BorderLayout.CENTER);
        pack();

        // Configurar listeners
        setupEventListeners();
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
        CalcularPago.addActionListener(e -> CalcularPagoActionPerformed());
        btnCancelar.addActionListener(e -> this.dispose());
    }

    private void CalcularPagoActionPerformed() {
        LogHelper.log("🪟 PagosBetaGUI → Se presionó el botón de pago.");
        System.out.println("🪟 PagosBetaGUI → Se presionó el botón de pago.");

        try {
            ComboItem itemS = (ComboItem) cboTrabajador.getSelectedItem();
            if (itemS == null || itemS.getId() == 0) {
                JOptionPane.showMessageDialog(this, "⚠️ Seleccione un trabajador válido");
                return;
            }

            int mess = (Integer) Smes.getValue();
            int años = (Integer) Saño.getValue();
            int idTrabajadorPago = itemS.getId();

            // 🔘 Verificar si es pago de vacaciones o normal
            Pago pagoCalculado;
            if (rbVacaciones.isSelected()) {
                pagoCalculado = pagoManager.pagarVacaciones(idTrabajadorPago, mess, años);
            } else {
                pagoCalculado = pagoManager.registrarPagoReal(idTrabajadorPago, mess, años);
            }

            // Mostrar resumen
            String resumenTitulo = rbVacaciones.isSelected() ? 
                "💰 RESUMEN DE PAGO POR VACACIONES" : 
                "💰 RESUMEN DE PAGO";

            String resumen = String.format(
                "<html><div style='text-align: center;'>" +
                "<h3 style='color: #2980b9;'>%s</h3>" +
                "<p><b>👤 Trabajador:</b> %s</p>" +
                "<p><b>📅 Período:</b> %d/%d</p>" +
                "<hr>" +
                "<p style='text-align: left;'>" +
                "<b>Sueldo base:</b> S/ %.2f<br>" +
                "<b>Bonos / Adelantos otorgados:</b> S/ %.2f<br>" +
                "<b>CTS:</b> S/ %.2f<br>" +
                "<b>Gratificaciones:</b> S/ %.2f<br>" +
                "<b>Vacaciones:</b> S/ %.2f<br>" +
                "<b>Liquidación:</b> S/ %.2f<br>" +
                "<b>Adelantos pendientes:</b> S/ %.2f<br>" +
                "<b>Préstamos:</b> S/ %.2f<br>" +
                "</p>" +
                "<hr>" +
                "<h3 style='color: #27ae60;'>TOTAL NETO: S/ %.2f</h3>" +
                "<p>¿Desea registrar este pago?</p>" +
                "</div></html>",
                resumenTitulo,
                itemS.toString(), mess, años,
                pagoCalculado.getSueldoNeto(),
                pagoCalculado.getBonos(),
                pagoCalculado.getCts(),
                pagoCalculado.getGratificaciones(),
                pagoCalculado.getVacaciones(),
                pagoCalculado.getLiquidacion(),
                pagoCalculado.getAdelantos(),
                pagoCalculado.getPrestamos(),
                pagoCalculado.getMontoNetoPagar()
            );

            JLabel messageLabel = new JLabel(resumen);
            messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            
            int confirm = JOptionPane.showConfirmDialog(this, messageLabel, "✅ Confirmar Registro", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                int idPagoGenerado = pagoManager.registrarPago(pagoCalculado);
                
                if (idPagoGenerado != -1) {
                    String mensaje = String.format(
                        "<html><div style='text-align: center;'>" +
                        "<h3 style='color: #27ae60;'>✅ Pago registrado exitosamente</h3>" +
                        "<p><b>ID de pago:</b> %d</p>" +
                        "<p><b>Trabajador:</b> %s</p>" + 
                        "<p><b>Período:</b> %d/%d</p>" +
                        "<p><b>Total:</b> S/ %.2f</p>" +
                        "</div></html>",
                        idPagoGenerado, itemS.toString(), mess, años, pagoCalculado.getMontoNetoPagar()
                    );
                    
                    JLabel successLabel = new JLabel(mensaje);
                    successLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    
                    JOptionPane.showMessageDialog(this, successLabel, "✅ Éxito", JOptionPane.INFORMATION_MESSAGE);
                    limpiarCampos();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "❌ Error al guardar en base de datos", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "❌ Error al calcular el pago: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void limpiarCampos() {
        cboTrabajador.setSelectedIndex(0);
        Smes.setValue(1);
        Saño.setValue(2025);
        rbVacaciones.setSelected(false); // 🔘 Limpia selección
    }
    
    private void cargarTrabajadores() {
        try {
            cboTrabajador.removeAllItems();
            cboTrabajador.addItem(new ComboItem(0, "👥 Seleccione un trabajador"));
            
            List<Trabajador> trabajadores = trabajadorDAO.obtenerActivos();
            
            for (Trabajador trabajador : trabajadores) {
                cboTrabajador.addItem(new ComboItem(
                    trabajador.getIdTrabajador(),
                    trabajador.getDni() + " - " + trabajador.getNombres() + " " + trabajador.getApellidos()
                ));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error al cargar trabajadores: " + e.getMessage());
        }
    }
    
    private static class ComboItem {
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
