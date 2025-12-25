package com.winsan.ui;

import com.toedter.calendar.JDateChooser;
import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.EMO;
import com.winsan.model.Trabajador;
import com.winsan.service.EMOManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Formulario Swing para gestionar Exámenes Médicos Ocupacionales (EMOs).
 */
public class EMOForm extends JFrame {
    private EMOManager emoManager;
    private TrabajadorDAO trabajadorDAO;
    private JTable tablaEMOs;
    private DefaultTableModel tableModel;
    private JComboBox<Trabajador> cbTrabajadores;
    private JDateChooser dcFechaExamen;
    private JComboBox<String> cbEstado;
    private JTextField tfRestricciones;
    private JLabel lblFechaVencimiento;

    // Colores para la interfaz
    private final Color COLOR_PRIMARIO = new Color(0, 102, 204);
    private final Color COLOR_SECUNDARIO = new Color(240, 240, 240);
    private final Color COLOR_TITULO = new Color(70, 70, 70);
    private final Color COLOR_BORDE = new Color(200, 200, 200);

    public EMOForm() {
        this.emoManager = new EMOManager();
        this.trabajadorDAO = new TrabajadorDAO();
        
        initComponents();
        cargarTrabajadores();
        cargarEMOs();
    }

    private void initComponents() {
        setTitle("Gestión de Exámenes Médicos Ocupacionales");
         setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximizar ventana
        setMinimumSize(new Dimension(800, 600)); // Tamaño mínimo para buena usabilidad
        setLocationRelativeTo(null); // Centrar en pantalla

        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelPrincipal.setBackground(Color.WHITE);

        // Panel de formulario
        JPanel panelFormulario = new JPanel(new GridLayout(5, 2, 5, 5));
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE), 
                "Datos del Examen Médico", 
                0, 0, 
                new Font("SansSerif", Font.BOLD, 12), 
                COLOR_TITULO));
        
        // Etiquetas con estilo consistente
        JLabel lblTrabajador = crearEtiqueta("Trabajador:");
        panelFormulario.add(lblTrabajador);
        
        cbTrabajadores = new JComboBox<>();
        cbTrabajadores.setRenderer(new TrabajadorComboBoxRenderer());
        panelFormulario.add(cbTrabajadores);

        panelFormulario.add(crearEtiqueta("Fecha de Examen:"));
        dcFechaExamen = new JDateChooser();
        dcFechaExamen.setDate(new java.util.Date());
        panelFormulario.add(dcFechaExamen);

        panelFormulario.add(crearEtiqueta("Estado:"));
        cbEstado = new JComboBox<>(new String[]{
            EMO.ESTADO_APTO, 
            EMO.ESTADO_NO_APTO, 
            EMO.ESTADO_CON_RESTRICCION
        });
        panelFormulario.add(cbEstado);

        panelFormulario.add(crearEtiqueta("Restricciones:"));
        tfRestricciones = new JTextField();
        panelFormulario.add(tfRestricciones);

        panelFormulario.add(crearEtiqueta("Fecha de Vencimiento:"));
        lblFechaVencimiento = new JLabel();
        lblFechaVencimiento.setForeground(COLOR_PRIMARIO);
        lblFechaVencimiento.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelFormulario.add(lblFechaVencimiento);

        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.setBackground(Color.WHITE);
        panelBotones.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        JButton btnRegistrar = crearBotonPrimario("Registrar EMO");
        JButton btnLimpiar = crearBotonSecundario("Limpiar");
        
        btnRegistrar.addActionListener(e -> registrarEMO());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnLimpiar);

        // Panel norte (formulario + botones)
        JPanel panelNorte = new JPanel(new BorderLayout());
        panelNorte.setBackground(Color.WHITE);
        panelNorte.setBorder(new EmptyBorder(0, 0, 10, 0));
        panelNorte.add(panelFormulario, BorderLayout.CENTER);
        panelNorte.add(panelBotones, BorderLayout.SOUTH);

        // Tabla de EMOs
        String[] columnNames = {"ID", "Trabajador", "Fecha Examen", "Fecha Vencimiento", "Estado", "Restricciones", "Días Restantes"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaEMOs = new JTable(tableModel);
        tablaEMOs.setRowHeight(25);
        tablaEMOs.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaEMOs.getTableHeader().setBackground(COLOR_PRIMARIO);
        tablaEMOs.getTableHeader().setForeground(Color.WHITE);
        tablaEMOs.getColumnModel().getColumn(6).setCellRenderer(new DiasRestantesRenderer());
        
        JScrollPane scrollPane = new JScrollPane(tablaEMOs);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE), 
                "Lista de Exámenes Médicos", 
                0, 0, 
                new Font("SansSerif", Font.BOLD, 12), 
                COLOR_TITULO));

        // Agregar componentes al panel principal
        panelPrincipal.add(panelNorte, BorderLayout.NORTH);
        panelPrincipal.add(scrollPane, BorderLayout.CENTER);

        add(panelPrincipal);

        // Listeners
        dcFechaExamen.addPropertyChangeListener(e -> actualizarFechaVencimiento());
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(COLOR_TITULO);
        return label;
    }
    
    private JButton crearBotonPrimario(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setBackground(COLOR_PRIMARIO);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        return boton;
    }
    
    private JButton crearBotonSecundario(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("SansSerif", Font.PLAIN, 12));
        boton.setBackground(COLOR_SECUNDARIO);
        boton.setForeground(COLOR_TITULO);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        return boton;
    }

    private void cargarTrabajadores() {
        List<Trabajador> trabajadores = trabajadorDAO.obtenerActivos();
        cbTrabajadores.removeAllItems();
        for (Trabajador trabajador : trabajadores) {
            cbTrabajadores.addItem(trabajador);
        }
    }

    private void cargarEMOs() {
        tableModel.setRowCount(0);
        List<EMO> emos = emoManager.obtenerTodosEMOs();
        
        for (EMO emo : emos) {
            Trabajador trabajador = trabajadorDAO.buscarPorId(emo.getIdTrabajador());
            String nombreTrabajador = trabajador != null ? 
                trabajador.getNombreCompleto() : "Desconocido";
            
            long diasRestantes = emo.diasHastaVencimiento();
            
            tableModel.addRow(new Object[]{
                emo.getIdEmo(),
                nombreTrabajador,
                emo.getFechaExamen(),
                emo.getFechaVencimiento(),
                emo.getEstado(),
                emo.getRestricciones(),
                diasRestantes
            });
        }
    }

    private void actualizarFechaVencimiento() {
        if (dcFechaExamen.getDate() != null) {
            LocalDate fechaExamen = LocalDate.ofInstant(
                dcFechaExamen.getDate().toInstant(), 
                java.time.ZoneId.systemDefault()
            );
            LocalDate fechaVencimiento = emoManager.calcularFechaVencimiento(fechaExamen);
            lblFechaVencimiento.setText(fechaVencimiento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
    }

    private void registrarEMO() {
        if (cbTrabajadores.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un trabajador", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (dcFechaExamen.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una fecha de examen", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Trabajador trabajador = (Trabajador) cbTrabajadores.getSelectedItem();
        LocalDate fechaExamen = LocalDate.ofInstant(
            dcFechaExamen.getDate().toInstant(), 
            java.time.ZoneId.systemDefault()
        );
        String estado = (String) cbEstado.getSelectedItem();
        String restricciones = tfRestricciones.getText();
        
        int resultado = emoManager.registrarEMO(
            trabajador.getIdTrabajador(), 
            fechaExamen, 
            estado, 
            restricciones
        );
        
        if (resultado > 0) {
            JOptionPane.showMessageDialog(this, "EMO registrado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarEMOs();
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar EMO", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        if (cbTrabajadores.getItemCount() > 0) {
            cbTrabajadores.setSelectedIndex(0);
        }
        dcFechaExamen.setDate(new java.util.Date());
        cbEstado.setSelectedIndex(0);
        tfRestricciones.setText("");
        actualizarFechaVencimiento();
    }

    /**
     * Renderer personalizado para el ComboBox de Trabajadores
     * Muestra el código y nombre de forma ordenada
     */
    private class TrabajadorComboBoxRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, 
                int index, boolean isSelected, boolean cellHasFocus) {
            
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof Trabajador) {
                Trabajador trabajador = (Trabajador) value;
                setText(String.format("%s - %s", trabajador.getIdTrabajador(), trabajador.getNombreCompleto()));
            }
            
            if (isSelected) {
                setBackground(COLOR_PRIMARIO);
                setForeground(Color.WHITE);
            } else {
                setBackground(Color.WHITE);
                setForeground(COLOR_TITULO);
            }
            
            setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            setFont(new Font("SansSerif", Font.PLAIN, 12));
            
            return this;
        }
    }

    /**
     * Renderer personalizado para colorear las filas según los días restantes
     */
    private class DiasRestantesRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, 
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                try {
                    long diasRestantes = (Long) value;
                    
                    if (diasRestantes < 0) {
                        c.setBackground(new Color(255, 200, 200)); // Rojo claro - Vencido
                    } else if (diasRestantes <= 30) {
                        c.setBackground(new Color(255, 255, 200)); // Amarillo - Próximo a vencer
                    } else {
                        c.setBackground(table.getBackground()); // Normal
                    }
                } catch (Exception e) {
                    c.setBackground(table.getBackground());
                }
            }
            
            return c;
        }
    }

    
}