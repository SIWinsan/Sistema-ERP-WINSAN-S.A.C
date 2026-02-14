package com.winsan.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.winsan.dao.BackupDaoGenerator;
import com.winsan.util.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainFrame extends JFrame {

    private JMenuBar menuBar;
    private JPanel toolBarPanel;
    private JPanel toolBarContainer;
    private JDesktopPane desktopPane;
    private JLabel statusLabel;
    private JLabel horaLabel;
    private JLabel welcomeLabel;
    private boolean isDarkTheme = false;

    private JButton[] quickButtons = new JButton[17];
    private String[] buttonLabels = {
        "Trabajadores", "Gestión EPP", "Asignación EPP", "Registro Asistencia", "Consulta Asistencia",
        "Cálculo Pagos", "Adelantos", "Préstamos", "Alimentación", "EMO",
        "Seguros", "Reporte Inventario", "Reporte Asistencia", "Reporte Pagos","Procesos Legales","Cotizaciones", "Cambiar Tema"
    };

    private final Color[] buttonColorsLight = new Color[]{
        new Color(255, 179, 186), new Color(255, 223, 186), new Color(255, 255, 186),
        new Color(186, 255, 201), new Color(186, 225, 255), new Color(255, 186, 255),
        new Color(255, 204, 204), new Color(204, 255, 229), new Color(204, 229, 255),
        new Color(255, 255, 204), new Color(204, 255, 255), new Color(255, 204, 229),
        new Color(229, 204, 255), new Color(204, 255, 204), new Color(255, 229, 204),
        new Color(255, 229, 204), new Color(220, 200, 255)
    };

    private final Color[] buttonColorsDark = new Color[]{
        new Color(139, 69, 69), new Color(160, 82, 45), new Color(184, 134, 11),
        new Color(46, 139, 87), new Color(70, 130, 180), new Color(138, 43, 226),
        new Color(165, 42, 42), new Color(0, 100, 0), new Color(25, 25, 112),
        new Color(189, 183, 107), new Color(0, 139, 139), new Color(199, 21, 133),
        new Color(123, 104, 238), new Color(0, 128, 0), new Color(210, 105, 30),
        new Color(210, 105, 30), new Color(148, 0, 211)
    };

    private final Color backgroundLight = new Color(240, 240, 240);
    private final Color backgroundDark = new Color(45, 45, 45);

    private final Color toolBarBackgroundLight = new Color(230, 240, 250);
    private final Color toolBarBackgroundDark = new Color(60, 63, 65);

    private final Color welcomeBackgroundLight = new Color(70, 130, 180);
    private final Color welcomeBackgroundDark = new Color(30, 144, 255);

    private final Color welcomeForegroundLight = Color.WHITE;
    private final Color welcomeForegroundDark = Color.WHITE;

    private final Color buttonForegroundLight = Color.DARK_GRAY;
    private final Color buttonForegroundDark = Color.LIGHT_GRAY;

    private final Color statusForegroundLight = new Color(0, 128, 0);
    private final Color statusForegroundDark = new Color(144, 238, 144);

    private JButton btnProveedorForm;
    private JButton btnEvaluacionProveedorForm;

    public MainFrame() {
        initializeComponents();
        setupLayout();
        setupMenuBar();
        setupStatusBar();
        setupHoraTimer();

        setTitle("Sistema de Gestión WINSAN S.A.C.");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

       addWindowListener(new java.awt.event.WindowAdapter() {
    @Override
    public void windowClosing(java.awt.event.WindowEvent e) {
        System.out.println("El usuario presionó la X para cerrar.");
        int confirm = JOptionPane.showConfirmDialog(
                MainFrame.this,
                "¿Está seguro de que desea salir?",
                "Confirmar salida",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
             BackupDaoGenerator bdg = new BackupDaoGenerator();
            bdg.generarBackup();
            System.exit(0);
           
        }
    }
});

desktopPane = new JDesktopPane();
desktopPane.setBackground(backgroundLight);
        
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        checkDatabaseConnection();
    }

    private void initializeComponents() {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        desktopPane = new JDesktopPane();
        desktopPane.setBackground(backgroundLight);

        statusLabel = new JLabel("Sistema iniciado correctamente");
        statusLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        statusLabel.setForeground(statusForegroundLight);

        horaLabel = new JLabel();
        horaLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        horaLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        horaLabel.setForeground(Color.BLACK);

        welcomeLabel = new JLabel("¡Bienvenido al Sistema de Gestión WINSAN S.A.C.!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        welcomeLabel.setOpaque(true);
        welcomeLabel.setBackground(welcomeBackgroundLight);
        welcomeLabel.setForeground(welcomeForegroundLight);
        welcomeLabel.setBorder(new EmptyBorder(20, 10, 20, 10));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(welcomeLabel, BorderLayout.NORTH);
        topPanel.add(createToolBarContainer(), BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);
        add(desktopPane, BorderLayout.CENTER);
    }

    private JPanel createToolBarContainer() {
        toolBarPanel = new JPanel(new GridBagLayout());
        toolBarPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        toolBarPanel.setBackground(toolBarBackgroundLight);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        int btnIndex = 0;
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                if (btnIndex >= quickButtons.length) {
                    break;
                }

                JButton btn = new JButton(buttonLabels[btnIndex]);
                btn.setFocusPainted(false);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 24));
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                btn.setToolTipText(buttonLabels[btnIndex]);
                btn.setBackground(buttonColorsLight[btnIndex]);
                btn.setForeground(buttonForegroundLight);
                btn.setBorder(new LineBorder(buttonColorsLight[btnIndex].darker(), 3));
                btn.setPreferredSize(new Dimension(260, 140));

                final int index = btnIndex;
                btn.addActionListener(e -> {
                    try {
                        handleQuickButtonAction(index);
                    } catch (SQLException ex) {
                        Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, ex);
                    }
                });

                quickButtons[btnIndex] = btn;

                gbc.gridx = col;
                gbc.gridy = row;
                gbc.gridwidth = 1;
                gbc.anchor = GridBagConstraints.CENTER;
                toolBarPanel.add(btn, gbc);

                btnIndex++;
            }
        }

        btnProveedorForm = new JButton("Gestión de Proveedores");
        btnProveedorForm.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnProveedorForm.setBackground(new Color(41, 128, 185));
        btnProveedorForm.setForeground(Color.WHITE);
        btnProveedorForm.setFocusPainted(false);
        btnProveedorForm.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnProveedorForm.setPreferredSize(new Dimension(400, 100));

        btnEvaluacionProveedorForm = new JButton("Evaluación de Proveedores");
        btnEvaluacionProveedorForm.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnEvaluacionProveedorForm.setBackground(new Color(46, 204, 113));
        btnEvaluacionProveedorForm.setForeground(Color.WHITE);
        btnEvaluacionProveedorForm.setFocusPainted(false);
        btnEvaluacionProveedorForm.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEvaluacionProveedorForm.setPreferredSize(new Dimension(400, 100));

        gbc.gridy = 4;
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        gbc.gridx = 1;
        toolBarPanel.add(btnProveedorForm, gbc);

        gbc.gridx = 3;
        toolBarPanel.add(btnEvaluacionProveedorForm, gbc);

        JPanel emptyLeft = new JPanel();
        emptyLeft.setOpaque(false);
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        toolBarPanel.add(emptyLeft, gbc);

        JPanel emptyRight = new JPanel();
        emptyRight.setOpaque(false);
        gbc.gridx = 4;
        toolBarPanel.add(emptyRight, gbc);

        agregarListenersBotonesExtras();

        toolBarContainer = new JPanel(new BorderLayout());
        toolBarContainer.setOpaque(false);
        toolBarContainer.add(toolBarPanel, BorderLayout.CENTER);

        return toolBarContainer;
    }

    private void setupMenuBar() {
        menuBar = new JMenuBar();

        JMenu archivoMenu = new JMenu("Archivo");
        archivoMenu.setMnemonic('A');
        JMenuItem salirItem = new JMenuItem("Salir");
        salirItem.setMnemonic('S');
        salirItem.addActionListener(e -> System.exit(0));
        archivoMenu.add(salirItem);

        JMenu trabajadoresMenu = new JMenu("Trabajadores");
        trabajadoresMenu.setMnemonic('T');
        JMenuItem gestionTrabajadoresItem = new JMenuItem("Gestión de Trabajadores");
        gestionTrabajadoresItem.addActionListener(e -> abrirGestionTrabajadores());
        trabajadoresMenu.add(gestionTrabajadoresItem);

        JMenu inventarioMenu = new JMenu("Inventario EPP");
        inventarioMenu.setMnemonic('I');
        JMenuItem gestionEPPItem = new JMenuItem("Gestión de EPP");
        gestionEPPItem.addActionListener(e -> abrirGestionEPP());
        inventarioMenu.add(gestionEPPItem);
        JMenuItem asignacionEPPItem = new JMenuItem("Asignación de EPP");
        asignacionEPPItem.addActionListener(e -> abrirAsignacionEPP());
        inventarioMenu.add(asignacionEPPItem);

        JMenu asistenciaMenu = new JMenu("Asistencia");
        asistenciaMenu.setMnemonic('S');
        JMenuItem registroAsistenciaItem = new JMenuItem("Registro de Asistencia");
        registroAsistenciaItem.addActionListener(e -> abrirRegistroAsistencia());
        asistenciaMenu.add(registroAsistenciaItem);
        JMenuItem consultaAsistenciaItem = new JMenuItem("Consulta de Asistencia");
        consultaAsistenciaItem.addActionListener(e -> abrirConsultaAsistencia());
        asistenciaMenu.add(consultaAsistenciaItem);

        JMenu pagosMenu = new JMenu("Pagos");
        pagosMenu.setMnemonic('P');
        JMenuItem calculoPagosItem = new JMenuItem("Cálculo de Pagos");
        calculoPagosItem.addActionListener(e -> abrirCalculoPagos());
        pagosMenu.add(calculoPagosItem);
        JMenuItem adelantosItem = new JMenuItem("Adelantos");
        adelantosItem.addActionListener(e -> abrirAdelantos());
        pagosMenu.add(adelantosItem);
        JMenuItem prestamosItem = new JMenuItem("Préstamos");
        prestamosItem.addActionListener(e -> abrirPrestamos());
        pagosMenu.add(prestamosItem);

        JMenu alimentacionMenu = new JMenu("Alimentación");
        alimentacionMenu.setMnemonic('L');
        JMenuItem registroAlimentacionItem = new JMenuItem("Registro de Alimentación");
        registroAlimentacionItem.addActionListener(e -> abrirRegistroAlimentacion());
        alimentacionMenu.add(registroAlimentacionItem);

        JMenu saludMenu = new JMenu("Salud y Seguridad");
        JMenuItem cotizacionesItem = new JMenuItem("Cotizaciones");
cotizacionesItem.addActionListener(e -> abrirCotizaciones());
saludMenu.add(cotizacionesItem);

        saludMenu.setMnemonic('U');
        JMenuItem emoItem = new JMenuItem("Exámenes Médicos (EMO)");
        emoItem.addActionListener(e -> abrirEMO());
        saludMenu.add(emoItem);
        JMenuItem procesosLegalesItem = new JMenuItem("Procesos Legales");
procesosLegalesItem.addActionListener(e -> abrirDefense());
saludMenu.add(procesosLegalesItem);
        JMenuItem segurosItem = new JMenuItem("Seguros");
        segurosItem.addActionListener(e -> {
            try {
                abrirSeguros();
            } catch (SQLException ex) {
                Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, ex);
            }
        });
        saludMenu.add(segurosItem);

        JMenu reportesMenu = new JMenu("Reportes");
        reportesMenu.setMnemonic('R');
        JMenuItem reporteInventarioItem = new JMenuItem("Reporte de Inventario");
        reporteInventarioItem.addActionListener(e -> abrirReporteInventario());
        reportesMenu.add(reporteInventarioItem);
        JMenuItem reporteAsistenciaItem = new JMenuItem("Reporte de Asistencia");
        reporteAsistenciaItem.addActionListener(e -> abrirReporteAsistencia());
        reportesMenu.add(reporteAsistenciaItem);
        JMenuItem reportePagosItem = new JMenuItem("Reporte de Pagos");
        reportePagosItem.addActionListener(e -> abrirReportePagos());
        reportesMenu.add(reportePagosItem);

        JMenu configuracionMenu = new JMenu("Configuración");
        configuracionMenu.setMnemonic('C');
        JMenuItem temaItem = new JMenuItem("Cambiar Tema");
        temaItem.addActionListener(e -> cambiarTema());
        configuracionMenu.add(temaItem);

        JMenu ayudaMenu = new JMenu("Ayuda");
        ayudaMenu.setMnemonic('Y');
        JMenuItem acercaDeItem = new JMenuItem("Acerca de");
        acercaDeItem.addActionListener(e -> mostrarAcercaDe());
        ayudaMenu.add(acercaDeItem);

        menuBar.add(archivoMenu);
        menuBar.add(trabajadoresMenu);
        menuBar.add(inventarioMenu);
        menuBar.add(asistenciaMenu);
        menuBar.add(pagosMenu);
        menuBar.add(alimentacionMenu);
        menuBar.add(saludMenu);
        menuBar.add(reportesMenu);
        menuBar.add(configuracionMenu);
        menuBar.add(ayudaMenu);

        setJMenuBar(menuBar);
    }

    private void setupStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createLoweredBevelBorder());
        statusPanel.setPreferredSize(new Dimension(getWidth(), 30));
        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(horaLabel, BorderLayout.EAST);
        add(statusPanel, BorderLayout.SOUTH);
    }

    private void setupHoraTimer() {
        Timer timer = new Timer(1000, e -> {
            LocalDateTime now = LocalDateTime.now();
            String horaStr = now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            horaLabel.setText(horaStr);
        });
        timer.setInitialDelay(0);
        timer.start();
    }

    private void checkDatabaseConnection() {
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        if (dbConnection.testConnection()) {
            statusLabel.setText("Conectado a la base de datos");
            statusLabel.setForeground(isDarkTheme ? statusForegroundDark : statusForegroundLight);
        } else {
            statusLabel.setText("Error de conexión a la base de datos");
            statusLabel.setForeground(Color.RED);
            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar a la base de datos.\n"
                    + "Verifique la configuración en database.properties",
                    "Error de Conexión",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cambiarTema() {
        JOptionPane.showMessageDialog(this, "Modo oscuro en desarrollo por CocoNan Labs");
    }

    private void mostrarAcercaDe() {
        String mensaje = "Sistema de Gestión WINSAN S.A.C.\n\n"
                + "Versión: 1.0\n"
                + "Modo oscuro en desarrollo\n"
                + "Desarrollado para: Soluciones Industriales WINSAN S.A.C.\n"
                + "Año: 2025\n\n"
                + "Sistema integral para la gestión de:\n"
                + "• Inventario de EPP\n"
                + "• Asistencia y horas trabajadas\n"
                + "• Pagos y remuneraciones\n"
                + "• Alimentación\n"
                + "• Salud y seguridad\n"
                + "• Reportes\n"
                + "Todos los derechos reservados. Creado por CocoNan Labs";

        JOptionPane.showMessageDialog(this, mensaje, "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleQuickButtonAction(int index) throws SQLException {
        switch (index) {
            case 0:
                abrirGestionTrabajadores();
                break;
            case 1:
                abrirGestionEPP();
                break;
            case 2:
                abrirAsignacionEPP();
                break;
            case 3:
                abrirRegistroAsistencia();
                break;
            case 4:
                abrirConsultaAsistencia();
                break;
            case 5:
                abrirCalculoPagos();
                break;
            case 6:
                abrirAdelantos();
                break;
            case 7:
                abrirPrestamos();
                break;
            case 8:
                abrirRegistroAlimentacion();
                break;
            case 9:
                abrirEMO();
                break;
            case 10:
                abrirSeguros();
                break;
            case 11:
                abrirReporteInventario();
                break;
            case 12:
                abrirReporteAsistencia();
                break;
            case 13:
                abrirReportePagos();
                break;
       case 14:
    abrirDefense();
    break;
       case 15:
           abrirCotizaciones();
           break;
case 16:
    cambiarTema();
    break;
    
            default:
                break;
        }
    }

    private void abrirGestionTrabajadores() {
        TrabajadorForm trabajadorForm = new TrabajadorForm();
        trabajadorForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        trabajadorForm.setVisible(true);
    }

    private void abrirGestionEPP() {
        try {
            GestionEPPForm gestionForm = new GestionEPPForm();
            gestionForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            gestionForm.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error al abrir Gestión de EPP: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void abrirAsignacionEPP() {
        try {
            AsignacionEPPForm asignacionForm = new AsignacionEPPForm();
            asignacionForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            asignacionForm.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error al abrir Asignación de EPP: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void abrirRegistroAsistencia() {
        AsistenciaForm asistenciaForm = new AsistenciaForm();
        asistenciaForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        asistenciaForm.setVisible(true);
    }

    private void abrirConsultaAsistencia() {
        ConsultaAsistencia consultaForm = new ConsultaAsistencia();
        consultaForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        consultaForm.setLocationRelativeTo(this);
        consultaForm.setVisible(true);
    }

    private void abrirCalculoPagos() {
        PagosBetaGUI dialog = new PagosBetaGUI(this, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);
    }

    private void abrirAdelantos() {
        RegistrarAdelanto dialog = new RegistrarAdelanto(this, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);
    }

    private void abrirPrestamos() {
        CalculoPrestamo dialog = new CalculoPrestamo(this, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);
    }

    private void abrirRegistroAlimentacion() {
        RegistrarAlimentacion registroAlimentacion = new RegistrarAlimentacion();
        registroAlimentacion.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        registroAlimentacion.setVisible(true);
        registroAlimentacion.setLocationRelativeTo(this);
    }

    private void abrirEMO() {
        SwingUtilities.invokeLater(() -> {
            EMOForm emoForm = new EMOForm();
            emoForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            emoForm.setLocationRelativeTo(this);
            emoForm.setVisible(true);
        });
    }

    private void abrirSeguros() throws SQLException {
        SegurosForm segurosForm = new SegurosForm();
        segurosForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        segurosForm.setVisible(true);
    }

    private void abrirReporteInventario() {
        SwingUtilities.invokeLater(() -> {
            ReporteForm reporteForm = new ReporteForm("Inventario General de EPP");
            reporteForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            reporteForm.setVisible(true);
        });
    }

    private void abrirReporteAsistencia() {
        SwingUtilities.invokeLater(() -> {
            ReporteForm reporteForm = new ReporteForm("Asistencia por Período");
            reporteForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            reporteForm.setVisible(true);
        });
    }

    private void abrirReportePagos() {
        SwingUtilities.invokeLater(() -> {
            ReporteForm reporteForm = new ReporteForm("Pagos por Período");
            reporteForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            reporteForm.setVisible(true);
        });
    }

    private void abrirProveedorForm() {
        SwingUtilities.invokeLater(() -> {
            ProveedorForm proveedorForm = new ProveedorForm();
            proveedorForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            proveedorForm.setVisible(true);
        });
    }

    private void abrirEvaluacionProveedorForm() {
        SwingUtilities.invokeLater(() -> {
            EvaluacionProveedorForm evaluacionForm = new EvaluacionProveedorForm();
            evaluacionForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            evaluacionForm.setVisible(true);
        });
    }

    private void agregarListenersBotonesExtras() {
        btnProveedorForm.addActionListener(e -> abrirProveedorForm());
        btnEvaluacionProveedorForm.addActionListener(e -> abrirEvaluacionProveedorForm());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
    
    private void abrirDefense() {
    SwingUtilities.invokeLater(() -> {
        DefenseForm defenseForm = new DefenseForm();
        defenseForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        defenseForm.setLocationRelativeTo(this);
        defenseForm.setVisible(true);
    });
}
    
    private void abrirCotizaciones() {
    SwingUtilities.invokeLater(() -> {
        CotizacionesForm cotizacionesForm = new CotizacionesForm();
        cotizacionesForm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        cotizacionesForm.setLocationRelativeTo(this);
        cotizacionesForm.setVisible(true);
    });
}

}
    
