package com.winsan.ui;

import com.winsan.dao.AsistenciaDAO;
import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.Asistencia;
import com.winsan.model.Trabajador;
import com.winsan.service.AsistenciaManager;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import com.toedter.calendar.JDateChooser;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConsultaAsistencia extends javax.swing.JFrame {

    private AsistenciaManager asistenciaManager;
    private TrabajadorDAO trabajadorDAO;

    // Colores para la interfaz
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color LIGHT_BG = new Color(250, 250, 250);
    private final Color PANEL_BG = new Color(245, 245, 245);
    private JButton btnAnterior;
    private JButton btnSiguiente;
    private JLabel lblPagina;
    private int paginaActual = 0;
    private int registrosPorPagina = 14;  // ← aquí lo cambias
    private int totalRegistros = 0;

    // Variables de componentes
    private JComboBox<ComboItem> cboTrabajador;
    private JDateChooser dateInicio;
    private JDateChooser dateFin;
    private JComboBox<String> cboLugar;
    private JComboBox<String> cboEstado;
    private JButton btnBuscar;
    private JButton btnLimpiar;
    private JTable tablaAsistencias;
    private JLabel lblTotalRegistros;

    public ConsultaAsistencia() {
        initComponents();
        initComponentsCustom();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximizar ventana
        setMinimumSize(new Dimension(800, 600)); // Tamaño mínimo para buena usabilidad
        setLocationRelativeTo(null); // Centrar en pantalla
    }

    private void mostrarDetalleLabor(int fila) {
        DefaultTableModel model = (DefaultTableModel) tablaAsistencias.getModel();

        // Obtener datos de la fila
        String fechaStr = (String) model.getValueAt(fila, 0);
        String trabajadorStr = (String) model.getValueAt(fila, 1);
        String ingresoStr = (String) model.getValueAt(fila, 2);
        String salidaStr = (String) model.getValueAt(fila, 3);
        String lugarStr = (String) model.getValueAt(fila, 4);
        String horasTrabStr = (String) model.getValueAt(fila, 5);
        String horasExtraStr = (String) model.getValueAt(fila, 6);
        String estadoStr = (String) model.getValueAt(fila, 7);

        int idTrabajador = buscarIdPorNombre(trabajadorStr);

        Asistencia asistencia = asistenciaManager.obtenerAsistenciasPorTrabajadorYRango(
                idTrabajador,
                LocalDate.parse(fechaStr, DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                LocalDate.parse(fechaStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        ).get(0);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(LIGHT_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        int row = 0;

        // -------------------- Campos solo lectura (excepto Lugar) --------------------
        String[][] campos = {
            {"📅 Fecha:", fechaStr},
            {"👤 Trabajador:", trabajadorStr},
            {"⏰ Hora Ingreso:", ingresoStr},
            {"⏰ Hora Salida:", salidaStr},
            {"🕒 Horas Trabajadas:", horasTrabStr},
            {"🕒 Horas Extras:", horasExtraStr},
            {"? Estado:", estadoStr}
        };

        JTextField[] txtCampos = new JTextField[campos.length];

        for (int i = 0; i < campos.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = row;
            panel.add(createStyledLabel(campos[i][0]), gbc);
            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField txt = new JTextField(campos[i][1]);
            txt.setEditable(false); // Solo lectura por defecto
            txtCampos[i] = txt;
            panel.add(txt, gbc);
            row++;
        }

        // -------------------- Lugar de Trabajo editable con ComboBox --------------------
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(createStyledLabel("🏢 Lugar de Trabajo:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        JComboBox<String> cboLugarTrabajo = new JComboBox<>(new String[]{"TALLER", "BACKUS", "OFICINA"});
        for (int i = 0; i < cboLugarTrabajo.getItemCount(); i++) {
            String item = cboLugarTrabajo.getItemAt(i);
            if (item.equalsIgnoreCase(lugarStr.trim())) {
                cboLugarTrabajo.setSelectedIndex(i);
                break;
            }
        }
        panel.add(cboLugarTrabajo, gbc);
        row++;

        // -------------------- Detalle Labor editable --------------------
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(createStyledLabel("✏️ Detalle Labor:"), gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0; // Más espacio vertical
        JTextArea txtDetalleLabor = new JTextArea(asistencia.getDetalleLabor(), 15, 50);
        txtDetalleLabor.setLineWrap(true);
        txtDetalleLabor.setWrapStyleWord(true);
        JScrollPane scrollDetalle = new JScrollPane(txtDetalleLabor);
        scrollDetalle.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        panel.add(scrollDetalle, gbc);

        // -------------------- Botones --------------------
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(LIGHT_BG);

        JButton btnGuardar = createPrimaryButton("💾 Guardar", "Guardar cambios en detalle y lugar");
        JButton btnEditarMas = createSecondaryButton("✏️ Editar Más", "Habilita edición de todos los campos");

        buttonPanel.add(btnEditarMas);
        buttonPanel.add(btnGuardar);

        // -------------------- Crear diálogo --------------------
        JDialog dialog = new JDialog(this, "Detalle de Labor", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // -------------------- Acciones botones --------------------
        btnGuardar.addActionListener(e -> {
            try {

                asistencia.setDetalleLabor(txtDetalleLabor.getText().trim());
                asistencia.setLugarTrabajo(cboLugarTrabajo.getSelectedItem().toString());

                // Obtener fecha original del registro
                LocalDate fecha = asistencia.getHora_ingreso().toLocalDate();

                // Leer horas editadas
                String nuevaHoraIngresoStr = txtCampos[2].getText().trim();
                String nuevaHoraSalidaStr = txtCampos[3].getText().trim();

                LocalTime nuevaHoraIngreso = LocalTime.parse(nuevaHoraIngresoStr);
                LocalTime nuevaHoraSalida = LocalTime.parse(nuevaHoraSalidaStr);

                // 🔥 Convertir a LocalDateTime correctamente
                asistencia.setHora_ingreso(LocalDateTime.of(fecha, nuevaHoraIngreso));
                asistencia.setHora_Salida(LocalDateTime.of(fecha, nuevaHoraSalida));

                if (asistencia.getHora_Salida().isBefore(asistencia.getHora_ingreso())) {

                    int opcion = JOptionPane.showConfirmDialog(
                            dialog,
                            "La hora de salida es menor que la hora de ingreso.\n"
                            + "¿El trabajador salió al día siguiente?",
                            "Confirmar salida al día siguiente",
                            JOptionPane.YES_NO_CANCEL_OPTION
                    );

                    if (opcion == JOptionPane.YES_OPTION) {

                        asistencia.setHora_Salida(asistencia.getHora_Salida().plusDays(1));

                    } else if (opcion == JOptionPane.CANCEL_OPTION) {
                        return;
                    }
                }

                if (asistenciaManager.actualizarAsistencia(asistencia)) {

                    JOptionPane.showMessageDialog(dialog, "✅ Cambios guardados exitosamente.");
                    buscarAsistencias();
                    dialog.dispose();

                } else {

                    JOptionPane.showMessageDialog(dialog, "❌ Error al guardar los cambios.");

                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "⚠ Error en formato de hora. Use HH:mm (Ej: 08:30)");
            }
        });
        btnEditarMas.addActionListener(e -> {
            int confirmar = JOptionPane.showConfirmDialog(dialog,
                    "¿Desea habilitar la edición de todos los campos?",
                    "Confirmar edición",
                    JOptionPane.YES_NO_OPTION);

            if (confirmar == JOptionPane.YES_OPTION) {
                for (JTextField txt : txtCampos) {
                    txt.setEditable(true);

                }
                JOptionPane.showMessageDialog(dialog,
                        "Ahora puede editar todos los campos. Recuerde guardar los cambios al salir.");
            }
        });

        dialog.setVisible(true);
    }
// ------------------- MÉTODO AUXILIAR -------------------

    private int buscarIdPorNombre(String nombreCompleto) {
        List<Trabajador> trabajadores = trabajadorDAO.obtenerTodos();
        for (Trabajador t : trabajadores) {
            String full = t.getNombres() + " " + t.getApellidos();
            if (full.equals(nombreCompleto)) {
                return t.getIdTrabajador();
            }
        }
        return 0;
    }

    private void initComponentsCustom() {
        asistenciaManager = new AsistenciaManager();
        trabajadorDAO = new TrabajadorDAO();
        cargarTrabajadores();
        establecerFechasPorDefecto();
        cargarFiltros();
        setSize(800, 600);
        setLocationRelativeTo(null);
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

    @SuppressWarnings("unchecked")
    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("📊 Consulta de Asistencia");
        setResizable(true);
        setBackground(LIGHT_BG);

        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(LIGHT_BG);

        // Panel de filtros
        JPanel filterPanel = createStyledPanel("🔍 Filtros de Búsqueda");
        filterPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 1 - Trabajador
        gbc.gridx = 0;
        gbc.gridy = 0;
        filterPanel.add(createStyledLabel("👤 Trabajador:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        cboTrabajador = new JComboBox<>();
        cboTrabajador.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterPanel.add(cboTrabajador, gbc);

        // Fila 2 - Fechas
        // Fila 2 - Fechas
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        filterPanel.add(createStyledLabel("📅 Fecha Inicio:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        dateInicio = new JDateChooser();
        dateInicio.setDateFormatString("dd/MM/yyyy");
        dateInicio.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterPanel.add(dateInicio, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        filterPanel.add(createStyledLabel("📅 Fecha Fin:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 1.0;
        dateFin = new JDateChooser();
        dateFin.setDateFormatString("dd/MM/yyyy");
        dateFin.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterPanel.add(dateFin, gbc);

        // Fila 3 - Lugar y Estado
        gbc.gridx = 0;
        gbc.gridy = 2;
        filterPanel.add(createStyledLabel("🏢 Lugar:"), gbc);
        gbc.gridx = 1;
        cboLugar = new JComboBox<>();
        cboLugar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterPanel.add(cboLugar, gbc);

        gbc.gridx = 2;
        filterPanel.add(createStyledLabel("📋 Estado:"), gbc);
        gbc.gridx = 3;
        cboEstado = new JComboBox<>();
        cboEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterPanel.add(cboEstado, gbc);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);

        btnBuscar = createPrimaryButton("🔍 Buscar", "Buscar asistencias con los filtros aplicados");
        btnLimpiar = createSecondaryButton("🗑️ Limpiar", "Limpiar todos los filtros");

        buttonPanel.add(btnBuscar);
        buttonPanel.add(btnLimpiar);

        // Panel de estadísticas
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        statsPanel.setOpaque(false);

        JLabel totalLabel = createStyledLabel("Total registros:");
        lblTotalRegistros = createStatsLabel("0");

        statsPanel.add(totalLabel);
        statsPanel.add(lblTotalRegistros);

        // Agregar componentes al panel de filtros
        JPanel filterContainer = new JPanel(new BorderLayout());
        filterContainer.setBackground(PANEL_BG);
        filterContainer.add(filterPanel, BorderLayout.CENTER);
        filterContainer.add(buttonPanel, BorderLayout.SOUTH);

        // Tabla de asistencias
        String[] columnas = {"Fecha", "Trabajador", "Ingreso", "Salida", "Lugar", "Horas Trab", "Horas Extras", "Estado"};
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            boolean[] canEdit = new boolean[]{false, false, false, false, false, false, false, false};

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        };

        tablaAsistencias = new JTable(model);
        styleTable(tablaAsistencias);
        JScrollPane scrollPane = new JScrollPane(tablaAsistencias);
        scrollPane.setBorder(BorderFactory.createTitledBorder("📋 Lista de Asistencias"));

        // Agregar componentes al panel principal
        mainPanel.add(filterContainer, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(statsPanel, BorderLayout.SOUTH);

        // Configurar ventana
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(mainPanel, BorderLayout.CENTER);
        pack();

        // Panel paginación
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        paginationPanel.setOpaque(false);

        btnAnterior = createSecondaryButton("⬅ Anterior", "Página anterior");
        btnSiguiente = createSecondaryButton("Siguiente ➡", "Página siguiente");
        lblPagina = createStatsLabel("Página 1");

        paginationPanel.add(btnAnterior);
        paginationPanel.add(lblPagina);
        paginationPanel.add(btnSiguiente);

        mainPanel.add(paginationPanel, BorderLayout.AFTER_LAST_LINE);

        // Configurar listeners
        setupEventListeners();
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setToolTipText("Formato: " + placeholder);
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

    private JLabel createStatsLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(PRIMARY_COLOR);
        label.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 15));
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
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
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

        // Centrar contenido en columnas
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 2 || i == 3 || i == 5 || i == 6 || i == 7) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        // Renderer para columna de estado
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null && value.toString().contains("COMPLETO")) {
                    c.setForeground(ACCENT_COLOR);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if (value != null && value.toString().contains("PENDIENTE")) {
                    c.setForeground(Color.ORANGE.darker());
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
                ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });
    }

    private void setupEventListeners() {
        btnBuscar.addActionListener(e -> buscarAsistencias());
        btnLimpiar.addActionListener(e -> limpiarFiltros());

        // Agregar doble click para detalle de labor
        tablaAsistencias.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int fila = tablaAsistencias.getSelectedRow();
                    if (fila != -1) {
                        mostrarDetalleLabor(fila);
                    }
                }
            }
        });

        btnAnterior.addActionListener(e -> {
            if (paginaActual > 0) {
                paginaActual--;
                buscarAsistencias();
            }
        });

        btnSiguiente.addActionListener(e -> {
            int totalPaginas = (int) Math.ceil((double) totalRegistros / registrosPorPagina);
            if (paginaActual < totalPaginas - 1) {
                paginaActual++;
                buscarAsistencias();
            }
        });
    }

    private void cargarTrabajadores() {
        cboTrabajador.removeAllItems();
        cboTrabajador.addItem(new ComboItem(0, "👥 Todos los trabajadores"));

        try {
            List<Trabajador> trabajadores = trabajadorDAO.obtenerTodos();
            for (Trabajador t : trabajadores) {
                cboTrabajador.addItem(new ComboItem(
                        t.getIdTrabajador(),
                        t.getNombres() + " " + t.getApellidos()
                ));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error al cargar trabajadores: " + e.getMessage());
        }
    }

    private void establecerFechasPorDefecto() {

        LocalDate fechaFinLocal = LocalDate.now();
        LocalDate fechaInicioLocal = fechaFinLocal.minusDays(30);

        Date fechaInicioDate = Date.from(
                fechaInicioLocal.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()
        );

        Date fechaFinDate = Date.from(
                fechaFinLocal.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()
        );

        dateInicio.setDate(fechaInicioDate);
        dateFin.setDate(fechaFinDate);
    }

    private void cargarFiltros() {
        cboLugar.removeAllItems();
        cboLugar.addItem("🏢 Todos");
        cboLugar.addItem("🔧 Taller");
        cboLugar.addItem("🍺 Backus");
        cboLugar.addItem("👨‍💼 Oficina");

        cboEstado.removeAllItems();
        cboEstado.addItem("📋 Todos");
        cboEstado.addItem("✅ Completo");
        cboEstado.addItem("⏳ Pendiente");
    }

    private void buscarAsistencias() {
        try {

            ComboItem trabajadorItem = (ComboItem) cboTrabajador.getSelectedItem();

            if (dateInicio.getDate() == null || dateFin.getDate() == null) {
                JOptionPane.showMessageDialog(this, "Seleccione ambas fechas.");
                return;
            }

            LocalDate fechaInicio = dateInicio.getDate()
                    .toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            LocalDate fechaFin = dateFin.getDate()
                    .toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            Integer idTrabajador = trabajadorItem.getId() == 0
                    ? null
                    : trabajadorItem.getId();

            String lugar = ((String) cboLugar.getSelectedItem())
                    .replaceAll("[^a-zA-Z]", "");

            if (lugar.equalsIgnoreCase("Todos")) {
                lugar = "TODOS";
            }

            String estado = ((String) cboEstado.getSelectedItem())
                    .replaceAll("[^a-zA-Z]", "");

            if (estado.equalsIgnoreCase("Todos")) {
                estado = "TODOS";
            }

            // 🔥 IMPORTANTE: contar con filtros
            totalRegistros = asistenciaManager.contar();
            int offset = paginaActual * registrosPorPagina;

            List<Asistencia> asistencias
                    = asistenciaManager.buscarAsistencia(
                            idTrabajador,
                            fechaInicio,
                            fechaFin,
                            lugar,
                            estado,
                            registrosPorPagina,
                            offset
                    );

            mostrarEnTabla(asistencias);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "❌ Error en búsqueda: " + e.getMessage());
        }
    }

    private void mostrarEnTabla(List<Asistencia> asistencias) throws SQLException {

        DefaultTableModel model = (DefaultTableModel) tablaAsistencias.getModel();
        model.setRowCount(0);

        DateTimeFormatter fmtFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter fmtHora = DateTimeFormatter.ofPattern("HH:mm");

        for (Asistencia a : asistencias) {

            Trabajador t = trabajadorDAO.buscarPorId(a.getIdTrabajador());

            String horaIngreso = a.getHora_ingreso() != null
                    ? a.getHora_ingreso().toLocalTime().format(fmtHora)
                    : "--:--";

            String horaSalida = a.getHora_Salida() != null
                    ? a.getHora_Salida().toLocalTime().format(fmtHora)
                    : "⏳ PENDIENTE";

            model.addRow(new Object[]{
                a.getHora_ingreso().format(fmtFecha),
                t != null ? t.getNombres() + " " + t.getApellidos() : "N/A",
                horaIngreso,
                horaSalida,
                a.getLugarTrabajo(),
                formatearHoras(a.getHorasTrabajadas()),
                formatearHoras(a.getTotalHorasExtras()),
                a.getHora_Salida() != null ? "✅ COMPLETO" : "⏳ PENDIENTE"
            });
        }

        int totalPaginas = (int) Math.ceil((double) totalRegistros / registrosPorPagina);
        lblPagina.setText("Página " + (paginaActual + 1) + " de " + totalPaginas);
        lblTotalRegistros.setText(String.valueOf(totalRegistros));
    }

    private void limpiarFiltros() {
        cboTrabajador.setSelectedIndex(0);
        establecerFechasPorDefecto();
        cboLugar.setSelectedIndex(0);
        cboEstado.setSelectedIndex(0);

        DefaultTableModel model = (DefaultTableModel) tablaAsistencias.getModel();
        model.setRowCount(0);
        lblTotalRegistros.setText("0");
    }

    private String formatearHoras(BigDecimal horasDecimal) {

        if (horasDecimal == null || horasDecimal.compareTo(BigDecimal.ZERO) == 0) {
            return "00:00";
        }

        long totalMinutos = horasDecimal
                .multiply(BigDecimal.valueOf(60))
                .setScale(0, RoundingMode.HALF_UP)
                .longValue();

        long horas = totalMinutos / 60;
        long minutos = totalMinutos % 60;

        return String.format("%02d:%02d", horas, minutos);
    }

    // Clase interna para ComboItem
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
