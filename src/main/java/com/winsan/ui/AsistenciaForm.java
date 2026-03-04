package com.winsan.ui;

import com.winsan.model.Trabajador;
import com.winsan.model.Asistencia;
import com.winsan.dao.TrabajadorDAO;
import com.winsan.service.AsistenciaManager;
import com.toedter.calendar.JDateChooser;
import java.util.Date;
import javax.swing.SpinnerDateModel;
import java.util.Calendar;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Formulario para el registro de asistencia de trabajadores. Permite registrar
 * ingreso, salida y consultar asistencias.
 */
public class AsistenciaForm extends JFrame {

    private TrabajadorDAO trabajadorDAO;
    private AsistenciaManager asistenciaManager;

    private JComboBox<ComboItem> cboTrabajador;
    private JDateChooser dateChooser;
    private JSpinner spinnerHoraIngreso;
    private JSpinner spinnerHoraSalida;

    private JComboBox<String> cboLugarTrabajo;
    private JTextArea txtDetalleLabor;
    private JCheckBox chkFeriadoDomingo;

    private JTable tablaAsistencias;
    private DefaultTableModel modeloTabla;
    private boolean modoEdicion = false;
    private JButton btnRegistrarIngreso;
    private JButton btnRegistrarSalida;
    private JButton btnConsultar;
    private JButton btnLimpiar;

    // Colores para la interfaz
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color LIGHT_BG = new Color(250, 250, 250);
    private final Color PANEL_BG = new Color(245, 245, 245);

    public AsistenciaForm() {
        super("📋 Registro de Asistencia");
        this.trabajadorDAO = new TrabajadorDAO();
        this.asistenciaManager = new AsistenciaManager();

        initializeComponents();
        setupLayout();
        setupEventListeners();
        // Inicia el hilo que escucha el sensor

        cargarTrabajadores();
        establecerFechaActual();

        // Configuración ventana principal
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximizar ventana
        setMinimumSize(new Dimension(800, 600)); // Tamaño mínimo para buena usabilidad
        setLocationRelativeTo(null); // Centrar en pantalla
    }

    private void initializeComponents() {
        // Aplicar estilos modernos
        try {
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 6);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Combo de trabajadores
        cboTrabajador = new JComboBox<>();
        cboTrabajador.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Campos de fecha y hora
        dateChooser = new JDateChooser();

        dateChooser.setDateFormatString("dd/MM/yyyy");
        dateChooser.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        SpinnerDateModel modelIngreso = new SpinnerDateModel();
        spinnerHoraIngreso = new JSpinner(modelIngreso);
        JSpinner.DateEditor editorIngreso
                = new JSpinner.DateEditor(spinnerHoraIngreso, "HH:mm");
        spinnerHoraIngreso.setEditor(editorIngreso);
        spinnerHoraIngreso.setValue(new Date());

        SpinnerDateModel modelSalida = new SpinnerDateModel();
        spinnerHoraSalida = new JSpinner(modelSalida);
        JSpinner.DateEditor editorSalida
                = new JSpinner.DateEditor(spinnerHoraSalida, "HH:mm");
        spinnerHoraSalida.setEditor(editorSalida);
        spinnerHoraSalida.setValue(new Date());

        // Lugar de trabajo
        cboLugarTrabajo = new JComboBox<>(new String[]{"Taller", "Backus", "Oficina"});
        cboLugarTrabajo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Detalle de labor
        txtDetalleLabor = new JTextArea(3, 30);
        txtDetalleLabor.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDetalleLabor.setLineWrap(true);
        txtDetalleLabor.setWrapStyleWord(true);
        txtDetalleLabor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        // Checkbox para feriado/domingo
        chkFeriadoDomingo = new JCheckBox("Es feriado o domingo");
        chkFeriadoDomingo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Botones
        btnRegistrarIngreso = createPrimaryButton("⏰ Registrar Ingreso", "Registrar hora de ingreso del trabajador");
        btnRegistrarSalida = createPrimaryButton("🚪 Registrar Salida", "Registrar hora de salida del trabajador");
        btnConsultar = createSecondaryButton("🔍 Consultar", "Consultar asistencias del día");
        btnLimpiar = createSecondaryButton("🗑️ Limpiar", "Limpiar todos los campos");

        // Tabla de asistencias
        String[] columnas = {"ID", "Fecha", "Trabajador", "Hora Ingreso",
            "Hora Salida", "Lugar", "Horas Trabajadas", "Horas Extras", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 5) {
                    return Double.class; // Horas trabajadas si quieres mantener decimal
                }
                return String.class;
            }
        };
        btnRegistrarSalida.setEnabled(false);
        tablaAsistencias = new JTable(modeloTabla);

// 🔥 OCULTAR COLUMNA ID (columna 0)
        tablaAsistencias.getColumnModel().getColumn(0).setMinWidth(0);
        tablaAsistencias.getColumnModel().getColumn(0).setMaxWidth(0);
        tablaAsistencias.getColumnModel().getColumn(0).setWidth(0);

        styleTable(tablaAsistencias);

    }

    private JTextField createStyledTextField(String tooltip) {
        JTextField textField = new JTextField();
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        textField.setToolTipText(tooltip);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return textField;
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

        // Efecto hover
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

        // Efecto hover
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

        for (int i = 2; i <= 7; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(LIGHT_BG);

        // Panel de registro
        JPanel panelRegistro = createStyledPanel("📝 Registro de Asistencia");
        panelRegistro.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 1
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelRegistro.add(createStyledLabel("👤 Trabajador:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        panelRegistro.add(cboTrabajador, gbc);

        gbc.gridx = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        panelRegistro.add(createStyledLabel("📅 Fecha:"), gbc);
        gbc.gridx = 4;
        panelRegistro.add(dateChooser, gbc);

        // Fila 2
        gbc.gridx = 0;
        gbc.gridy = 1;
        panelRegistro.add(createStyledLabel("⏰ Hora Ingreso:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 1;
        panelRegistro.add(spinnerHoraIngreso, gbc);

        gbc.gridx = 2;
        panelRegistro.add(createStyledLabel("🚪 Hora Salida:"), gbc);
        gbc.gridx = 3;
        panelRegistro.add(spinnerHoraSalida, gbc);

        gbc.gridx = 4;
        panelRegistro.add(chkFeriadoDomingo, gbc);

        // Fila 3
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panelRegistro.add(createStyledLabel("🏢 Lugar de Trabajo:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panelRegistro.add(cboLugarTrabajo, gbc);

        // Fila 4
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panelRegistro.add(createStyledLabel("📋 Detalle de Labor:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 4;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        panelRegistro.add(new JScrollPane(txtDetalleLabor), gbc);

        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setOpaque(false);
        panelBotones.add(btnRegistrarIngreso);
        panelBotones.add(btnRegistrarSalida);
        panelBotones.add(btnConsultar);
        panelBotones.add(btnLimpiar);

        // Panel superior
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelSuperior.setBackground(LIGHT_BG);
        panelSuperior.add(panelRegistro, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        // Panel de la tabla
        JScrollPane scrollPane = new JScrollPane(tablaAsistencias);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                "📊 Asistencias del Día",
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
        btnRegistrarIngreso.addActionListener(e -> registrarIngreso());
        btnRegistrarSalida.addActionListener(e -> registrarSalida());
        btnConsultar.addActionListener(e -> consultarAsistencias());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        tablaAsistencias.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int fila = tablaAsistencias.getSelectedRow();

                if (fila == -1) {
                    btnRegistrarSalida.setEnabled(false);
                    return;
                }

                // 🔥 1. Obtener nombre desde la tabla
                String nombreTabla = modeloTabla.getValueAt(fila, 2).toString();

                // 🔥 2. Buscar en el combo el trabajador correcto
                for (int i = 0; i < cboTrabajador.getItemCount(); i++) {

                    ComboItem item = cboTrabajador.getItemAt(i);

                    if (item.toString().contains(nombreTabla)) {
                        cboTrabajador.setSelectedIndex(i);
                        break;
                    }
                }

                // 🔥 3. Habilitar salida si está pendiente
                String estado = modeloTabla.getValueAt(fila, 8).toString();

                if (estado.contains("Pendiente")) {
                    btnRegistrarSalida.setEnabled(true);
                } else {
                    btnRegistrarSalida.setEnabled(false);
                }
            }
        });
        dateChooser.addPropertyChangeListener("date", evt -> {
            if (dateChooser.getDate() != null) {
                verificarAsistenciaExistente();
            }
        });

        cboTrabajador.addActionListener(e -> {
            if (cboTrabajador.getSelectedItem() != null) {
                verificarAsistenciaExistente();
            }
        });
    }

    private void cargarTrabajadores() {
        cboTrabajador.removeAllItems();
        cboTrabajador.addItem(new ComboItem(0, "Seleccione un trabajador"));

        List<Trabajador> trabajadores = trabajadorDAO.obtenerActivos();
        for (Trabajador trabajador : trabajadores) {
            cboTrabajador.addItem(new ComboItem(trabajador.getIdTrabajador(),
                    trabajador.getDni() + " - " + trabajador.getNombreCompleto()));
        }
    }

    private void establecerFechaActual() {
        dateChooser.setDate(new Date());
        spinnerHoraIngreso.setValue(new Date());

        // Verificar si es domingo
        if (LocalDate.now().getDayOfWeek().getValue() == 7) {
            chkFeriadoDomingo.setSelected(true);
        }
    }

    private void verificarAsistenciaExistente() {

        ComboItem item = (ComboItem) cboTrabajador.getSelectedItem();
        if (item == null || item.getId() == 0) {
            return;
        }

        try {
            Date date = dateChooser.getDate();
            if (date == null) {
                return;
            }

            LocalDate fecha = date.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            Asistencia asistenciaExistente
                    = asistenciaManager.obtenerAsistenciasPorPeriodo(
                            item.getId(), fecha, fecha)
                            .stream().findFirst().orElse(null);

            if (asistenciaExistente != null) {

                // 🔥 INGRESO
                LocalDateTime ingreso = asistenciaExistente.getHora_ingreso();

                Date dateIngreso = Date.from(
                        ingreso.atZone(java.time.ZoneId.systemDefault()).toInstant()
                );

                spinnerHoraIngreso.setValue(dateIngreso);

                // 🔥 SALIDA
                if (asistenciaExistente.getHora_Salida() != null) {

                    LocalDateTime salida = asistenciaExistente.getHora_Salida();

                    Date dateSalida = Date.from(
                            salida.atZone(java.time.ZoneId.systemDefault()).toInstant()
                    );

                    spinnerHoraSalida.setValue(dateSalida);
                }

                cboLugarTrabajo.setSelectedItem(asistenciaExistente.getLugarTrabajo());
                txtDetalleLabor.setText(
                        asistenciaExistente.getDetalleLabor() != null
                        ? asistenciaExistente.getDetalleLabor()
                        : ""
                );

                chkFeriadoDomingo.setSelected(
                        asistenciaExistente.isEsFeriadoDomingo()
                );

                btnRegistrarIngreso.setEnabled(false);

                if (!modoEdicion) {
                    btnRegistrarSalida.setEnabled(
                            asistenciaExistente.getHora_Salida() == null
                    );
                }

            } else {
                btnRegistrarIngreso.setEnabled(true);

                if (!modoEdicion) {
                    btnRegistrarSalida.setEnabled(false);
                }
                btnRegistrarIngreso.setEnabled(true);
                btnRegistrarSalida.setEnabled(false);
                spinnerHoraSalida.setValue(new Date());
                txtDetalleLabor.setText("");
            }
            System.out.println("Asistencia encontrada: " + asistenciaExistente);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void registrarIngreso() {
        if (!validarCamposIngreso()) {
            return;
        }

        try {
            ComboItem item = (ComboItem) cboTrabajador.getSelectedItem();
            Date date = dateChooser.getDate();
            LocalDate fecha = date.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            Date dateHora = (Date) spinnerHoraIngreso.getValue();
            Calendar cal = Calendar.getInstance();
            cal.setTime(dateHora);

            LocalTime hora = LocalTime.of(
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE)
            );

            LocalDateTime horaIngreso = LocalDateTime.of(fecha, hora);

            String lugarTrabajo = (String) cboLugarTrabajo.getSelectedItem();

            int idAsistencia = asistenciaManager.registrarIngreso(
                    item.getId(), horaIngreso, lugarTrabajo);

            if (idAsistencia != -1) {
                JOptionPane.showMessageDialog(this, "✅ Ingreso registrado correctamente.");
                btnRegistrarIngreso.setEnabled(false);
                btnRegistrarSalida.setEnabled(true);
                consultarAsistencias();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Error al registrar el ingreso.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarSalida() {
        if (!validarCamposSalida()) {
            return;
        }

        try {
            ComboItem item = (ComboItem) cboTrabajador.getSelectedItem();
            Date date = dateChooser.getDate();
            LocalDate fecha = date.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            Date dateHora = (Date) spinnerHoraSalida.getValue();
            Calendar cal = Calendar.getInstance();
            cal.setTime(dateHora);

            LocalTime hora = LocalTime.of(
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE)
            );

            LocalDateTime horaSalida = LocalDateTime.of(fecha, hora);
            Object salidaAjustada = spinnerHoraSalida.getClientProperty("SALIDA_AJUSTADA");

            if (salidaAjustada != null) {
                horaSalida = (LocalDateTime) salidaAjustada;
                spinnerHoraSalida.putClientProperty("SALIDA_AJUSTADA", null);
            }

            String detalleLabor = txtDetalleLabor.getText().trim();

            boolean exito;

            int filaSeleccionada = tablaAsistencias.getSelectedRow();

// 🔥 Si la salida es al día siguiente
            if (horaSalida.toLocalDate().isAfter(fecha)) {

                if (filaSeleccionada == -1) {
                    JOptionPane.showMessageDialog(this,
                            "Seleccione la asistencia pendiente en la tabla.",
                            "Aviso",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int idAsistencia = (int) modeloTabla.getValueAt(filaSeleccionada, 0);

                exito = asistenciaManager.registrarSalidaPorId(
                        idAsistencia,
                        item.getId(),
                        horaSalida,
                        detalleLabor
                );

            } else {

                // 🔥 Método normal (mismo día)
                exito = asistenciaManager.registrarSalida(
                        item.getId(),
                        horaSalida,
                        detalleLabor
                );
            }

            if (exito) {
                JOptionPane.showMessageDialog(this, "✅ Salida registrada correctamente.");
                verificarAsistenciaExistente(); // 🔥 recalcula botones
                consultarAsistencias();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Error al registrar la salida.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void consultarAsistencias() {
        try {
            Date date = dateChooser.getDate();
            LocalDate fechaFiltro = date.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            modeloTabla.setRowCount(0);

            List<Asistencia> asistencias
                    = asistenciaManager.obtenerAsistenciasPorFecha(fechaFiltro);

            DateTimeFormatter timeFormatter
                    = DateTimeFormatter.ofPattern("HH:mm");

            DateTimeFormatter dateFormatter
                    = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for (Asistencia asistencia : asistencias) {

                Trabajador trabajador
                        = trabajadorDAO.buscarPorId(asistencia.getIdTrabajador());

                // 🔥 AQUÍ ESTÁ LA CORRECCIÓN
                String fechaMostrar
                        = asistencia.getHora_ingreso()
                                .toLocalDate()
                                .format(dateFormatter);

                String horaIngreso
                        = asistencia.getHora_ingreso()
                                .toLocalTime()
                                .format(timeFormatter);

                String horaSalida;

                if (asistencia.getHora_Salida() != null) {

                    LocalDateTime ingreso = asistencia.getHora_ingreso();
                    LocalDateTime salida = asistencia.getHora_Salida();

                    if (!salida.toLocalDate().equals(ingreso.toLocalDate())) {

                        // 🔥 Si es día siguiente
                        horaSalida = salida.toLocalTime().format(timeFormatter) + " (+1 día)";
                    } else {
                        horaSalida = salida.toLocalTime().format(timeFormatter);
                    }

                } else {
                    horaSalida = "No registrada";
                }

                String horasExtrasFormateado = "00:00";

                BigDecimal totalExtras = asistencia.getTotalHorasExtras();

                if (totalExtras != null
                        && totalExtras.compareTo(BigDecimal.ZERO) > 0) {

                    long totalMinutos = totalExtras
                            .multiply(BigDecimal.valueOf(60))
                            .setScale(0, RoundingMode.HALF_UP)
                            .longValue();

                    long horas = totalMinutos / 60;
                    long minutos = totalMinutos % 60;

                    horasExtrasFormateado
                            = String.format("%02d:%02d", horas, minutos);
                }

                String estado
                        = asistencia.getHora_Salida() != null
                        ? "✅ Completo"
                        : "⏳ Pendiente";

                Object[] fila = {
                    asistencia.getIdAsistencia(), // 🔥 ahora guardas el ID real
                    fechaMostrar,
                    trabajador != null ? trabajador.getNombreCompleto() : "Desconocido",
                    horaIngreso,
                    horaSalida,
                    asistencia.getLugarTrabajo(),
                    asistencia.getHorasTrabajadas() != null
                    ? String.format("%.2f", asistencia.getHorasTrabajadas())
                    : "",
                    horasExtrasFormateado,
                    estado
                };

                modeloTabla.addRow(fila);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una fecha válida.");
        }
    }

    private void limpiarCampos() {
        cboTrabajador.setSelectedIndex(0);
        establecerFechaActual();

        spinnerHoraIngreso.setValue(new Date());
        spinnerHoraSalida.setValue(new Date());

        txtDetalleLabor.setText("");
        chkFeriadoDomingo.setSelected(false);
        cboLugarTrabajo.setSelectedIndex(0);

        btnRegistrarIngreso.setEnabled(true);
        btnRegistrarSalida.setEnabled(false);

        modeloTabla.setRowCount(0);
    }

    private boolean validarCamposIngreso() {

        ComboItem item = (ComboItem) cboTrabajador.getSelectedItem();
        if (item == null || item.getId() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un trabajador.");
            return false;
        }

        if (dateChooser.getDate() == null) {
            JOptionPane.showMessageDialog(this, "La fecha es obligatoria.");
            return false;
        }

        if (spinnerHoraIngreso.getValue() == null) {
            JOptionPane.showMessageDialog(this, "La hora de ingreso es obligatoria.");
            return false;
        }

        return true;
    }

    private boolean validarCamposSalida() {

        ComboItem item = (ComboItem) cboTrabajador.getSelectedItem();
        if (item == null || item.getId() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un trabajador.");
            return false;
        }

        if (spinnerHoraSalida.getValue() == null) {
            JOptionPane.showMessageDialog(this,
                    "La hora de salida es obligatoria.");
            return false;
        }

        if (dateChooser.getDate() == null) {
            JOptionPane.showMessageDialog(this,
                    "La fecha es obligatoria.");
            return false;
        }

        LocalDate fecha = dateChooser.getDate()
                .toInstant()
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate();

        Date dateSalida = (Date) spinnerHoraSalida.getValue();
        Date dateIngreso = (Date) spinnerHoraIngreso.getValue();

        Calendar calSalida = Calendar.getInstance();
        calSalida.setTime(dateSalida);

        Calendar calIngreso = Calendar.getInstance();
        calIngreso.setTime(dateIngreso);

        LocalTime horaSalida = LocalTime.of(
                calSalida.get(Calendar.HOUR_OF_DAY),
                calSalida.get(Calendar.MINUTE)
        );

        LocalTime horaIngreso = LocalTime.of(
                calIngreso.get(Calendar.HOUR_OF_DAY),
                calIngreso.get(Calendar.MINUTE)
        );

        LocalDateTime ingreso = LocalDateTime.of(fecha, horaIngreso);
        LocalDateTime salida = LocalDateTime.of(fecha, horaSalida);

        if (salida.isBefore(ingreso)) {

            int opcion = JOptionPane.showConfirmDialog(
                    this,
                    "La hora de salida es menor que la hora de ingreso.\n"
                    + "¿El trabajador salió al día siguiente?",
                    "Confirmar salida al día siguiente",
                    JOptionPane.YES_NO_OPTION
            );

            if (opcion == JOptionPane.YES_OPTION) {

                // 🔥 SUMAMOS 1 DÍA A LA SALIDA
                salida = salida.plusDays(1);

                // Guardamos la nueva salida ajustada en el spinner
                spinnerHoraSalida.putClientProperty("SALIDA_AJUSTADA", salida);

            } else {
                return false;
            }
        }

        return true;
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

    public void procesarEventoSensor(int idTrabajador) {
        LocalDate fecha = LocalDate.now();
        LocalDateTime horaActual = LocalDateTime.now();

        try {
            Asistencia asistencia = asistenciaManager.obtenerAsistenciasPorPeriodo(
                    idTrabajador, fecha, fecha).stream().findFirst().orElse(null);

            if (asistencia == null) {
                asistenciaManager.registrarIngreso(idTrabajador, horaActual, "Pendiente");
                System.out.println("Ingreso automático registrado para ID " + idTrabajador + " (pendiente lugar)");
            } else if (asistencia.getHora_Salida() == null) {
                asistenciaManager.registrarSalida(idTrabajador, horaActual, "Salida automática");
                System.out.println("Salida automática registrada para ID " + idTrabajador);
            } else {
                System.out.println("Trabajador ID " + idTrabajador + " ya completó su jornada.");
            }

            consultarAsistencias(); // Actualiza la tabla
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
