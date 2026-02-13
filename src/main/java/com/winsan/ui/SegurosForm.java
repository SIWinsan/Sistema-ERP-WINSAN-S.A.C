package com.winsan.ui;

import com.winsan.service.SegurosManager;
import com.winsan.model.SeguroSCTR;
import com.winsan.model.SeguroVidaLey;
import com.winsan.model.Beneficiario;
import com.winsan.model.Trabajador;
import com.winsan.dao.TrabajadorDAO;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import com.winsan.util.Logger;
import javax.swing.table.DefaultTableCellRenderer;
import com.toedter.calendar.JDateChooser;
import java.util.Date;
import java.time.ZoneId;


/**
 * Formulario principal para la gestión de seguros (SCTR y Vida Ley).
 */
public class SegurosForm extends JFrame {

    // Colores para el diseño
    private final Color COLOR_PRIMARIO = new Color(41, 128, 185);     // Azul principal
    private final Color COLOR_SECUNDARIO = new Color(52, 152, 219);   // Azul claro
    private final Color COLOR_FONDO = new Color(245, 245, 245);       // Gris claro de fondo
    private final Color COLOR_BOTONES = new Color(46, 204, 113);      // Verde para botones
    private final Color COLOR_BOTONES_SEC = new Color(241, 196, 15);  // Amarillo para botones secundarios
    private final Color COLOR_TITULOS = new Color(44, 62, 80);        // Azul oscuro para títulos
    private final Color COLOR_TABLA_HEADER = new Color(52, 73, 94);   // Azul oscuro para encabezados de tabla

    private SegurosManager segurosManager;
    private TrabajadorDAO trabajadorDAO;
    private JTabbedPane tabbedPane;

    // Componentes para SCTR
    private JTable tablaSCTR;
    private DefaultTableModel modeloSCTR;
    private JComboBox<Trabajador> cmbTrabajadorSCTR;
    private JComboBox<String> cmbTipoSCTR;
    private JDateChooser dateInicioSCTR;
private JDateChooser dateFinSCTR;
    private JComboBox<String> cmbEstadoSCTR;

    // Componentes para Vida Ley
    private JTable tablaVidaLey;
    private DefaultTableModel modeloVidaLey;
    private JTable tablaBeneficiarios;
    private DefaultTableModel modeloBeneficiarios;
    private JComboBox<Trabajador> cmbTrabajadorVidaLey;
    private JDateChooser dateInicioVidaLey;
private JDateChooser dateFinVidaLey;
    private JComboBox<String> cmbEstadoVidaLey;
    private DefaultTableModel modeloBeneficiariosReales;
private JTable tablaBeneficiariosReales;
    // Lista temporal de beneficiarios
    private List<Beneficiario> beneficiariosTemporales;

    public SegurosForm() throws SQLException {
        initialize();
        setupComponents();
        setupLayout();
        cargarSegurosSCTR();
        cargarSegurosVidaLey();
        cargarTrabajadoresEnCombos();
        
        setVisible(true);
    }
    

    private void initialize() {
        segurosManager = new SegurosManager();
        trabajadorDAO = new TrabajadorDAO();
        beneficiariosTemporales = new ArrayList<>();

        setTitle("Gestión de Seguros - SCTR y Vida Ley");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximizar ventana
        setMinimumSize(new Dimension(800, 600)); // Tamaño mínimo para buena usabilidad
        setLocationRelativeTo(null); // Centrar en pantalla
        // Establecer el color de fondo de la ventana principal
        getContentPane().setBackground(COLOR_FONDO);
    }

    
    
    private void setupComponents() {
        // Configurar el tabbedPane con estilo
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(COLOR_FONDO);
        tabbedPane.setForeground(COLOR_TITULOS);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        
        
        // Modelo para beneficiarios REALES (los que vienen de BD)
String[] columnasBenefReales = {"DNI","Nombre", "Apellido", "Parentesco", "Porcentaje"};
modeloBeneficiariosReales = new DefaultTableModel(columnasBenefReales, 0) {
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
};
tablaBeneficiariosReales = createStyledTable(modeloBeneficiariosReales);

        
      



        // Configurar modelos de tabla para SCTR
        String[] columnasSCTR = {"ID", "ID Trabajador", "Trabajador", "Tipo", "Fecha Inicio",
            "Fecha Fin", "Estado", "Días Restantes"};
        modeloSCTR = new DefaultTableModel(columnasSCTR, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaSCTR = createStyledTable(modeloSCTR);

        // Configurar modelos de tabla para Vida Ley
        String[] columnasVidaLey = {"ID", "ID Trabajador", "Trabajador", "Fecha Inicio",
            "Fecha Fin", "Estado", "Días Restantes"};
        modeloVidaLey = new DefaultTableModel(columnasVidaLey, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaVidaLey = createStyledTable(modeloVidaLey);

        // Después de tablaVidaLey = createStyledTable(modeloVidaLey);
tablaVidaLey.getSelectionModel().addListSelectionListener(e -> {
    if (!e.getValueIsAdjusting()) {
        int fila = tablaVidaLey.getSelectedRow();
        if (fila >= 0) {
            int idSeguro = (int) modeloVidaLey.getValueAt(fila, 0);
            cargarBeneficiariosReales(idSeguro);
        }   
    }
});



        
        // Configurar modelo para beneficiarios
        String[] columnasBeneficiarios = {"DNI","Nombre", "Apellido", "Parentesco", "Porcentaje"};
        modeloBeneficiarios = new DefaultTableModel(columnasBeneficiarios, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaBeneficiarios = createStyledTable(modeloBeneficiarios);

        // Inicializar combos de trabajadores con estilo
        cmbTrabajadorSCTR = createStyledComboBox();
        cmbTrabajadorVidaLey = createStyledComboBox();

        // Configurar renderers para mostrar nombres de trabajadores
        cmbTrabajadorSCTR.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Trabajador) {
                    Trabajador t = (Trabajador) value;
                    setText(t.getNombres() + " " + t.getApellidos() + " - " + t.getDni());
                }
                if (isSelected) {
                    setBackground(COLOR_SECUNDARIO);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(Color.BLACK);
                }
                return this;
            }
        });

        
        
        cmbTrabajadorVidaLey.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Trabajador) {
                    Trabajador t = (Trabajador) value;
                    setText(t.getNombres() + " " + t.getApellidos());
                }
                if (isSelected) {
                    setBackground(COLOR_SECUNDARIO);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(Color.BLACK);
                }
                return this;
            }
        });

        // Inicializar componentes de formulario SCTR con estilo
        cmbTipoSCTR = createStyledComboBox(new String[]{"Salud", "Pensiones", "Doble"});
        dateInicioSCTR = createStyledDateChooser();
dateFinSCTR = createStyledDateChooser();

        cmbEstadoSCTR = createStyledComboBox(new String[]{"Activo", "Vencido", "Cancelado"});

        // Inicializar componentes de formulario Vida Ley con estilo
        dateInicioVidaLey = createStyledDateChooser();
dateFinVidaLey = createStyledDateChooser();
        cmbEstadoVidaLey = createStyledComboBox(new String[]{"Activo", "Vencido", "Cancelado"});

        // Establecer fechas por defecto
        String fechaHoy = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String fechaAnio = LocalDate.now().plusYears(1).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

       Date hoy = Date.from(LocalDate.now()
        .atStartOfDay(ZoneId.systemDefault()).toInstant());

Date anio = Date.from(LocalDate.now().plusYears(1)
        .atStartOfDay(ZoneId.systemDefault()).toInstant());

dateInicioSCTR.setDate(hoy);
dateFinSCTR.setDate(anio);
dateInicioVidaLey.setDate(hoy);
dateFinVidaLey.setDate(anio);
    }
    
    private String mostrarDialogoEstado(String estadoActual) {
        
        

    JRadioButton r1 = new JRadioButton("Activo");
    JRadioButton r2 = new JRadioButton("Vencido");
    JRadioButton r3 = new JRadioButton("Cancelado");
    JRadioButton r4 = new JRadioButton("Reactivar");

    // Seleccionar el estado actual
    switch (estadoActual) {
        case "Activo": r1.setSelected(true); break;
        case "Vencido": r2.setSelected(true); r4.setVisible(true); break;
        case "Cancelado": r3.setSelected(true); r4.setVisible(true); break;
    }

    ButtonGroup group = new ButtonGroup();
    group.add(r1);
    group.add(r2);
    group.add(r3);
    group.add(r4);

    JPanel panel = new JPanel(new GridLayout(0, 1));
    panel.add(new JLabel("Seleccione el nuevo estado:"));
    panel.add(r1);
    panel.add(r2);
    panel.add(r3);

    if (estadoActual.equals("Vencido") || estadoActual.equals("Cancelado"))
        panel.add(r4);

    int result = JOptionPane.showConfirmDialog(this, panel, 
            "Editar Estado", JOptionPane.OK_CANCEL_OPTION);

    if (result == JOptionPane.OK_OPTION) {
        if (r1.isSelected()) return "Activo";
        if (r2.isSelected()) return "Vencido";
        if (r3.isSelected()) return "Cancelado";
        if (r4.isSelected()) return "Activo"; // Reactivar = Activo
    }

    return null;
}
    
    
    private void editarSCTR() {

    int fila = tablaSCTR.getSelectedRow();
    if (fila < 0) return;

    
    int idSeguro = (int) modeloSCTR.getValueAt(fila, 0);
    String estadoActual = (String) modeloSCTR.getValueAt(fila, 6);
    
    int idTrabajador = (int) modeloSCTR.getValueAt(fila, 1);
    String nuevoEstado = mostrarDialogoEstado(estadoActual);
    if (nuevoEstado == null) return;

    try {
        segurosManager.actualizarEstadoSCTR(idSeguro,idTrabajador, nuevoEstado,estadoActual);

        JOptionPane.showMessageDialog(this, "Estado actualizado correctamente.");

        cargarSegurosSCTR();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Error al actualizar: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

    private void editarVidaLey() {

    int fila = tablaVidaLey.getSelectedRow();
    if (fila < 0) return;

    int idSeguro = (int) modeloVidaLey.getValueAt(fila, 0);
    int id_trabajador = (int) modeloVidaLey.getValueAt(fila,1);
    String estadoActual = (String) modeloVidaLey.getValueAt(fila, 5);

    String nuevoEstado = mostrarDialogoEstado(estadoActual);
    if (nuevoEstado == null) return;

    try {
        // BACKEND (tú lo implementas)
        segurosManager.actualizarEstadoVidaLey(idSeguro,id_trabajador ,nuevoEstado,estadoActual);

        JOptionPane.showMessageDialog(this, "Estado actualizado correctamente.");

        cargarSegurosVidaLey();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Error al actualizar: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

    private void cargarBeneficiariosReales(int idSeguroVidaLey) {
    modeloBeneficiariosReales.setRowCount(0);

    try {
        List<Beneficiario> lista = segurosManager.listarBeneficiario(idSeguroVidaLey);

        for (Beneficiario b : lista) {
            modeloBeneficiariosReales.addRow(new Object[]{
                b.getDni(),
                b.getNombres(),
                b.getApellidos(),
                b.getParentesco(),
                b.getPorcentaje()
            });
        }

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, 
            "Error cargando beneficiarios reales: " + ex.getMessage(), 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
    }
}
    // Métodos auxiliares para crear componentes con estilo

private JTable createStyledTable(DefaultTableModel model) {

    JTable table = new JTable(model);

    table.setRowHeight(25);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    table.getTableHeader().setBackground(COLOR_TABLA_HEADER);
    table.getTableHeader().setForeground(Color.WHITE);

    table.setSelectionBackground(new Color(180, 200, 220));
    table.setSelectionForeground(Color.BLACK);

    table.setGridColor(new Color(200, 200, 200));
    table.setShowGrid(true);

    return table;
}


private void aplicarColorFila(Component c, long dias, boolean proximo) {

    if (c instanceof JComponent) {
        JComponent jc = (JComponent) c;
        jc.setOpaque(true); // 🔥 ahora sí existe
    }

    c.setForeground(Color.BLACK);

    if (dias < 0) {
        c.setBackground(new Color(255, 180, 180)); // 🔴 Vencido
    } else if (proximo) {
        c.setBackground(new Color(255, 230, 150)); // 🟠 Próximo a vencer
    } else {
        c.setBackground(Color.WHITE);
    }
}

    
    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        styleComboBox(combo);
        return combo;
    }
    
    

    private JComboBox<Trabajador> createStyledComboBox() {
        JComboBox<Trabajador> combo = new JComboBox<>();
        styleComboBox(combo);
        return combo;
    }

    private void styleComboBox(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setBackground(Color.WHITE);
        combo.setForeground(Color.BLACK);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }

    private JTextField createStyledTextField(int columns) {
        JTextField textField = new JTextField(columns);
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return textField;
    }
private JDateChooser createStyledDateChooser() {
    JDateChooser dateChooser = new JDateChooser();
    dateChooser.setDateFormatString("dd/MM/yyyy");
    dateChooser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    dateChooser.setBackground(Color.WHITE);
    dateChooser.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
    ));
    return dateChooser;
}

    
    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(COLOR_BOTONES);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Efecto hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(COLOR_BOTONES.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(COLOR_BOTONES);
            }
        });

        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(COLOR_BOTONES_SEC);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Efecto hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(COLOR_BOTONES_SEC.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(COLOR_BOTONES_SEC);
            }
        });

        return button;
    }

    private void cargarTrabajadoresEnCombos() {
        List<Trabajador> trabajadores = trabajadorDAO.obtenerTodos();

        // Limpiar combos
        cmbTrabajadorSCTR.removeAllItems();
        cmbTrabajadorVidaLey.removeAllItems();

        // Agregar trabajadores a los combos
        for (Trabajador trabajador : trabajadores) {
            cmbTrabajadorSCTR.addItem(trabajador);
            cmbTrabajadorVidaLey.addItem(trabajador);
        }
    }

  private void setupLayout() {
    setLayout(new BorderLayout());

    // ----------- PANEL SCTR (NO SE MODIFICA) -----------
    JPanel panelSCTR = new JPanel(new BorderLayout(10, 10));
    panelSCTR.setBackground(COLOR_FONDO);
    panelSCTR.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    panelSCTR.add(crearFormularioSCTR(), BorderLayout.NORTH);
    panelSCTR.add(new JScrollPane(tablaSCTR), BorderLayout.CENTER);



   // ----------- NUEVO PANEL VIDA LEY (CORREGIDO REAL) -----------
JPanel panelVidaLey = new JPanel(new BorderLayout(10, 10));
panelVidaLey.setBackground(COLOR_FONDO);
panelVidaLey.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

// Parte superior → formulario
panelVidaLey.add(crearFormularioVidaLey(), BorderLayout.NORTH);

// SPLIT 1 (Horizontal): Tabla Vida Ley | Tabla Beneficiarios Reales
JSplitPane splitHorizontal = new JSplitPane(
        JSplitPane.HORIZONTAL_SPLIT,
        new JScrollPane(tablaVidaLey),
        new JScrollPane(tablaBeneficiariosReales)
);
splitHorizontal.setResizeWeight(0.6);

// SPLIT 2 (Vertical): (lo anterior) arriba | (tabla temporal) abajo
JSplitPane splitFinal = new JSplitPane(
        JSplitPane.VERTICAL_SPLIT,
        splitHorizontal,
        new JScrollPane(tablaBeneficiarios)   // BENEFICIARIOS TEMPORALES
);
splitFinal.setResizeWeight(0.7);

// Agregar al panel final
panelVidaLey.add(splitFinal, BorderLayout.CENTER);


    // ----------- AGREGAR PESTAÑAS -----------
    tabbedPane.addTab("Seguro SCTR", panelSCTR);
    tabbedPane.addTab("Seguro Vida Ley", panelVidaLey);

    add(tabbedPane, BorderLayout.CENTER);

    // ----------- TOOLBAR (NO SE MODIFICA) -----------
    add(crearToolBar(), BorderLayout.NORTH);
}


    private JPanel crearFormularioSCTR() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_PRIMARIO, 2),
                "Registro de Seguro SCTR",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                COLOR_TITULOS
        ));

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        fila1.setBackground(COLOR_FONDO);
        fila1.add(createStyledLabel("Trabajador:"));
        fila1.add(cmbTrabajadorSCTR);
        fila1.add(createStyledLabel("Tipo:"));
        fila1.add(cmbTipoSCTR);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        fila2.setBackground(COLOR_FONDO);
        fila2.add(createStyledLabel("Fecha Inicio:"));
        fila2.add(dateInicioSCTR);
        fila2.add(createStyledLabel("Fecha Fin:"));
        fila2.add(dateFinSCTR);
        fila2.add(createStyledLabel("Estado:"));
        fila2.add(cmbEstadoSCTR);

        JButton btnGuardarSCTR = createPrimaryButton("Guardar SCTR");
        btnGuardarSCTR.addActionListener(e -> guardarSCTR());
        fila2.add(btnGuardarSCTR);

        JButton btnBuscarSCTR = createSecondaryButton("Buscar por Trabajador");
        btnBuscarSCTR.addActionListener(e -> buscarSCTRPorTrabajador());
        fila2.add(btnBuscarSCTR);
        
        JButton btnEditarSCTR = createSecondaryButton("Editar Estado");
        btnEditarSCTR.setEnabled(false); // Solo se activa cuando seleccionen algo
        btnEditarSCTR.addActionListener(e -> editarSCTR());
        fila2.add(btnEditarSCTR);
        
        tablaSCTR.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                btnEditarSCTR.setEnabled(tablaSCTR.getSelectedRow() >= 0);
            }
        });
        
        panel.add(fila1);
        panel.add(fila2);

        return panel;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(COLOR_TITULOS);
        return label;
    }

    private JPanel crearFormularioVidaLey() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_PRIMARIO, 2),
                "Registro de Seguro Vida Ley",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                COLOR_TITULOS
        ));

        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        formulario.setBackground(COLOR_FONDO);
        formulario.add(createStyledLabel("Trabajador:"));
        formulario.add(cmbTrabajadorVidaLey);
        formulario.add(createStyledLabel("Fecha Inicio:"));
        formulario.add(dateInicioVidaLey);
        formulario.add(createStyledLabel("Fecha Fin:"));
        formulario.add(dateFinVidaLey);
        formulario.add(createStyledLabel("Estado:"));
        formulario.add(cmbEstadoVidaLey);

        JButton btnGuardarVidaLey = createPrimaryButton("Guardar Vida Ley");
        btnGuardarVidaLey.addActionListener(e -> guardarVidaLey());
        formulario.add(btnGuardarVidaLey);

        JButton btnBuscarVidaLey = createSecondaryButton("Buscar por Trabajador");
        btnBuscarVidaLey.addActionListener(e -> buscarVidaLeyPorTrabajador());
        formulario.add(btnBuscarVidaLey);
        
        JButton btnEditarVidaLey = createSecondaryButton("Editar Estado");
        btnEditarVidaLey.setEnabled(false);
        btnEditarVidaLey.addActionListener(e -> editarVidaLey());
        formulario.add(btnEditarVidaLey);
        
        tablaVidaLey.getSelectionModel().addListSelectionListener(e -> {
    if (!e.getValueIsAdjusting()) {
        btnEditarVidaLey.setEnabled(tablaVidaLey.getSelectedRow() >= 0);
    }
});

        // Panel para gestión de beneficiarios
        JPanel panelBeneficiarios = new JPanel(new BorderLayout());
        panelBeneficiarios.setBackground(COLOR_FONDO);
        panelBeneficiarios.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_PRIMARIO, 2),
                "Beneficiarios",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                COLOR_TITULOS
        ));

        JPanel controlesBeneficiarios = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlesBeneficiarios.setBackground(COLOR_FONDO);
        JButton btnAgregarBeneficiario = createPrimaryButton("+ Agregar Beneficiario");
        btnAgregarBeneficiario.addActionListener(e -> agregarBeneficiario());
        controlesBeneficiarios.add(btnAgregarBeneficiario);

        JButton btnEliminarBeneficiario = createSecondaryButton("- Eliminar Beneficiario");
        btnEliminarBeneficiario.addActionListener(e -> eliminarBeneficiario());
        controlesBeneficiarios.add(btnEliminarBeneficiario);

        JButton btnLimpiarBeneficiarios = createSecondaryButton("Limpiar Lista");
        btnLimpiarBeneficiarios.addActionListener(e -> limpiarBeneficiarios());
        controlesBeneficiarios.add(btnLimpiarBeneficiarios);

        panelBeneficiarios.add(controlesBeneficiarios, BorderLayout.NORTH);
        panelBeneficiarios.add(new JScrollPane(tablaBeneficiarios), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, formulario, panelBeneficiarios);
        split.setResizeWeight(0.3);
        split.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        panel.add(split, BorderLayout.CENTER);

        return panel;
    }

    private JToolBar crearToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(COLOR_PRIMARIO);
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JButton btnTodosSCTR = createToolbarButton("Todos SCTR");
        btnTodosSCTR.addActionListener(e -> {
            try {
                cargarSegurosSCTR();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(rootPane, ex.getMessage(), "Error", HEIGHT);
            }
        });
        toolBar.add(btnTodosSCTR);

        JButton btnActivosSCTR = createToolbarButton("SCTR Activos");
        btnActivosSCTR.addActionListener(e -> cargarSCTRActivos());
        toolBar.add(btnActivosSCTR);

        JButton btnProximosSCTR = createToolbarButton("SCTR Próximos a Vencer");
        btnProximosSCTR.addActionListener(e -> cargarSCTRProximosAVencer());
        toolBar.add(btnProximosSCTR);

        toolBar.addSeparator();

        JButton btnTodosVidaLey = createToolbarButton("Todos Vida Ley");
        btnTodosVidaLey.addActionListener(e -> {
            try {
                cargarSegurosVidaLey();
            } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", HEIGHT);
            }
        });
        toolBar.add(btnTodosVidaLey);

        JButton btnActivosVidaLey = createToolbarButton("Vida Ley Activos");
        btnActivosVidaLey.addActionListener(e -> cargarVidaLeyActivos());
        toolBar.add(btnActivosVidaLey);

        return toolBar;
    }

    private JButton createToolbarButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(Color.WHITE);
        button.setForeground(COLOR_PRIMARIO);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Efecto hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(COLOR_SECUNDARIO);
                button.setForeground(Color.WHITE);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
                button.setForeground(COLOR_PRIMARIO);
            }
        });

        return button;
    }

    // Métodos para SCTR
    private void cargarSegurosSCTR() throws SQLException {
        modeloSCTR.setRowCount(0);
        List<SeguroSCTR> seguros = segurosManager.obtenerTodosSCTR();
        actualizarTablaSCTR(seguros);
    }
    
    private void cargarSCTRActivos() {
        modeloSCTR.setRowCount(0);
        List<SeguroSCTR> seguros = segurosManager.obtenerSCTRActivos();
        actualizarTablaSCTR(seguros);
    }

    private void cargarSCTRProximosAVencer() {
        modeloSCTR.setRowCount(0);
        List<SeguroSCTR> seguros = segurosManager.obtenerSCTRProximosAVencer();
        actualizarTablaSCTR(seguros);
    }

    private void buscarSCTRPorTrabajador() {
        Trabajador trabajadorSeleccionado = (Trabajador) cmbTrabajadorSCTR.getSelectedItem();
        if (trabajadorSeleccionado != null) {
            List<SeguroSCTR> seguros = segurosManager.obtenerSCTRPorTrabajador(trabajadorSeleccionado.getIdTrabajador());
            actualizarTablaSCTR(seguros);
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un trabajador", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarSCTR() {
        try {
            Trabajador trabajador = (Trabajador) cmbTrabajadorSCTR.getSelectedItem();
            if (trabajador == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un trabajador", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int idTrabajador = trabajador.getIdTrabajador();
            String tipo = (String) cmbTipoSCTR.getSelectedItem();
            if (dateInicioSCTR.getDate() == null || dateFinSCTR.getDate() == null) {
    JOptionPane.showMessageDialog(this, "Seleccione ambas fechas");
    return;
}

LocalDate fechaInicio = dateInicioSCTR.getDate()
        .toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

LocalDate fechaFin = dateFinSCTR.getDate()
        .toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            String estado = (String) cmbEstadoSCTR.getSelectedItem();

            int id = segurosManager.registrarSCTR(idTrabajador, tipo, fechaInicio, fechaFin, estado);
            if (id > 0) {
                JOptionPane.showMessageDialog(this, "Seguro SCTR registrado exitosamente");
                limpiarFormularioSCTR();
                cargarSegurosSCTR();
            }else{
            JOptionPane.showMessageDialog(this, "Error: Trabajador con un seguro ya registrado con un estado ACTIVO. " , "Error", JOptionPane.ERROR_MESSAGE);
               
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Métodos para Vida Ley
    private void cargarSegurosVidaLey() throws SQLException {
        modeloVidaLey.setRowCount(0);
        List<SeguroVidaLey> seguros = segurosManager.obtenerTodosVidaLey();
        actualizarTablaVidaLey(seguros);
    }

    private void cargarVidaLeyActivos() {
        modeloVidaLey.setRowCount(0);
        List<SeguroVidaLey> seguros = segurosManager.obtenerVidaLeyActivos();
        actualizarTablaVidaLey(seguros);
    }

    private void buscarVidaLeyPorTrabajador() {
        Trabajador trabajadorSeleccionado = (Trabajador) cmbTrabajadorVidaLey.getSelectedItem();
        if (trabajadorSeleccionado != null) {
            List<SeguroVidaLey> seguros = segurosManager.obtenerVidaLeyPorTrabajador(trabajadorSeleccionado.getIdTrabajador());
            actualizarTablaVidaLey(seguros);

            // Cargar beneficiarios si hay un seguro seleccionado
            if (seguros.size() == 1) {
                cargarBeneficiarios(seguros.get(0).getIdSeguroVidaLey());
            } else {
                limpiarTablaBeneficiarios();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un trabajador", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    
        
    private void guardarVidaLey() {
        try {
            Trabajador trabajador = (Trabajador) cmbTrabajadorVidaLey.getSelectedItem();
            if (trabajador == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un trabajador", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar beneficiarios
            if (!validarBeneficiarios()) {
                return;
            }

            if (dateInicioVidaLey.getDate() == null || dateFinVidaLey.getDate() == null) {
    JOptionPane.showMessageDialog(this, "Seleccione ambas fechas");
    return;
}

LocalDate fechaInicio = dateInicioVidaLey.getDate()
        .toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

LocalDate fechaFin = dateFinVidaLey.getDate()
        .toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            String estado = (String) cmbEstadoVidaLey.getSelectedItem();

            int idSeguro = segurosManager.registrarVidaLey(
                    trabajador.getIdTrabajador(), fechaInicio, fechaFin, estado, beneficiariosTemporales);

            if (idSeguro > 0) {
                JOptionPane.showMessageDialog(this, "Seguro Vida Ley registrado exitosamente");
                limpiarFormularioVidaLey();
                cargarSegurosVidaLey();
            }else{
                JOptionPane.showMessageDialog(this, "Error: Trabajador con un seguro ya registrado con un estado ACTIVO" , "Error", JOptionPane.ERROR_MESSAGE);


            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarBeneficiario() {
        BeneficiarioDialog dialog = new BeneficiarioDialog(this);
        dialog.setVisible(true);

        if (dialog.isAceptado()) {
            Beneficiario beneficiario = dialog.getBeneficiario();
            beneficiariosTemporales.add(beneficiario);
            actualizarTablaBeneficiarios();
        }
    }

    private void eliminarBeneficiario() {
        int selectedRow = tablaBeneficiarios.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < beneficiariosTemporales.size()) {
            beneficiariosTemporales.remove(selectedRow);
            actualizarTablaBeneficiarios();
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un beneficiario para eliminar", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarBeneficiarios() {
        beneficiariosTemporales.clear();
        actualizarTablaBeneficiarios();
    }

    private boolean validarBeneficiarios() {
        if (beneficiariosTemporales.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe agregar al menos un beneficiario", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        double totalPorcentaje = 0;
        for (Beneficiario b : beneficiariosTemporales) {
            totalPorcentaje += b.getPorcentaje();
        }

        if (Math.abs(totalPorcentaje - 100.0) > 0.01) {
            JOptionPane.showMessageDialog(this,
                    "La suma de porcentajes debe ser 100%. Actual: " + totalPorcentaje + "%",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private void actualizarTablaBeneficiarios() {
        modeloBeneficiarios.setRowCount(0);
        for (Beneficiario beneficiario : beneficiariosTemporales) {
            modeloBeneficiarios.addRow(new Object[]{
                beneficiario.getDni(),
                beneficiario.getNombres(),
                beneficiario.getApellidos(),
                beneficiario.getParentesco(),
                beneficiario.getPorcentaje() + "%"
                    
                
            });
        }
    }

    private void cargarBeneficiarios(int idSeguroVidaLey) {
    limpiarTablaBeneficiarios();

    // Aquí sí usas el manager que ya existe en la clase
    List<Beneficiario> lista = segurosManager.obtenerBeneficiariosPorSeguro(idSeguroVidaLey);

    if (lista == null || lista.isEmpty()) return;

    for (Beneficiario b : lista) {
        modeloBeneficiarios.addRow(new Object[]{
                b.getDni(),
                b.getNombres(),
                b.getApellidos(),
                b.getParentesco(),
                b.getPorcentaje()
        });
    }
}

    private void limpiarTablaBeneficiarios() {
        beneficiariosTemporales.clear();
        modeloBeneficiarios.setRowCount(0);
    }

    // Métodos utilitarios
private void actualizarTablaSCTR(List<SeguroSCTR> seguros) {
    modeloSCTR.setRowCount(0);

    for (SeguroSCTR seguro : seguros) {
        Trabajador trabajador = trabajadorDAO.buscarPorId(seguro.getIdTrabajador());
        String nombreTrabajador = trabajador != null
                ? trabajador.getNombres() + " " + trabajador.getApellidos()
                : "N/A";

        Long dias = seguro.getFechaFin() != null
                ? seguro.diasHastaVencimiento()
                : null;

        modeloSCTR.addRow(new Object[]{
                seguro.getIdSeguroSctr(),
                seguro.getIdTrabajador(),
                nombreTrabajador,
                seguro.getTipoSctr(),
                seguro.getFechaInicio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                seguro.getFechaFin() != null
                        ? seguro.getFechaFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : "N/A",
                seguro.getEstado(),
                dias
        });
    }

    // Renderer igual que EMO
    tablaSCTR.getColumnModel()
            .getColumn(7)
            .setCellRenderer(new DiasRestantesRenderer());
}


 private void actualizarTablaVidaLey(List<SeguroVidaLey> seguros) {
    modeloVidaLey.setRowCount(0);

    for (SeguroVidaLey seguro : seguros) {
        Trabajador trabajador = trabajadorDAO.buscarPorId(seguro.getIdTrabajador());
        String nombreTrabajador = trabajador != null
                ? trabajador.getNombres() + " " + trabajador.getApellidos()
                : "N/A";

        Long dias = seguro.getFechaFin() != null
                ? seguro.diasHastaVencimiento()
                : null;

        modeloVidaLey.addRow(new Object[]{
                seguro.getIdSeguroVidaLey(),
                seguro.getIdTrabajador(),
                nombreTrabajador,
                seguro.getFechaInicio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                seguro.getFechaFin() != null
                        ? seguro.getFechaFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : "N/A",
                seguro.getEstado(),
                dias
        });
    }

    tablaVidaLey.getColumnModel()
            .getColumn(6)
            .setCellRenderer(new DiasRestantesRenderer());
}

    
    private LocalDate parseFecha(String fechaStr) throws Exception {
        try {
            String[] partes = fechaStr.split("/");
            if (partes.length != 3) {
                throw new Exception("Formato de fecha inválido. Use dd/mm/aaaa");
            }

            int dia = Integer.parseInt(partes[0]);
            int mes = Integer.parseInt(partes[1]);
            int anio = Integer.parseInt(partes[2]);

            return LocalDate.of(anio, mes, dia);
        } catch (Exception e) {
            throw new Exception("Formato de fecha inválido. Use dd/mm/aaaa");
        }
    }

  private class DiasRestantesRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value,
            boolean isSelected, boolean hasFocus,
            int row, int column) {

        Component c = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);

        if (!isSelected && value instanceof Long) {
            long dias = (Long) value;

            if (dias < 0) {
                // 🔴 VENCIDO
                c.setBackground(new Color(255, 180, 180));
            } else if (dias <= 7) {
                // 🔴 CRÍTICO (1 semana)
                c.setBackground(new Color(255, 100, 100));
            } else if (dias <= 15) {
                // 🟠 ALERTA
                c.setBackground(new Color(255, 200, 120));
            } else if (dias <= 30) {
                // 🟡 PRÓXIMO (1 mes)
                c.setBackground(new Color(255, 255, 180));
            } else {
                // NORMAL
                c.setBackground(table.getBackground());
            }
        }

        return c;
    }
}

    private void limpiarFormularioSCTR() {
        cmbTrabajadorSCTR.setSelectedIndex(-1);
        dateInicioSCTR.setDate(new Date());
dateFinSCTR.setDate(Date.from(
        LocalDate.now().plusYears(1)
        .atStartOfDay(ZoneId.systemDefault()).toInstant()
));

        cmbTipoSCTR.setSelectedIndex(0);
        cmbEstadoSCTR.setSelectedIndex(0);
    }

   private void limpiarFormularioVidaLey() {
    cmbTrabajadorVidaLey.setSelectedIndex(-1);

    dateInicioVidaLey.setDate(new Date());
    dateFinVidaLey.setDate(Date.from(
            LocalDate.now().plusYears(1)
                    .atStartOfDay(ZoneId.systemDefault()).toInstant()
    ));

    cmbEstadoVidaLey.setSelectedIndex(0);
    limpiarTablaBeneficiarios();
}

}



class BeneficiarioDialog extends JDialog {

    // Colores para el diseño
    private final Color COLOR_PRIMARIO = new Color(41, 128, 185);
    private final Color COLOR_BOTONES = new Color(46, 204, 113);
    private final Color COLOR_BOTONES_SEC = new Color(241, 196, 15);
    private final Color COLOR_TITULOS = new Color(44, 62, 80);
    private final Color COLOR_FONDO = new Color(245, 245, 245);

    private JTextField txtDni;
    private JTextField txtNombres;
    private JTextField txtApellidos;
    private JTextField txtParentesco;
    private JSpinner spnPorcentaje;
    private boolean aceptado = false;
    private Beneficiario beneficiario;

    public BeneficiarioDialog(JFrame parent) {
        super(parent, "Agregar Beneficiario", true);
        setSize(400, 250);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(COLOR_FONDO);
        setLayout(new GridLayout(5, 2, 10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Componentes        
        add(createStyledLabel("DNI:"));
        txtDni = createStyledTextField();
        add(txtDni);
        
        add(createStyledLabel("Nombres:"));
        txtNombres = createStyledTextField();
        add(txtNombres);

        add(createStyledLabel("Apellidos:"));
        txtApellidos = createStyledTextField();
        add(txtApellidos);

        add(createStyledLabel("Parentesco:"));
        txtParentesco = createStyledTextField();
        add(txtParentesco);

        add(createStyledLabel("Porcentaje (%):"));
        spnPorcentaje = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100.0, 1.0));
        styleSpinner(spnPorcentaje);
        add(spnPorcentaje);

        // Botones
        JButton btnAceptar = createPrimaryButton("Aceptar");
        btnAceptar.addActionListener(e -> aceptar());
        add(btnAceptar);

        JButton btnCancelar = createSecondaryButton("Cancelar");
        btnCancelar.addActionListener(e -> cancelar());
        add(btnCancelar);
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(COLOR_TITULOS);
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField textField = new JTextField();
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return textField;
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        spinner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(COLOR_BOTONES);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(COLOR_BOTONES.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(COLOR_BOTONES);
            }
        });

        return button;
    }




    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(COLOR_BOTONES_SEC);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(COLOR_BOTONES_SEC.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(COLOR_BOTONES_SEC);
            }
        });

        return button;
    }

    private void aceptar() {
        if (validarCampos()) {
            beneficiario = new Beneficiario();
            Logger.info("Info TxTDni: " + txtDni);
            beneficiario.setDni(txtDni.getText().trim());
            Logger.info("Dni Model: " + beneficiario.getDni());
            beneficiario.setNombres(txtNombres.getText().trim());
            beneficiario.setApellidos(txtApellidos.getText().trim());
            beneficiario.setParentesco(txtParentesco.getText().trim());
            beneficiario.setPorcentaje((Double) spnPorcentaje.getValue());
            aceptado = true;
            dispose();
        }
    }

    private void cancelar() {
        aceptado = false;
        dispose();
    }

    private boolean validarCampos() {
        if(txtDni.getText().isEmpty()){
            JOptionPane.showMessageDialog(this, "Ingrese el DNI del beneficiario");
            return false;
        }
        
        if(txtDni.getText().length() > 8 || txtDni.getText().length() < 8 ){
            JOptionPane.showMessageDialog(this, "Ingrese la cantidad correcta de dígitos del DNI (8 dígitos)");
            return false;
        }
        
        if(!txtDni.getText().matches("\\d+")){
            JOptionPane.showMessageDialog(this, "El DNI solo debe contener números");
            return false;
        }
        
        if (txtNombres.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese los nombres del beneficiario");
            return false;
        }
        if (txtApellidos.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese los apellidos del beneficiario");
            return false;
        }
        if (txtParentesco.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el parentesco");
            return false;
        }
        double porcentaje = (Double) spnPorcentaje.getValue();
        if (porcentaje <= 0) {
            JOptionPane.showMessageDialog(this, "El porcentaje debe ser mayor a 0");
            return false;
        }
        return true;
    }

    public boolean isAceptado() {
        return aceptado;
    }

    public Beneficiario getBeneficiario() {
        return beneficiario;
    }
    


    
}
    