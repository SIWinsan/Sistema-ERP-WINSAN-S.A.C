package com.winsan.ui;

import com.winsan.model.Prestamo;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class DetallePrestamoDialog extends JDialog {

    // 🎨 Colores
    private static final Color PRIMARY = new Color(33, 150, 243);
    private static final Color PRIMARY_DARK = new Color(13, 71, 161);
    private static final Color BG = new Color(240, 243, 247);
    private static final Color CARD = Color.WHITE;
    private static final Color TEXT = new Color(40, 40, 40);
    private static final Color SUBTEXT = new Color(120, 120, 120);
    private static final Color SUCCESS = new Color(46, 125, 50);
    private static final Color WARNING = new Color(255, 143, 0);
    private static final Color DANGER = new Color(198, 40, 40);

    public DetallePrestamoDialog(Frame parent, boolean modal, Prestamo p) {
        super(parent, modal);
        setTitle("Detalle Completo del Préstamo");
        setSize(650, 680);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(header(), BorderLayout.NORTH);
        add(contenido(p), BorderLayout.CENTER);
        add(footer(), BorderLayout.SOUTH);
    }

    // =========================
    // HEADER
    // =========================
    private JPanel header() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY);
        panel.setBorder(new EmptyBorder(18, 25, 18, 25));

        JLabel titulo = new JLabel("📄 DETALLE DEL PRÉSTAMO");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Vista completa del préstamo del trabajador");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(220, 235, 255));

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(titulo);
        text.add(sub);

        panel.add(text, BorderLayout.WEST);
        return panel;
    }

    // =========================
    // CONTENIDO
    // =========================
    private JScrollPane contenido(Prestamo p) {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(15, 15, 15, 15));

        content.add(cardIdentificacion(p));
        content.add(Box.createVerticalStrut(12));
        content.add(cardTrabajador(p));
        content.add(Box.createVerticalStrut(12));
        content.add(cardFinanciero(p));
        content.add(Box.createVerticalStrut(12));
        content.add(cardProgreso(p));
        content.add(Box.createVerticalStrut(12));
        content.add(cardEstado(p));

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    // =========================
    // CARDS
    // =========================
    private JPanel cardIdentificacion(Prestamo p) {
        JPanel card = cardBase("🆔 Identificación del Préstamo");

        card.add(row("ID Préstamo", p.getIdPrestamo()));
        card.add(row("Fecha de Registro", p.getFechaPrestamo()));
        card.add(row("ID Trabajador", p.getTrabajador().getIdTrabajador()));

        return card;
    }

    private JPanel cardTrabajador(Prestamo p) {
        JPanel card = cardBase("👤 Datos del Trabajador");

        card.add(row("Nombres", p.getTrabajador().getNombres()));
        card.add(row("Apellidos", p.getTrabajador().getApellidos()));

        return card;
    }

    private JPanel cardFinanciero(Prestamo p) {
        JPanel card = cardBase("💰 Detalle Financiero Completo");

        card.add(row("Monto Total", "S/ " + p.getMontoTotal()));
        card.add(row("Monto Pagado", "S/ " + p.getMontoPagado()));
        card.add(row("Saldo Pendiente", "S/ " + p.getSaldoPendiente()));
        card.add(row("Monto por Cuota", "S/ " + p.getMontoPorCuota()));
        card.add(row("Número de Cuotas", p.getCuotas()));

        return card;
    }

    private JPanel cardProgreso(Prestamo p) {
        JPanel card = cardBase("📊 Progreso del Préstamo");

        int total = p.getCuotas();
        int pagadas = p.getCuotasPagadas();

        JProgressBar progress = new JProgressBar(0, total);
        progress.setValue(pagadas);
        progress.setStringPainted(true);
        progress.setFont(new Font("Segoe UI", Font.BOLD, 12));
        progress.setForeground(PRIMARY);
        progress.setBackground(new Color(230, 230, 230));
        progress.setString(pagadas + " / " + total + " cuotas pagadas");

        card.add(row("Cuotas Pagadas", pagadas));
        card.add(progress);

        return card;
    }

    private JPanel cardEstado(Prestamo p) {
        JPanel card = cardBase("📌 Estado del Préstamo");

        JLabel estado = new JLabel(p.getEstado(), SwingConstants.CENTER);
        estado.setFont(new Font("Segoe UI", Font.BOLD, 14));
        estado.setOpaque(true);
        estado.setBorder(new EmptyBorder(8, 25, 8, 25));
        estado.setForeground(Color.WHITE);

       String estadoPrestamo = p.getEstado().toUpperCase();

if ("ACTIVO".equals(estadoPrestamo)) {
    estado.setBackground(WARNING);
} else if ("PAGADO".equals(estadoPrestamo)) {
    estado.setBackground(SUCCESS);
} else {
    estado.setBackground(DANGER);
}
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.add(estado);

        card.add(wrap);
        return card;
    }

    // =========================
    // FOOTER
    // =========================
    private JPanel footer() {
        JButton cerrar = new JButton("Cerrar");
        cerrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cerrar.setBackground(PRIMARY_DARK);
        cerrar.setForeground(Color.WHITE);
        cerrar.setFocusPainted(false);
        cerrar.setBorder(new EmptyBorder(10, 30, 10, 30));
        cerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cerrar.addActionListener(e -> dispose());

        JPanel panel = new JPanel();
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(10, 10, 15, 10));
        panel.add(cerrar);
        return panel;
    }

    // =========================
    // HELPERS
    // =========================
    private JPanel cardBase(String titulo) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(PRIMARY);

        card.add(lbl);
        card.add(Box.createVerticalStrut(8));
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(8));

        return card;
    }

    private JPanel row(String label, Object value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(SUBTEXT);

        JLabel v = new JLabel(String.valueOf(value));
        v.setFont(new Font("Segoe UI", Font.BOLD, 13));
        v.setForeground(TEXT);

        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);

        return row;
    }
}
