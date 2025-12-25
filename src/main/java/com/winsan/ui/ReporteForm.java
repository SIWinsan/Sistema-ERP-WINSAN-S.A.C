package com.winsan.ui;

import com.winsan.service.ReporteManager;
import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.Trabajador;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Formulario para la configuración y generación de reportes. Permite
 * seleccionar tipo de reporte, parámetros y formato de exportación.
 */
public class ReporteForm extends JFrame {

    private ReporteManager reporteManager;
    private TrabajadorDAO trabajadorDAO;

    private JComboBox<String> cboTipoReporte;
    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JTextField txtPeriodo;
    private JComboBox<ComboItem> cboTrabajador;
    private JComboBox<String> cboFormato;
    private JTextField txtRutaArchivo;
    private JButton btnSeleccionarRuta;
    private JButton btnGenerar;
    private JProgressBar progressBar;
    private JTextArea txtResultado;

    // Paneles para diferentes parámetros
    private JPanel panelFechas;
    private JPanel panelPeriodo;
    private JPanel panelTrabajador;

    private JPanel panelParametros; // Para cambiar panel dinámico

    public ReporteForm() {
        super("Generación de Reportes");
        this.reporteManager = new ReporteManager();
        this.trabajadorDAO = new TrabajadorDAO();

        initializeComponents();
        setupLayout();
        setupEventListeners();
        cargarTrabajadores();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximizar ventana
        setMinimumSize(new Dimension(800, 600)); // Tamaño mínimo para buena usabilidad
        setLocationRelativeTo(null); // Centrar en pantalla
    }

    /**
     * Constructor que recibe el tipo de reporte inicial para seleccionar y
     * configurar el formulario.
     *
     * @param tipoReporteInicial texto exacto del tipo de reporte a seleccionar.
     */
    public ReporteForm(String tipoReporteInicial) {
        this(); // llama al constructor sin parámetros para inicializar todo
        System.out.println("ReporteForm creado con tipoReporteInicial: " + tipoReporteInicial);
        if (tipoReporteInicial != null && !tipoReporteInicial.isEmpty()) {
            cboTipoReporte.setSelectedItem(tipoReporteInicial);
            configurarParametros();

            // Forzar refresco UI para mostrar el panel correcto
            SwingUtilities.invokeLater(() -> {
                this.repaint();
                this.revalidate();
            });
        }
    }

    private void initializeComponents() {
        // Fuente y colores
        Font labelFont = new Font(Font.SANS_SERIF, Font.BOLD, 14);
        Color bgColor = new Color(245, 245, 245);
        Color panelColor = new Color(230, 240, 255);
        Color btnColor = new Color(70, 130, 180);
        Color btnTextColor = Color.WHITE;

        getContentPane().setBackground(bgColor);

        // Tipo de reporte
        cboTipoReporte = new JComboBox<>(new String[]{
            "Inventario General de EPP",
            "Asistencia por Período",
            "Pagos por Período",
            "EPP por Trabajador",
            "Stock Bajo de EPP"
        });
        cboTipoReporte.setFont(labelFont);

        // Campos de fecha
        txtFechaInicio = new JTextField(10);
        txtFechaInicio.setToolTipText("Formato: dd/MM/yyyy");
        txtFechaFin = new JTextField(10);
        txtFechaFin.setToolTipText("Formato: dd/MM/yyyy");

        // Campo de período
        txtPeriodo = new JTextField(15);
        txtPeriodo.setToolTipText("Ejemplo: 01/2025, 12/2024");

        // Combo de trabajadores
        cboTrabajador = new JComboBox<>();

        // Formato de exportación
        cboFormato = new JComboBox<>(new String[]{"Excel (.xlsx)", "PDF (.pdf)"});
        cboFormato.setFont(labelFont);

        // Ruta de archivo
        txtRutaArchivo = new JTextField(30);
        txtRutaArchivo.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        btnSeleccionarRuta = new JButton("Seleccionar...");
        btnSeleccionarRuta.setBackground(btnColor);
        btnSeleccionarRuta.setForeground(btnTextColor);
        btnSeleccionarRuta.setFocusPainted(false);

        // Botón generar
        btnGenerar = new JButton("Generar Reporte");
        btnGenerar.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        btnGenerar.setBackground(btnColor);
        btnGenerar.setForeground(btnTextColor);
        btnGenerar.setFocusPainted(false);

        // Barra de progreso
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);

        // Área de resultado
        txtResultado = new JTextArea(8, 50);
        txtResultado.setEditable(false);
        txtResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtResultado.setBackground(Color.WHITE);
        txtResultado.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // Paneles para parámetros específicos
        panelFechas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelFechas.setBackground(panelColor);
        panelFechas.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panelFechas.add(new JLabel("Fecha Inicio:"));
        panelFechas.add(txtFechaInicio);
        panelFechas.add(new JLabel("Fecha Fin:"));
        panelFechas.add(txtFechaFin);

        panelPeriodo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelPeriodo.setBackground(panelColor);
        panelPeriodo.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panelPeriodo.add(new JLabel("Período (MM/YYYY):"));
        panelPeriodo.add(txtPeriodo);

        panelTrabajador = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelTrabajador.setBackground(panelColor);
        panelTrabajador.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panelTrabajador.add(new JLabel("Trabajador:"));
        panelTrabajador.add(cboTrabajador);

        // Establecer fechas por defecto
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        txtFechaInicio.setText(inicioMes.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        txtFechaFin.setText(hoy.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        txtPeriodo.setText(hoy.format(DateTimeFormatter.ofPattern("MM/yyyy")));
    }

    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        JPanel panelConfiguracion = new JPanel(new GridBagLayout());
        panelConfiguracion.setBackground(new Color(220, 230, 255));
        panelConfiguracion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Configuración del Reporte"),
                new EmptyBorder(10, 10, 10, 10)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Tipo de reporte
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelConfiguracion.add(new JLabel("Tipo de Reporte:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelConfiguracion.add(cboTipoReporte, gbc);

        // Panel de parámetros dinámicos
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelParametros = new JPanel(new CardLayout());
        panelParametros.setBorder(BorderFactory.createTitledBorder("Parámetros"));
        panelParametros.setBackground(new Color(230, 240, 255));
        panelParametros.add(panelFechas, "fechas");
        panelParametros.add(panelPeriodo, "periodo");
        panelParametros.add(panelTrabajador, "trabajador");
        panelParametros.add(new JPanel(), "ninguno"); // Panel vacío
        panelConfiguracion.add(panelParametros, gbc);

        // Formato
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        panelConfiguracion.add(new JLabel("Formato:"), gbc);
        gbc.gridx = 1;
        panelConfiguracion.add(cboFormato, gbc);

        // Ruta de archivo
        gbc.gridx = 0;
        gbc.gridy = 3;
        panelConfiguracion.add(new JLabel("Guardar en:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelConfiguracion.add(txtRutaArchivo, gbc);
        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        panelConfiguracion.add(btnSeleccionarRuta, gbc);

        // Botón generar
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        panelConfiguracion.add(btnGenerar, gbc);

        // Barra de progreso
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelConfiguracion.add(progressBar, gbc);

        // Panel de resultado
        JPanel panelResultado = new JPanel(new BorderLayout());
        panelResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));
        panelResultado.setBackground(new Color(245, 245, 245));
        panelResultado.add(new JScrollPane(txtResultado), BorderLayout.CENTER);

        add(panelConfiguracion, BorderLayout.NORTH);
        add(panelResultado, BorderLayout.CENTER);

        // Configurar parámetros iniciales
        configurarParametros();
    }

    private void setupEventListeners() {
        cboTipoReporte.addActionListener(e -> configurarParametros());

        btnSeleccionarRuta.addActionListener(e -> seleccionarRutaArchivo());

        btnGenerar.addActionListener(e -> generarReporte());
    }

    private void cargarTrabajadores() {
        cboTrabajador.removeAllItems();
        cboTrabajador.addItem(new ComboItem(0, "Todos los trabajadores"));

        List<Trabajador> trabajadores = trabajadorDAO.obtenerActivos();
        for (Trabajador trabajador : trabajadores) {
            cboTrabajador.addItem(new ComboItem(trabajador.getIdTrabajador(),
                    trabajador.getDni() + " - " + trabajador.getNombreCompleto()));
        }
    }

    private void configurarParametros() {
        String tipoReporte = (String) cboTipoReporte.getSelectedItem();
        System.out.println("configurarParametros: tipoReporte = " + tipoReporte);
        CardLayout layout = (CardLayout) panelParametros.getLayout();

        // Configurar formato por defecto
        if (tipoReporte.contains("Pagos") || tipoReporte.contains("EPP por Trabajador")) {
            cboFormato.setSelectedItem("PDF (.pdf)");
        } else {
            cboFormato.setSelectedItem("Excel (.xlsx)");
        }

        // Mostrar parámetros apropiados
        switch (tipoReporte) {
            case "Asistencia por Período":
                layout.show(panelParametros, "fechas");
                break;
            case "Pagos por Período":
                layout.show(panelParametros, "periodo");
                break;
            case "EPP por Trabajador":
                layout.show(panelParametros, "trabajador");
                break;
            default:
                layout.show(panelParametros, "ninguno");
                break;
        }

        // Generar nombre de archivo sugerido
        generarNombreArchivo();
    }

    private void generarNombreArchivo() {
        String tipoReporte = (String) cboTipoReporte.getSelectedItem();
        String formato = (String) cboFormato.getSelectedItem();
        String extension = formato.contains("Excel") ? ".xlsx" : ".pdf";

        String nombreBase = tipoReporte.toLowerCase()
                .replace(" ", "_")
                .replace("á", "a").replace("é", "e").replace("í", "i")
                .replace("ó", "o").replace("ú", "u");

        String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String nombreArchivo = nombreBase + "_" + fecha + extension;

        String rutaCompleta = System.getProperty("user.home") + File.separator
                + "Desktop" + File.separator + nombreArchivo;
        txtRutaArchivo.setText(rutaCompleta);
    }

    private void seleccionarRutaArchivo() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Reporte Como");

        String formato = (String) cboFormato.getSelectedItem();
        if (formato.contains("Excel")) {
            fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos Excel (*.xlsx)", "xlsx"));
        } else {
            fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos PDF (*.pdf)", "pdf"));
        }

        // Establecer nombre sugerido
        String nombreActual = txtRutaArchivo.getText();
        if (!nombreActual.isEmpty()) {
            fileChooser.setSelectedFile(new File(nombreActual));
        }

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();
            String ruta = archivo.getAbsolutePath();

            // Agregar extensión si no la tiene
            String formato2 = (String) cboFormato.getSelectedItem();
            String extension = formato2.contains("Excel") ? ".xlsx" : ".pdf";
            if (!ruta.toLowerCase().endsWith(extension)) {
                ruta += extension;
            }

            txtRutaArchivo.setText(ruta);
        }
    }

    private void generarReporte() {
        if (!validarParametros()) {
            return;
        }

        btnGenerar.setEnabled(false);
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        txtResultado.setText("Generando reporte...\n");

        SwingWorker<Boolean, String> worker = new SwingWorker<Boolean, String>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                String tipoReporte = (String) cboTipoReporte.getSelectedItem();
                String rutaArchivo = txtRutaArchivo.getText().trim();
                boolean exito = false;

                publish("Iniciando generación de reporte: " + tipoReporte);

                switch (tipoReporte) {
                    case "Inventario General de EPP":
                        exito = reporteManager.generarReporteInventarioExcel(rutaArchivo);
                        break;

                    case "Asistencia por Período":
                        LocalDate fechaInicio = LocalDate.parse(txtFechaInicio.getText().trim(),
                                DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        LocalDate fechaFin = LocalDate.parse(txtFechaFin.getText().trim(),
                                DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        exito = reporteManager.generarReporteAsistenciaExcel(rutaArchivo, fechaInicio, fechaFin);
                        break;

                    case "Pagos por Período":
                        String periodo = txtPeriodo.getText().trim();
                        exito = reporteManager.generarReportePagosPDF(rutaArchivo, periodo);
                        break;

                    case "EPP por Trabajador":
                        ComboItem item = (ComboItem) cboTrabajador.getSelectedItem();
                        exito = reporteManager.generarReporteEPPTrabajadorPDF(rutaArchivo, item.getId());
                        break;

                    case "Stock Bajo de EPP":
                        exito = reporteManager.generarReporteStockBajoExcel(rutaArchivo);
                        break;
                }

                return exito;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String mensaje : chunks) {
                    txtResultado.append(mensaje + "\n");
                }
            }

            @Override
            protected void done() {
                try {
                    boolean exito = get();

                    if (exito) {
                        txtResultado.append("✓ Reporte generado exitosamente.\n");
                        txtResultado.append("Archivo guardado en: " + txtRutaArchivo.getText() + "\n");

                        int respuesta = JOptionPane.showConfirmDialog(ReporteForm.this,
                                "Reporte generado exitosamente.\n¿Desea abrir el archivo?",
                                "Reporte Completado",
                                JOptionPane.YES_NO_OPTION);

                        if (respuesta == JOptionPane.YES_OPTION) {
                            try {
                                Desktop.getDesktop().open(new File(txtRutaArchivo.getText()));
                            } catch (Exception e) {
                                JOptionPane.showMessageDialog(ReporteForm.this,
                                        "No se pudo abrir el archivo automáticamente.\n"
                                        + "Ubicación: " + txtRutaArchivo.getText());
                            }
                        }
                    } else {
                        txtResultado.append("✗ Error al generar el reporte.\n");
                        JOptionPane.showMessageDialog(ReporteForm.this,
                                "Error al generar el reporte. Verifique los parámetros y la ruta de destino.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    txtResultado.append("✗ Error: " + e.getMessage() + "\n");
                    JOptionPane.showMessageDialog(ReporteForm.this,
                            "Error al generar el reporte: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    btnGenerar.setEnabled(true);
                    progressBar.setVisible(false);
                }
            }
        };

        worker.execute();
    }

    private boolean validarParametros() {
        String tipoReporte = (String) cboTipoReporte.getSelectedItem();

        if (txtRutaArchivo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione la ruta donde guardar el archivo.");
            return false;
        }

        switch (tipoReporte) {
            case "Asistencia por Período":
                if (!validarFechas()) {
                    return false;
                }
                break;

            case "Pagos por Período":
                if (txtPeriodo.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Ingrese el período (MM/YYYY).");
                    return false;
                }
                break;
        }

        return true;
    }

    private boolean validarFechas() {
        try {
            LocalDate fechaInicio = LocalDate.parse(txtFechaInicio.getText().trim(),
                    DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            LocalDate fechaFin = LocalDate.parse(txtFechaFin.getText().trim(),
                    DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            if (fechaInicio.isAfter(fechaFin)) {
                JOptionPane.showMessageDialog(this, "La fecha de inicio no puede ser posterior a la fecha de fin.");
                return false;
            }

            return true;
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Use dd/MM/yyyy");
            return false;
        }
    }

    // Clase auxiliar para el ComboBox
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

        @Override
        public String toString() {
            return texto;
        }
    }
}
