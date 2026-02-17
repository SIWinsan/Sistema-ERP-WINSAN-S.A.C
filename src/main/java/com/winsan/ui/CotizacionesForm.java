package com.winsan.ui;

import com.winsan.model.Cotizaciones;
import com.winsan.model.Trabajador;
import com.winsan.service.CoatizacionesManager;
import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.NumeroPedido;
import com.winsan.service.NumeroPedidoManager;
import com.winsan.util.Logger;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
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
JButton btnPagado = new JButton("Marcar como Pagado");

    private CoatizacionesManager manager;
    private TrabajadorDAO trabajadorDAO;
    private NumeroPedidoManager numeroPedidoManager;

    private Cotizaciones cotizacionSeleccionada;

    private final Color COLOR_PRIMARIO = new Color(0, 102, 204);
    private final Color COLOR_SECUNDARIO = new Color(240, 240, 240);
    private final Color COLOR_TITULO = new Color(70, 70, 70);
    private final Color COLOR_BORDE = new Color(200, 200, 200);

    public CotizacionesForm() {
        manager = new CoatizacionesManager();
        trabajadorDAO = new TrabajadorDAO();
        numeroPedidoManager = new NumeroPedidoManager();

        setTitle("Gestión de Cotizaciones");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        initComponents();
        cargarDatos();
    }

    private void initComponents() {

        JPanel panelPrincipal = new JPanel(new BorderLayout(10,10));
        panelPrincipal.setBorder(new EmptyBorder(10,10,10,10));
        panelPrincipal.setBackground(Color.WHITE);

        modelo = new DefaultTableModel(
                new Object[]{"ID","Número Cotización","Número Pedido"},0){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabla);
        panelPrincipal.add(scroll, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotones.setBackground(Color.WHITE);

        btnNuevo = new JButton("Nuevo");
        btnEditar = new JButton("Editar");
        btnEliminar = new JButton("Eliminar");

        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);

        panelPrincipal.add(panelBotones, BorderLayout.NORTH);

        add(panelPrincipal);

        btnNuevo.addActionListener(e -> mostrarFormulario(null));
        btnEditar.addActionListener(e -> editarSeleccion());
        btnEliminar.addActionListener(e -> eliminarCotizacion());

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tabla.rowAtPoint(e.getPoint());
                int columna = tabla.columnAtPoint(e.getPoint());
                if (fila >= 0 && e.getClickCount() == 2 && columna == 2) {
                    int id = (int) modelo.getValueAt(fila,0);
                    abrirDetalle(id);
                }
            }
        });
    }

    private void cargarDatos() {
        modelo.setRowCount(0);
        try {
            List<Cotizaciones> lista = manager.listarBasico();

            for(Cotizaciones c: lista) {

                List<NumeroPedido> pedidos =
                        numeroPedidoManager.buscarPorCotizacion(c.getId_cotizacion());

                String numeroPedidoMostrar = "-";

                if(!pedidos.isEmpty()){
                    numeroPedidoMostrar = "Ver (" + pedidos.size() + ")";
                }

                modelo.addRow(new Object[]{
                        c.getId_cotizacion(),
                        c.getNum_cotizacion(),
                        numeroPedidoMostrar
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"No se pudieron cargar");
        }
    }

    private void eliminarCotizacion() {

        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una cotización");
            return;
        }

        int id = (int) modelo.getValueAt(fila, 0);

        try {

            List<NumeroPedido> pedidos =
                    numeroPedidoManager.buscarPorCotizacion(id);

            if (!pedidos.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No se puede eliminar, tiene divisiones");
                return;
            }

            manager.eliminar(id);

            JOptionPane.showMessageDialog(this,"Eliminado correctamente");
            cargarDatos();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,"Error al eliminar");
        }
    }

    private void editarSeleccion(){
        int fila = tabla.getSelectedRow();
        if(fila<0){
            JOptionPane.showMessageDialog(this,"Seleccione una cotización");
            return;
        }

        int id = (int) modelo.getValueAt(fila,0);
        try{
            Cotizaciones c = manager.obtenerPorId(id);
            mostrarFormulario(c);
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,"Error al cargar");
        }
    }

    private void mostrarFormulario(Cotizaciones c){
        JOptionPane.showMessageDialog(this,
                "Formulario simplificado en esta versión");
    }

    private void abrirDetalle(int id) {

    try {

        Cotizaciones c = manager.obtenerPorId(id);

        JDialog dialog = new JDialog(this,"Detalle",true);
        dialog.setSize(700,500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        DefaultTableModel modeloPartes =
                new DefaultTableModel(
                        new Object[]{"ID","Parte","%","Monto","Estado"},0){
                    public boolean isCellEditable(int r,int c){return false;}
                };

        JTable tablaPartes = new JTable(modeloPartes);
        JScrollPane scroll = new JScrollPane(tablaPartes);

        List<NumeroPedido> partes =
                numeroPedidoManager.buscarPorCotizacion(id);

        BigDecimal total = BigDecimal.ZERO;

        for(NumeroPedido np: partes){
            modeloPartes.addRow(new Object[]{
                    np.getIdPedido(),
                    np.getNumeroParte(),
                    np.getPorcentaje(),
                    np.getMonto(),
                    np.getEstado()
            });
            total = total.add(np.getPorcentaje());
        }

        JLabel lblTotal =
                new JLabel("Total porcentaje: "+total+"%");

        JButton btnAgregar = new JButton("Agregar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnPagado = new JButton("Marcar como Pagado");

        JPanel panelSur = new JPanel();
        panelSur.add(lblTotal);
        panelSur.add(btnAgregar);
        panelSur.add(btnPagado);
        panelSur.add(btnEliminar);

        dialog.add(scroll,BorderLayout.CENTER);
        dialog.add(panelSur,BorderLayout.SOUTH);

        // =========================
        // AGREGAR NUEVA DIVISION
        // =========================
        btnAgregar.addActionListener(e -> {

            String porcentajeStr =
                    JOptionPane.showInputDialog(dialog,"Ingrese porcentaje:");

            if (porcentajeStr == null || porcentajeStr.trim().isEmpty())
                return;

            try {

                BigDecimal porcentaje = new BigDecimal(porcentajeStr);

                BigDecimal totalActual = BigDecimal.ZERO;

                List<NumeroPedido> listaActual =
                        numeroPedidoManager.buscarPorCotizacion(id);

                for (NumeroPedido p : listaActual) {
                    totalActual = totalActual.add(p.getPorcentaje());
                }

                if (totalActual.add(porcentaje)
                        .compareTo(new BigDecimal("100")) > 0) {

                    JOptionPane.showMessageDialog(dialog,"Supera 100%");
                    return;
                }

                BigDecimal monto =
                        c.getMonto_neto()
                                .multiply(porcentaje)
                                .divide(new BigDecimal("100"),2,
                                        BigDecimal.ROUND_HALF_UP);

                NumeroPedido np = new NumeroPedido();
                np.setIdCotizacion(id);
                np.setNumeroParte(listaActual.size() + 1);
                np.setPorcentaje(porcentaje);
                np.setMonto(monto);
                np.setFechaCreacion(LocalDate.now());
                np.setEstado("PENDIENTE");

                numeroPedidoManager.ingresar(np);

                dialog.dispose();
                abrirDetalle(id);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,"Error al guardar");
            }
        });

        // =========================
        // MARCAR COMO PAGADO
        // =========================
        btnPagado.addActionListener(e -> {

            int fila = tablaPartes.getSelectedRow();

            if (fila == -1) {
                JOptionPane.showMessageDialog(dialog,
                        "Seleccione un número de pedido");
                return;
            }

            int idPedido =
                    (int) modeloPartes.getValueAt(fila, 0);

            try {

                numeroPedidoManager.marcarComoPagado(idPedido);

                JOptionPane.showMessageDialog(dialog,
                        "Pedido marcado como PAGADO");

                dialog.dispose();
                abrirDetalle(id);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Error al actualizar estado");
            }
        });

        // =========================
        // ELIMINAR
        // =========================
        btnEliminar.addActionListener(e->{

            int fila = tablaPartes.getSelectedRow();
            if(fila<0) return;

            int idPedido =
                    (int) modeloPartes.getValueAt(fila,0);

            try{
                numeroPedidoManager.eliminar(idPedido);
                dialog.dispose();
                abrirDetalle(id);
            }catch(Exception ex){
                JOptionPane.showMessageDialog(dialog,"Error");
            }
        });

        // =========================
        // EDITAR DOBLE CLICK
        // =========================
        tablaPartes.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e){
                if(e.getClickCount()==2){

                    int fila = tablaPartes.getSelectedRow();
                    int idPedido =
                            (int) modeloPartes.getValueAt(fila,0);

                    try{

                        NumeroPedido np =
                                numeroPedidoManager.obtenerPorId(idPedido);

                        String nuevo =
                                JOptionPane.showInputDialog(
                                        dialog,
                                        "Nuevo porcentaje:",
                                        np.getPorcentaje());

                        if(nuevo==null) return;

                        BigDecimal nuevoPorc =
                                new BigDecimal(nuevo);

                        BigDecimal nuevoMonto =
                                c.getMonto_neto()
                                        .multiply(nuevoPorc)
                                        .divide(new BigDecimal("100"),2,
                                                BigDecimal.ROUND_HALF_UP);

                        np.setPorcentaje(nuevoPorc);
                        np.setMonto(nuevoMonto);

                        numeroPedidoManager.actualizar(np);

                        dialog.dispose();
                        abrirDetalle(id);

                    }catch(Exception ex){
                        JOptionPane.showMessageDialog(dialog,"Error");
                    }
                }
            }
        });

        dialog.setVisible(true);

    }catch(Exception e){
        JOptionPane.showMessageDialog(this,"Error al abrir detalle");
    }
}

}
