package com.winsan.ui;

import com.winsan.model.Cotizaciones;
import com.winsan.model.Trabajador;
import com.winsan.service.CoatizacionesManager;
import com.winsan.dao.TrabajadorDAO;
import com.winsan.util.Logger;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CotizacionesForm extends JFrame {

    private JTable tabla;
    private DefaultTableModel modelo;

    private JButton btnNuevo, btnEditar, btnEliminar;
    private JPanel panelFormulario;
    private JTextField txtNumero, txtMonto, txtLink;
    private JComboBox<Trabajador> comboIngeniero;
    private JButton btnGuardar, btnCancelar;

    private CoatizacionesManager manager;
    private TrabajadorDAO trabajadorDAO;

    private Cotizaciones cotizacionSeleccionada;

    // Colores
    private final Color COLOR_PRIMARIO = new Color(0, 102, 204);
    private final Color COLOR_SECUNDARIO = new Color(240, 240, 240);
    private final Color COLOR_TITULO = new Color(70, 70, 70);
    private final Color COLOR_BORDE = new Color(200, 200, 200);

    public CotizacionesForm() {
        manager = new CoatizacionesManager();
        trabajadorDAO = new TrabajadorDAO();

        setTitle("Gestión de Cotizaciones");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        initComponents();
        cargarDatos();
    }

    private void initComponents() {
        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout(10,10));
        panelPrincipal.setBorder(new EmptyBorder(10,10,10,10));
        panelPrincipal.setBackground(Color.WHITE);

        // ===== Tabla =====
        modelo = new DefaultTableModel(new Object[]{"ID","Número"},0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabla.getTableHeader().setBackground(COLOR_PRIMARIO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                "Cotizaciones",
                0,0,
                new Font("SansSerif", Font.BOLD, 12),
                COLOR_TITULO
        ));
        panelPrincipal.add(scroll, BorderLayout.CENTER);

        // ===== Botones superior =====
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        panelBotones.setBackground(Color.WHITE);

        btnNuevo = crearBotonPrimario("Nuevo");
        btnEditar = crearBotonPrimario("Editar");
        btnEliminar = crearBotonSecundario("Eliminar");
        btnEliminar.setEnabled(false); // Siempre deshabilitado

        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelPrincipal.add(panelBotones, BorderLayout.NORTH);

        // ===== Formulario =====
        panelFormulario = new JPanel(new GridLayout(5,2,8,8));
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                "Formulario Cotización",
                0,0,
                new Font("SansSerif", Font.BOLD, 12),
                COLOR_TITULO
        ));
        panelFormulario.setVisible(false);

        txtNumero = new JTextField();
        txtMonto = new JTextField();
        txtLink = new JTextField();
        comboIngeniero = new JComboBox<>();
        btnGuardar = crearBotonPrimario("Guardar");
        btnCancelar = crearBotonSecundario("Cancelar");

        panelFormulario.add(crearEtiqueta("Número:"));
        panelFormulario.add(txtNumero);
        panelFormulario.add(crearEtiqueta("Ingeniero:"));
        panelFormulario.add(comboIngeniero);
        panelFormulario.add(crearEtiqueta("Monto:"));
        panelFormulario.add(txtMonto);
        panelFormulario.add(crearEtiqueta("Link:"));
        panelFormulario.add(txtLink);
        panelFormulario.add(btnGuardar);
        panelFormulario.add(btnCancelar);

        panelPrincipal.add(panelFormulario, BorderLayout.SOUTH);
        add(panelPrincipal);

        // ===== Listeners =====
        btnNuevo.addActionListener(e -> mostrarFormulario(null));
        btnEditar.addActionListener(e -> editarSeleccion());
        btnCancelar.addActionListener(e -> panelFormulario.setVisible(false));
        btnGuardar.addActionListener(e -> guardarCotizacion());

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tabla.rowAtPoint(e.getPoint());
                int columna = tabla.columnAtPoint(e.getPoint());
                if (fila >= 0 && e.getClickCount() == 2 && columna == 0) {
                    int id = (int) modelo.getValueAt(fila,0);
                    abrirDetalle(id);
                }
            }
        });
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(COLOR_TITULO);
        return label;
    }

    private JButton crearBotonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(COLOR_PRIMARIO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(5,15,5,15));
        return btn;
    }

    private JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setBackground(COLOR_SECUNDARIO);
        btn.setForeground(COLOR_TITULO);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(5,15,5,15));
        return btn;
    }

    private void cargarDatos() {
        modelo.setRowCount(0);
        try {
            List<Cotizaciones> lista = manager.listarBasico();
            for(Cotizaciones c: lista) modelo.addRow(new Object[]{c.getId_cotizacion(), c.getNum_cotizacion()});
        } catch (Exception e) {
            Logger.error("[UI] Error al cargar cotizaciones: "+e.getMessage());
            JOptionPane.showMessageDialog(this,"No se pudieron cargar las cotizaciones");
        }
    }

    private void cargarIngenieros() {
        comboIngeniero.removeAllItems();
        try {
            List<Trabajador> lista = trabajadorDAO.obtenerPorCargoInge();
            for (Trabajador t: lista) comboIngeniero.addItem(t);
        } catch (Exception e) {
            Logger.error("[UI] Error cargando ingenieros: "+e.getMessage());
            JOptionPane.showMessageDialog(this,"Error cargando ingenieros");
        }
    }

    private void mostrarFormulario(Cotizaciones c) {
        panelFormulario.setVisible(true);
        cargarIngenieros();
        if(c != null){
            cotizacionSeleccionada = c;
            txtNumero.setText(c.getNum_cotizacion());
            txtMonto.setText(c.getMonto_neto().toString());
            txtLink.setText(c.getLink());
            comboIngeniero.setSelectedItem(trabajadorDAO.buscarPorId(c.getId_trabajador()));
        } else {
            cotizacionSeleccionada = null;
            txtNumero.setText(""); txtMonto.setText(""); txtLink.setText("");
        }
    }

    private void guardarCotizacion(){
        String numero = txtNumero.getText().trim();
        String montoStr = txtMonto.getText().trim();
        String link = txtLink.getText().trim();
        Trabajador ing = (Trabajador) comboIngeniero.getSelectedItem();
        if(numero.isEmpty() || montoStr.isEmpty() || link.isEmpty() || ing==null){
            JOptionPane.showMessageDialog(this,"Complete todos los campos");
            return;
        }
        try {
            BigDecimal monto = new BigDecimal(montoStr);
            Cotizaciones c = new Cotizaciones();
            c.setNum_cotizacion(numero);
            c.setId_trabajador(ing.getIdTrabajador());
            c.setMonto_neto(monto);
            c.setLink(link);
            c.setFecha_cotizacion(LocalDate.now());

            if(cotizacionSeleccionada==null) manager.ingresar(c);
            else {
                c.setId_cotizacion(cotizacionSeleccionada.getId_cotizacion());
                manager.actualizar(c);
            }

            JOptionPane.showMessageDialog(this,"Cotización guardada correctamente");
            panelFormulario.setVisible(false);
            cargarDatos();
        } catch (Exception e) {
            Logger.error("[UI] Error al guardar cotización: "+e.getMessage());
            JOptionPane.showMessageDialog(this,"Error al guardar cotización");
        }
    }

    private void editarSeleccion(){
        int fila = tabla.getSelectedRow();
        if(fila<0){ JOptionPane.showMessageDialog(this,"Seleccione una cotización para editar"); return; }
        int id = (int) modelo.getValueAt(fila,0);
        try{
            Cotizaciones c = manager.obtenerPorId(id);
            mostrarFormulario(c);
        }catch(Exception e){
            Logger.error("[UI] Error al cargar cotización para editar: "+e.getMessage());
            JOptionPane.showMessageDialog(this,"Error al cargar cotización");
        }
    }

  private void abrirDetalle(int id) {
    try {
        Cotizaciones c = manager.obtenerPorId(id);
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Cotización no encontrada");
            return;
        }

        JDialog dialog = new JDialog(this, "Detalle Cotización", true);
        dialog.setSize(500, 350);
        dialog.setLocationRelativeTo(this);

        // Panel principal con margen y fondo blanco
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        Font fontTitulo = new Font("SansSerif", Font.BOLD, 13);
        Color colorTitulo = new Color(0, 102, 204);
        Font fontValor = new Font("SansSerif", Font.PLAIN, 13);

        int fila = 0;

        // ID
        gbc.gridx = 0; gbc.gridy = fila;
        panel.add(new JLabel("ID:"), gbc);
        JLabel lblId = new JLabel(String.valueOf(c.getId_cotizacion()));
        lblId.setFont(fontValor);
        gbc.gridx = 1;
        panel.add(lblId, gbc);
        fila++;

        // Número
        gbc.gridx = 0; gbc.gridy = fila;
        panel.add(new JLabel("Número:"), gbc);
        JLabel lblNum = new JLabel(c.getNum_cotizacion());
        lblNum.setFont(fontValor);
        gbc.gridx = 1;
        panel.add(lblNum, gbc);
        fila++;

        // Ingeniero
        gbc.gridx = 0; gbc.gridy = fila;
        panel.add(new JLabel("Ingeniero ID:"), gbc);
        JLabel lblIng = new JLabel(String.valueOf(c.getId_trabajador()));
        lblIng.setFont(fontValor);
        gbc.gridx = 1;
        panel.add(lblIng, gbc);
        fila++;

        // Fecha
        gbc.gridx = 0; gbc.gridy = fila;
        panel.add(new JLabel("Fecha:"), gbc);
        JLabel lblFecha = new JLabel(String.valueOf(c.getFecha_cotizacion()));
        lblFecha.setFont(fontValor);
        gbc.gridx = 1;
        panel.add(lblFecha, gbc);
        fila++;

        // Monto
        gbc.gridx = 0; gbc.gridy = fila;
        panel.add(new JLabel("Monto:"), gbc);
        JLabel lblMonto = new JLabel(String.valueOf(c.getMonto_neto()));
        lblMonto.setFont(fontValor);
        gbc.gridx = 1;
        panel.add(lblMonto, gbc);
        fila++;

        // Link
        gbc.gridx = 0; gbc.gridy = fila;
        panel.add(new JLabel("Link:"), gbc);

        String linkTexto = c.getLink();
        JLabel lblLink = new JLabel("<html><a href=''>" + linkTexto + "</a></html>");
        lblLink.setFont(fontValor);
        lblLink.setForeground(new Color(0, 102, 204));
        lblLink.setCursor(new Cursor(Cursor.HAND_CURSOR));

        lblLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    if (linkTexto.startsWith("http")) {
                        Desktop.getDesktop().browse(new java.net.URI(linkTexto));
                    } else {
                        Desktop.getDesktop().open(new java.io.File(linkTexto));
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "No se pudo abrir el enlace");
                }
            }
        });

        gbc.gridx = 1;
        panel.add(lblLink, gbc);
        fila++;

        // Botón cerrar
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setBackground(colorTitulo);
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setFont(fontTitulo);
        btnCerrar.addActionListener(e -> dialog.dispose());

        gbc.gridx = 0; gbc.gridy = fila; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(btnCerrar, gbc);

        dialog.add(panel);
        dialog.setVisible(true);

    } catch (Exception e) {
        Logger.error("[UI] Error al mostrar detalle: " + e.getMessage());
        JOptionPane.showMessageDialog(this, "No se pudo cargar el detalle");
    }
}



}
