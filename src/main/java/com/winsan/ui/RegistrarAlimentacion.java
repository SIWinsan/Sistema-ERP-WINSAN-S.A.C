package com.winsan.ui;

import com.winsan.model.Alimentacion;
import com.winsan.model.Trabajador;
import com.winsan.service.AlimentacionManager;
import com.winsan.dao.TrabajadorDAO;
import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**

* Versión minimalista y agradable visualmente de RegistrarAlimentacion.
* Mantiene exactamente la misma funcionalidad que tu clase original
* (mismos métodos, manager y DAO), pero con una apariencia clara, moderna
* y compacta para el GUI.
  */
  public class RegistrarAlimentacion extends JFrame {
  // Formulario
  private JComboBox<Trabajador> cmbTrabajador;
  private JDateChooser dateChooser;
  private JComboBox<String> cmbTipoComida;
  private JComboBox<String> cmbProveedor;
  private JTextField txtCosto;
  private JButton btnRegistrar;
  private JButton btnCancelar;

  // Historial
  private JComboBox<String> cmbFiltro;
  private JDateChooser dateInicioChooser;
  private JDateChooser dateFinChooser;
  private JButton btnBuscar;
  private JTable tablaHistorial;
  private DefaultTableModel tableModel;

  private AlimentacionManager alimentacionManager;
  private TrabajadorDAO trabajadorDAO;

  // Estética minimalista
  private final Color BG = new Color(250, 251, 253);
  private final Color PRIMARY = new Color(35, 108, 193);
  private final Color ACCENT = new Color(64, 160, 255);
  private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
  private final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
  private final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 13);

  public RegistrarAlimentacion() {
  this.alimentacionManager = new AlimentacionManager();
  this.trabajadorDAO = new TrabajadorDAO();


   initComponents();
   cargarTrabajadores();
   cargarHistorialCompleto();
   setLocationRelativeTo(null);
   setVisible(true);


  }

  private void initComponents() {
  setTitle("Registro y Historial de Alimentación");
  setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
  setMinimumSize(new Dimension(900, 650));
  setExtendedState(JFrame.MAXIMIZED_BOTH);
  getContentPane().setBackground(BG);
  setLayout(new BorderLayout(12, 12));

  
   // Header simple
   JPanel header = new JPanel(new BorderLayout());
   header.setBackground(BG);
   header.setBorder(new EmptyBorder(12, 16, 0, 16));
   JLabel title = new JLabel("Registro y Historial de Alimentación");
   title.setFont(TITLE_FONT);
   title.setForeground(PRIMARY);
   header.add(title, BorderLayout.WEST);
   add(header, BorderLayout.NORTH);

   // Main split: izquierda registro - derecha historial
   JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, crearPanelRegistroMinimal(), crearPanelHistorialMinimal());
   split.setResizeWeight(0.35);
   split.setDividerSize(6);
   split.setBorder(null);
   add(split, BorderLayout.CENTER);
 

  }

  private JPanel crearPanelRegistroMinimal() {
  JPanel panel = new JPanel(new BorderLayout(10, 10));
  panel.setBackground(BG);
  panel.setBorder(new EmptyBorder(20, 20, 20, 20));

  
   // Card-like container
   JPanel card = new JPanel();
   card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
   card.setBackground(Color.WHITE);
   card.setBorder(BorderFactory.createCompoundBorder(
           BorderFactory.createLineBorder(new Color(230,230,230)),
           new EmptyBorder(18, 18, 18, 18)
   ));

   JLabel lbl = new JLabel("Registro");
   lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
   lbl.setForeground(PRIMARY);
   lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
   card.add(lbl);
   card.add(Box.createRigidArea(new Dimension(0, 10)));

   JPanel form = new JPanel();
   form.setBackground(Color.WHITE);
   form.setLayout(new GridBagLayout());
   GridBagConstraints gbc = new GridBagConstraints();
   gbc.insets = new Insets(8,8,8,8);
   gbc.fill = GridBagConstraints.HORIZONTAL;
   gbc.anchor = GridBagConstraints.WEST;

   // Trabajador
   gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
   form.add(crearLabelSmall("Trabajador"), gbc);
   gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.65;
   cmbTrabajador = createStyledComboBoxTrabajador();
   form.add(cmbTrabajador, gbc);

   // Fecha
   gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
   form.add(crearLabelSmall("Fecha"), gbc);
   gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.65;
   dateChooser = new JDateChooser();
   dateChooser.setDate(java.util.Calendar.getInstance().getTime());
   styleDateChooserMinimal(dateChooser);
   form.add(dateChooser, gbc);

   // Tipo comida
   gbc.gridx = 0; gbc.gridy = 2;
   form.add(crearLabelSmall("Tipo de comida"), gbc);
   gbc.gridx = 1; gbc.gridy = 2;
   cmbTipoComida = createStyledComboBox(new String[]{
           Alimentacion.TIPO_DESAYUNO,
           Alimentacion.TIPO_ALMUERZO,
           Alimentacion.TIPO_CENA
   });
   form.add(cmbTipoComida, gbc);

   // Proveedor
   gbc.gridx = 0; gbc.gridy = 3;
   form.add(crearLabelSmall("Proveedor"), gbc);
   gbc.gridx = 1; gbc.gridy = 3;
   cmbProveedor = createStyledComboBox(new String[]{
           Alimentacion.PROVEEDOR_HABITUAL,
           Alimentacion.PROVEEDOR_EXTERNO
   });
   form.add(cmbProveedor, gbc);

   // Costo
   gbc.gridx = 0; gbc.gridy = 4;
   form.add(crearLabelSmall("Costo (S/)"), gbc);
   gbc.gridx = 1; gbc.gridy = 4;
   txtCosto = new JTextField();
   txtCosto.setFont(LABEL_FONT);
   txtCosto.setBorder(BorderFactory.createCompoundBorder(
           BorderFactory.createLineBorder(new Color(230,230,230)),
           BorderFactory.createEmptyBorder(6,8,6,8)
   ));
   form.add(txtCosto, gbc);

   card.add(form);
   card.add(Box.createRigidArea(new Dimension(0, 14)));

   // Buttons
   JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
   botones.setBackground(Color.WHITE);
   btnRegistrar = createPrimaryButton("Registrar");
   btnRegistrar.addActionListener((ActionEvent e) -> registrarAlimentacion());
   btnCancelar = createSecondaryButton("Cancelar");
   btnCancelar.addActionListener(e -> dispose());
   botones.add(btnRegistrar);
   botones.add(btnCancelar);

   card.add(botones);

   panel.add(card, BorderLayout.NORTH);
   return panel;
  

  }

  private JPanel crearPanelHistorialMinimal() {
  JPanel panel = new JPanel(new BorderLayout(12,12));
  panel.setBackground(BG);
  panel.setBorder(new EmptyBorder(20, 20, 20, 20));

  
   // Card for filters
   JPanel cardFiltros = new JPanel(new GridBagLayout());
   cardFiltros.setBackground(Color.WHITE);
   cardFiltros.setBorder(BorderFactory.createCompoundBorder(
           BorderFactory.createLineBorder(new Color(230,230,230)),
           new EmptyBorder(12,12,12,12)
   ));

   GridBagConstraints gbc = new GridBagConstraints();
   gbc.insets = new Insets(6,6,6,6);
   gbc.anchor = GridBagConstraints.WEST;
   gbc.fill = GridBagConstraints.HORIZONTAL;

   JLabel lblFilt = new JLabel("Filtros");
   lblFilt.setFont(new Font("Segoe UI", Font.BOLD, 14));
   lblFilt.setForeground(PRIMARY);
   lblFilt.setHorizontalAlignment(SwingConstants.LEFT);
   lblFilt.setBorder(new EmptyBorder(0,0,6,0));
   gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=3;
   cardFiltros.add(lblFilt, gbc);

   gbc.gridwidth=1;
   gbc.gridx=0; gbc.gridy=1; gbc.weightx=0.25;
   cardFiltros.add(crearLabelSmall("Período"), gbc);
   gbc.gridx=1; gbc.gridy=1; gbc.weightx=0.45;
   cmbFiltro = createStyledComboBox(new String[]{"Hoy", "Esta semana", "Este mes", "Este año", "Rango personalizado"});
   cardFiltros.add(cmbFiltro, gbc);

   gbc.gridx=2; gbc.gridy=1; gbc.weightx=0.30;
   btnBuscar = createAccentButton("Buscar");
   btnBuscar.addActionListener(e -> buscarHistorial());
   cardFiltros.add(btnBuscar, gbc);

   gbc.gridx=0; gbc.gridy=2;
   cardFiltros.add(crearLabelSmall("Fecha inicio"), gbc);
   gbc.gridx=1; gbc.gridy=2;
   dateInicioChooser = new JDateChooser();
   styleDateChooserMinimal(dateInicioChooser);
   dateInicioChooser.setEnabled(false);
   cardFiltros.add(dateInicioChooser, gbc);

   gbc.gridx=0; gbc.gridy=3;
   cardFiltros.add(crearLabelSmall("Fecha fin"), gbc);
   gbc.gridx=1; gbc.gridy=3;
   dateFinChooser = new JDateChooser();
   styleDateChooserMinimal(dateFinChooser);
   dateFinChooser.setEnabled(false);
   cardFiltros.add(dateFinChooser, gbc);

   // Listener filtro rango
   cmbFiltro.addActionListener(e -> habilitarRangoFechas());

   panel.add(cardFiltros, BorderLayout.NORTH);

   // Tabla en card
   String[] columnNames = {"Fecha", "DNI", "Trabajador", "Tipo", "Proveedor", "Costo (S/)", "ID"};
   tableModel = new DefaultTableModel(columnNames, 0) {
       @Override public boolean isCellEditable(int row, int column) { return false; }
   };
   tablaHistorial = new JTable(tableModel);
   tablaHistorial.setFont(LABEL_FONT);
   tablaHistorial.setRowHeight(28);
   tablaHistorial.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
   tablaHistorial.getTableHeader().setBackground(new Color(245,245,245));
   tablaHistorial.getTableHeader().setForeground(PRIMARY);

   // Ocultar columna ID
   tablaHistorial.getColumnModel().getColumn(6).setMinWidth(0);
   tablaHistorial.getColumnModel().getColumn(6).setMaxWidth(0);

   // Renderer costo
   tablaHistorial.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer(){
       @Override public void setValue(Object value) {
           if (value instanceof Number) {
               setHorizontalAlignment(SwingConstants.RIGHT);
               setText(String.format("S/ %.2f", ((Number) value).doubleValue()));
           } else {
               super.setValue(value);
           }
       }
   });

   // Resumen row renderer
   tablaHistorial.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
       private final Color resumenBg = new Color(245, 250, 255);
       private final Font resumenFont = new Font("Segoe UI", Font.BOLD, 13);
       @Override
       public Component getTableCellRendererComponent(JTable table, Object value,
                                                      boolean isSelected, boolean hasFocus,
                                                      int row, int column) {
           Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
           if (row == table.getRowCount() - 1) {
               c.setBackground(resumenBg);
               c.setFont(resumenFont);
               if (column == 5) setHorizontalAlignment(SwingConstants.RIGHT);
               else setHorizontalAlignment(SwingConstants.CENTER);
           } else {
               c.setBackground(Color.WHITE);
               c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
               setHorizontalAlignment(SwingConstants.LEFT);
           }
           return c;
       }
   });

   JScrollPane scroll = new JScrollPane(tablaHistorial);
   scroll.setBorder(BorderFactory.createCompoundBorder(
           BorderFactory.createLineBorder(new Color(230,230,230)),
           new EmptyBorder(8,8,8,8)
   ));

   panel.add(scroll, BorderLayout.CENTER);

   return panel;
 
  }

  /* ----------------------
  Helpers visuales y factories
  ---------------------- */

  private JLabel crearLabelSmall(String text) {
  JLabel l = new JLabel(text);
  l.setFont(LABEL_FONT);
  l.setForeground(new Color(70,70,70));
  return l;
  }

  private JComboBox<String> createStyledComboBox(String[] items) {
  JComboBox<String> combo = new JComboBox<>(items);
  combo.setFont(LABEL_FONT);
  combo.setBackground(Color.WHITE);
  combo.setBorder(BorderFactory.createCompoundBorder(
  BorderFactory.createLineBorder(new Color(230,230,230)),
  BorderFactory.createEmptyBorder(6,8,6,8)
  ));
  return combo;
  }

  private JComboBox<Trabajador> createStyledComboBoxTrabajador() {
  JComboBox<Trabajador> combo = new JComboBox<>();
  combo.setFont(LABEL_FONT);
  combo.setBackground(Color.WHITE);
  combo.setBorder(BorderFactory.createCompoundBorder(
  BorderFactory.createLineBorder(new Color(230,230,230)),
  BorderFactory.createEmptyBorder(6,8,6,8)
  ));

 
   // Renderer minimalista: muestra todos los campos con buen formato, sin tocar la clase Trabajador
   combo.setRenderer(new DefaultListCellRenderer() {
       @Override
       public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
           super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
           if (value instanceof Trabajador) {
               Trabajador t = (Trabajador) value;
               // Ajusta los getters según tu clase Trabajador (getNombreCompleto/getDni/etc.)
               String nombres = (t.getNombreCompleto() != null ? t.getNombreCompleto() : (t.getNombres() != null ? t.getNombres() + " " + t.getApellidos() : "Trabajador"));
               String texto = String.format("%s  •  DNI: %s  •  ID: %d", nombres, t.getDni(), t.getIdTrabajador());
               setText(texto);
           }
           if (isSelected) {
               setBackground(ACCENT);
               setForeground(Color.WHITE);
           } else {
               setBackground(Color.WHITE);
               setForeground(Color.BLACK);
           }
           return this;
       }
   });

   return combo;
 

  }

  private void styleDateChooserMinimal(JDateChooser chooser) {
  chooser.setBackground(Color.WHITE);
  chooser.setFont(LABEL_FONT);
  chooser.setBorder(BorderFactory.createCompoundBorder(
  BorderFactory.createLineBorder(new Color(230,230,230)),
  BorderFactory.createEmptyBorder(6,6,6,6)
  ));
  }

  private JButton createPrimaryButton(String text) {
  JButton b = new JButton(text);
  b.setFont(BUTTON_FONT);
  b.setBackground(PRIMARY);
  b.setForeground(Color.WHITE);
  b.setFocusPainted(false);
  b.setCursor(new Cursor(Cursor.HAND_CURSOR));
  b.setBorder(BorderFactory.createEmptyBorder(8,14,8,14));
  return b;
  }

  private JButton createSecondaryButton(String text) {
  JButton b = new JButton(text);
  b.setFont(BUTTON_FONT);
  b.setBackground(new Color(220,220,220));
  b.setForeground(new Color(60,60,60));
  b.setFocusPainted(false);
  b.setCursor(new Cursor(Cursor.HAND_CURSOR));
  b.setBorder(BorderFactory.createEmptyBorder(8,14,8,14));
  return b;
  }

  private JButton createAccentButton(String text) {
  JButton b = new JButton(text);
  b.setFont(BUTTON_FONT);
  b.setBackground(ACCENT);
  b.setForeground(Color.WHITE);
  b.setFocusPainted(false);
  b.setCursor(new Cursor(Cursor.HAND_CURSOR));
  b.setBorder(BorderFactory.createEmptyBorder(8,14,8,14));
  return b;
  }

  /* ----------------------
  Lógica y comportamiento (sin cambios significativos)
  ---------------------- */

  private void habilitarRangoFechas() {
  boolean habilitar = cmbFiltro.getSelectedItem().equals("Rango personalizado");
  dateInicioChooser.setEnabled(habilitar);
  dateFinChooser.setEnabled(habilitar);
  }

  private void buscarHistorial() {
  String filtro = (String) cmbFiltro.getSelectedItem();
  LocalDate fechaInicio = null;
  LocalDate fechaFin = null;

 
   LocalDate hoy = LocalDate.now();

   switch (filtro) {
       case "Hoy":
           fechaInicio = hoy;
           fechaFin = hoy;
           break;
       case "Esta semana":
           fechaInicio = hoy.minusDays(hoy.getDayOfWeek().getValue() - 1);
           fechaFin = hoy;
           break;
       case "Este mes":
           YearMonth mesActual = YearMonth.now();
           fechaInicio = mesActual.atDay(1);
           fechaFin = mesActual.atEndOfMonth();
           break;
       case "Este año":
           fechaInicio = LocalDate.of(hoy.getYear(), 1, 1);
           fechaFin = LocalDate.of(hoy.getYear(), 12, 31);
           break;
       case "Rango personalizado":
           if (dateInicioChooser.getDate() == null || dateFinChooser.getDate() == null) {
               JOptionPane.showMessageDialog(this, "Seleccione ambas fechas para el rango", "Error", JOptionPane.ERROR_MESSAGE);
               return;
           }
           fechaInicio = new java.sql.Date(dateInicioChooser.getDate().getTime()).toLocalDate();
           fechaFin = new java.sql.Date(dateFinChooser.getDate().getTime()).toLocalDate();
           break;
   }

   cargarHistorialPorRango(fechaInicio, fechaFin);
  

  }

  private void cargarHistorialCompleto() {
  List<Alimentacion> registros = alimentacionManager.obtenerTodosRegistros();
  actualizarTabla(registros);
  }

  private void cargarHistorialPorRango(LocalDate fechaInicio, LocalDate fechaFin) {
  List<Alimentacion> registros = alimentacionManager.obtenerRegistrosPorFecha(fechaInicio, fechaFin);
  actualizarTabla(registros);
  }

  private void actualizarTabla(List<Alimentacion> registros) {
  tableModel.setRowCount(0);

  
   DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

   if (registros.isEmpty()) {
       Object[] resumenVacio = {"", "", "No se encontraron registros", "", "", "", ""};
       tableModel.addRow(resumenVacio);
       return;
   }

   for (Alimentacion alimentacion : registros) {
       Trabajador trabajador = trabajadorDAO.buscarPorId(alimentacion.getIdTrabajador());
       if (trabajador != null) {
           Object[] row = {
                   alimentacion.getFecha().format(formatter),
                   trabajador.getDni(),
                   trabajador.getNombreCompleto() != null ? trabajador.getNombreCompleto() : (trabajador.getNombres() + " " + trabajador.getApellidos()),
                   alimentacion.getTipoComida(),
                   alimentacion.getProveedor(),
                   alimentacion.getCosto(),
                   alimentacion.getIdAlimentacion()
           };
           tableModel.addRow(row);
       }
   }

   double total = registros.stream()
           .mapToDouble(a -> a.getCosto().doubleValue())
           .sum();

   Object[] resumen = {
           "Resumen:",
           "",
           "Registros: " + registros.size(),
           "",
           "",
           total,
           ""
   };
   tableModel.addRow(resumen);
 

  }

  private void cargarTrabajadores() {
  List<Trabajador> trabajadores = trabajadorDAO.obtenerActivos();
  DefaultComboBoxModel<Trabajador> model = new DefaultComboBoxModel<>();
  for (Trabajador trabajador : trabajadores) {
  model.addElement(trabajador);
  }
  cmbTrabajador.setModel(model);
  cmbTrabajador.setSelectedIndex(-1);
  }

  private void registrarAlimentacion() {
  try {
  if (cmbTrabajador.getSelectedItem() == null) {
  JOptionPane.showMessageDialog(this, "Seleccione un trabajador", "Error", JOptionPane.ERROR_MESSAGE);
  return;
  }

 
       Trabajador trabajador = (Trabajador) cmbTrabajador.getSelectedItem();

       if (dateChooser.getDate() == null) {
           JOptionPane.showMessageDialog(this, "Seleccione una fecha válida", "Error", JOptionPane.ERROR_MESSAGE);
           return;
       }

       LocalDate fecha = new java.sql.Date(dateChooser.getDate().getTime()).toLocalDate();

       if (txtCosto.getText().trim().isEmpty()) {
           JOptionPane.showMessageDialog(this, "Ingrese el costo", "Error", JOptionPane.ERROR_MESSAGE);
           return;
       }

       BigDecimal costo;
       try {
           costo = new BigDecimal(txtCosto.getText().trim());
           if (costo.compareTo(BigDecimal.ZERO) <= 0) {
               throw new NumberFormatException();
           }
       } catch (NumberFormatException e) {
           JOptionPane.showMessageDialog(this, "Ingrese un costo válido mayor a cero", "Error", JOptionPane.ERROR_MESSAGE);
           return;
       }

       String tipoComida = (String) cmbTipoComida.getSelectedItem();
       String proveedor = (String) cmbProveedor.getSelectedItem();

       Alimentacion alimentacion = new Alimentacion(
               trabajador.getIdTrabajador(),
               fecha,
               tipoComida,
               proveedor,
               costo
       );

       int resultado = alimentacionManager.registrarAlimentacion(alimentacion);

       if (resultado > 0) {
           limpiarFormulario();
           cargarHistorialCompleto();
           JOptionPane.showMessageDialog(this,
                   "✅ Registro exitoso para " + (trabajador.getNombreCompleto() != null ? trabajador.getNombreCompleto() : (trabajador.getNombres() + " " + trabajador.getApellidos())) + "\n" +
                           "Fecha: " + fecha + "\n" +
                           "Comida: " + tipoComida + "\n" +
                           "Costo: S/ " + costo,
                   "Éxito",
                   JOptionPane.INFORMATION_MESSAGE);
       } else {
           JOptionPane.showMessageDialog(this,
                   "❌ Error al registrar la alimentación. Verifique que no exista un registro duplicado.",
                   "Error",
                   JOptionPane.ERROR_MESSAGE);
       }

   } catch (Exception e) {
       JOptionPane.showMessageDialog(this,
               "❌ Error inesperado: " + e.getMessage(),
               "Error",
               JOptionPane.ERROR_MESSAGE);
       e.printStackTrace();
   }
  

  }

  private void limpiarFormulario() {
  dateChooser.setDate(java.util.Calendar.getInstance().getTime());
  cmbTipoComida.setSelectedIndex(0);
  cmbProveedor.setSelectedIndex(0);
  txtCosto.setText("");
  cmbTrabajador.setSelectedIndex(-1);
  }
  }
