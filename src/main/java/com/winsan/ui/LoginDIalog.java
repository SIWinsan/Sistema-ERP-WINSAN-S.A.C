package com.winsan.ui;

import com.winsan.util.DatabaseConnection;
import com.winsan.util.Logger;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginDIalog extends JDialog {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private boolean autenticado = false;

    public LoginDIalog(Frame parent) {
        super(parent, "Acceso al Sistema", true);
        setSize(450, 300);
        setLocationRelativeTo(parent);
        setUndecorated(true); // Quita bordes del sistema

        // PANEL FONDO CON DEGRADADO
        JPanel background = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(0, 102, 204),
                        0, getHeight(), new Color(0, 153, 255)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        background.setLayout(new GridBagLayout());
        setContentPane(background);

        // PANEL CENTRAL TIPO CARD
    // PANEL CENTRAL TIPO CARD
JPanel panel = new JPanel();
panel.setPreferredSize(new Dimension(360, 240));
panel.setBackground(Color.WHITE);
panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

JLabel titulo = new JLabel("INICIAR SESIÓN", SwingConstants.CENTER);
titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
titulo.setForeground(new Color(0, 102, 204));

panel.add(titulo);
panel.add(Box.createRigidArea(new Dimension(0, 20)));

txtUsuario = new JTextField();
txtUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
txtUsuario.setPreferredSize(new Dimension(300, 45));
txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
txtUsuario.setBorder(BorderFactory.createTitledBorder("Usuario"));

panel.add(txtUsuario);
panel.add(Box.createRigidArea(new Dimension(0, 15)));

txtPassword = new JPasswordField();
txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
txtPassword.setPreferredSize(new Dimension(300, 45));
txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
txtPassword.setBorder(BorderFactory.createTitledBorder("Contraseña"));

panel.add(txtPassword);
panel.add(Box.createRigidArea(new Dimension(0, 20)));

JButton btnLogin = new JButton("INGRESAR");
btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
btnLogin.setPreferredSize(new Dimension(200, 45));
btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
btnLogin.setBackground(new Color(0, 102, 204));
btnLogin.setForeground(Color.WHITE);
btnLogin.setFocusPainted(false);
btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));

panel.add(btnLogin);
        panel.add(txtUsuario);
        panel.add(txtPassword);
        panel.add(btnLogin);

        background.add(panel);

        // Acción botón
        btnLogin.addActionListener(e -> {
            try {
                autenticar();
            } catch (SQLException ex) {
                Logger.error("Error al autenticarse: " + ex.getMessage());
            }
        });
    }

    private void autenticar() throws SQLException {
        String usuario = txtUsuario.getText().trim();
        String contraseña = new String(txtPassword.getPassword());

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            String sql = "SELECT * FROM usuarios WHERE usuario = ? AND contraseña = SHA2(?,256)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, usuario);
            ps.setString(2, contraseña);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                autenticado = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Usuario o contraseña incorrectos",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            Logger.info("Error BD: " + ex.getMessage());
        }
    }

    public boolean isAutenticado() {
        return autenticado;
    }
}