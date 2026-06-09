package com.mycompany.integrador.frontend;

import javax.swing.*;
import java.awt.*;

public class Login extends JFrame {

    private JTextField     txtUsuario;
    private JPasswordField txtPassword;

    // ── Paleta neutral ───────────────────────────────────────────────────────
    private static final Color BG         = new Color(0x0F, 0x0B, 0x24);
    private static final Color FIELD_BG   = new Color(0x1C, 0x17, 0x38);
    private static final Color FIELD_BDR  = new Color(0x35, 0x2D, 0x60);
    private static final Color ACCENT     = new Color(0x3D, 0xD9, 0xC6);   // turquesa
    private static final Color ACCENT_HV  = new Color(0x2C, 0xC4, 0xB0);
    private static final Color WHITE      = Color.WHITE;
    private static final Color MUTED      = new Color(0x9E, 0x98, 0xC0);
    private static final Color LABEL_CLR  = new Color(0x7B, 0x72, 0xAA);

    public Login() {
        setTitle("Dolusa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 360);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG);
        setContentPane(root);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(300, 300));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1.0;

        // ── Título ──
        gc.gridy = 0; gc.insets = new Insets(0, 0, 4, 0);
        form.add(lbl("Dolusa", new Font("Segoe UI", Font.BOLD, 26), WHITE, SwingConstants.CENTER), gc);

        // ── Subtítulo ──
        gc.gridy = 1; gc.insets = new Insets(0, 0, 32, 0);
        form.add(lbl("Panel de Administración", new Font("Segoe UI", Font.PLAIN, 13), MUTED, SwingConstants.CENTER), gc);

        // ── Label usuario ──
        gc.gridy = 2; gc.insets = new Insets(0, 0, 6, 0);
        form.add(lbl("USUARIO", new Font("Segoe UI", Font.BOLD, 11), LABEL_CLR, SwingConstants.LEFT), gc);

        // ── Campo usuario ──
        txtUsuario = new JTextField("admin");
        styleField(txtUsuario);
        gc.gridy = 3; gc.insets = new Insets(0, 0, 20, 0);
        form.add(txtUsuario, gc);

        // ── Label contraseña ──
        gc.gridy = 4; gc.insets = new Insets(0, 0, 6, 0);
        form.add(lbl("CONTRASEÑA", new Font("Segoe UI", Font.BOLD, 11), LABEL_CLR, SwingConstants.LEFT), gc);

        // ── Campo contraseña ──
        txtPassword = new JPasswordField("admin123");
        styleField(txtPassword);
        txtPassword.addActionListener(e -> abrirDashboard());
        gc.gridy = 5; gc.insets = new Insets(0, 0, 28, 0);
        form.add(txtPassword, gc);

        // ── Botón ──
        AccentButton btn = new AccentButton("Ingresar al sistema");
        btn.addActionListener(e -> abrirDashboard());
        gc.gridy = 6; gc.insets = new Insets(0, 0, 0, 0);
        form.add(btn, gc);

        root.add(form);
    }

    // ── Lógica ─────────────────────────────────────────────────────────────
    private void abrirDashboard() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa ambos campos.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String encoded = java.util.Base64.getEncoder().encodeToString((user + ":" + pass).getBytes());
            java.net.URL url = new java.net.URL("http://localhost:8081/api/eventos");
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Basic " + encoded);
            int code = conn.getResponseCode();
            conn.disconnect();

            if (code == 200) {
                new Dashboard().setVisible(true);
                this.dispose();
            } else if (code == 401) {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error del servidor: " + code, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar al servidor.\n¿Está corriendo el backend?",
                    "Error de conexión", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Helpers ─────────────────────────────────────────────────────────────
    private JLabel lbl(String text, Font font, Color color, int align) {
        JLabel l = new JLabel(text, align);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private void styleField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setForeground(WHITE);
        tf.setBackground(FIELD_BG);
        tf.setCaretColor(WHITE);
        tf.setBorder(new javax.swing.border.CompoundBorder(
                new javax.swing.border.LineBorder(FIELD_BDR, 1, true),
                new javax.swing.border.EmptyBorder(10, 14, 10, 14)));
    }

    // ── Botón accent ─────────────────────────────────────────────────────────
    static class AccentButton extends JButton {
        private static final Color NRM = new Color(0x3D, 0xD9, 0xC6);
        private static final Color HOV = new Color(0x2C, 0xC4, 0xB0);
        private Color cur = NRM;
        AccentButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(new Color(0x0F, 0x0B, 0x24));
            setFocusPainted(false); setBorderPainted(false);
            setContentAreaFilled(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(0, 44));
            setMinimumSize(new Dimension(0, 44));
            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { cur = HOV; repaint(); }
                public void mouseExited (java.awt.event.MouseEvent e) { cur = NRM; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(cur);
            g2.fill(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}