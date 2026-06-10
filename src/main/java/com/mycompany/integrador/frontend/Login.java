package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class Login extends JFrame {

    // ── Paleta ───────────────────────────────────────────────────────────────
    private static final Color C_SIDEBAR_TOP  = new Color(0x12, 0x0D, 0x2A);
    private static final Color C_SIDEBAR_BOT  = new Color(0x1E, 0x13, 0x45);
    private static final Color C_PURPLE       = new Color(0x7B, 0x5E, 0xF8);
    private static final Color C_PURPLE_HOVER = new Color(0x6A, 0x4E, 0xE0);
    private static final Color C_RIGHT_BG     = new Color(0x0F, 0x0B, 0x24);
    private static final Color C_FIELD_BG     = new Color(0x1C, 0x17, 0x38);
    private static final Color C_FIELD_BORDER = new Color(0x35, 0x2D, 0x60);
    private static final Color C_LABEL        = new Color(0x7B, 0x72, 0xAA);
    private static final Color C_WHITE        = Color.WHITE;
    private static final Color C_MUTED        = new Color(0x9E, 0x98, 0xC0);
    private static final Color C_FOOTER       = new Color(0x55, 0x50, 0x75);

    // Ancho fijo del formulario — garantiza simetría perfecta
    private static final int FORM_W = 300;

    private JTextField     txtUsuario;
    private JPasswordField txtPassword;

    public Login() {
        setTitle("Dolusa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildFormPanel(), BorderLayout.CENTER);
    }

    // ────────────────────────────────────────────────────────────────────────
    // SIDEBAR IZQUIERDO
    // ────────────────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel panel = new GradientPanel(C_SIDEBAR_TOP, C_SIDEBAR_BOT);
        panel.setPreferredSize(new Dimension(320, 0));
        panel.setLayout(new GridBagLayout()); // centra el inner perfectamente

        JPanel inner = new JPanel(new GridBagLayout());
        inner.setOpaque(false);
        inner.setPreferredSize(new Dimension(220, 260));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.CENTER;
        gc.weightx = 1.0;

        // Logo
        LogoCircle logo = new LogoCircle(60, C_PURPLE, "D");
        gc.gridy = 0; gc.insets = new Insets(0, 0, 16, 0);
        addCentered(inner, logo, gc);

        // Marca
        gc.gridy = 1; gc.insets = new Insets(0, 0, 6, 0);
        inner.add(makeLabel("DOLUSA", new Font("Segoe UI", Font.BOLD, 28), C_WHITE, SwingConstants.CENTER), gc);

        // Tagline
        gc.gridy = 2; gc.insets = new Insets(0, 0, 28, 0);
        inner.add(makeLabel("Discoteca & Club Nocturno",
                new Font("Segoe UI", Font.ITALIC, 13), C_PURPLE, SwingConstants.CENTER), gc);

        // Separador
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x35, 0x2D, 0x60));
        gc.gridy = 3; gc.insets = new Insets(0, 20, 20, 20);
        inner.add(sep, gc);

        // Descripción
        gc.gridy = 4; gc.insets = new Insets(0, 0, 0, 0);
        inner.add(makeLabel("Panel de Administración",
                new Font("Segoe UI", Font.PLAIN, 12), C_MUTED, SwingConstants.CENTER), gc);

        panel.add(inner);
        return panel;
    }

    // ────────────────────────────────────────────────────────────────────────
    // PANEL DERECHO — GridBagLayout para simetría exacta
    // ────────────────────────────────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(C_RIGHT_BG);

        // Contenedor de ancho fijo — todo alineado al mismo eje
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(FORM_W, 360));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill  = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        // Título
        gc.gridy = 0; gc.insets = new Insets(0, 0, 4, 0);
        form.add(makeLabel("Bienvenido de vuelta",
                new Font("Segoe UI", Font.BOLD, 22), C_WHITE, SwingConstants.CENTER), gc);

        // Subtítulo
        gc.gridy = 1; gc.insets = new Insets(0, 0, 28, 0);
        form.add(makeLabel("Ingresa tus credenciales para acceder",
                new Font("Segoe UI", Font.PLAIN, 12), C_MUTED, SwingConstants.CENTER), gc);

        // Label usuario
        gc.gridy = 2; gc.insets = new Insets(0, 0, 5, 0);
        form.add(makeLabel("USUARIO", new Font("Segoe UI", Font.BOLD, 11), C_LABEL, SwingConstants.LEFT), gc);

        // Campo usuario
        txtUsuario = new JTextField("admin");
        styleInput(txtUsuario);
        gc.gridy = 3; gc.insets = new Insets(0, 0, 14, 0);
        form.add(txtUsuario, gc);

        // Label contraseña
        gc.gridy = 4; gc.insets = new Insets(0, 0, 5, 0);
        form.add(makeLabel("CONTRASEÑA", new Font("Segoe UI", Font.BOLD, 11), C_LABEL, SwingConstants.LEFT), gc);

        // Campo contraseña
        txtPassword = new JPasswordField("admin123");
        styleInput(txtPassword);
        gc.gridy = 5; gc.insets = new Insets(0, 0, 24, 0);
        form.add(txtPassword, gc);

        // Botón
        PurpleButton btn = new PurpleButton("Ingresar al sistema");
        btn.addActionListener(e -> abrirDashboard());
        gc.gridy = 6; gc.insets = new Insets(0, 0, 18, 0);
        form.add(btn, gc);

        // Pie
        gc.gridy = 7; gc.insets = new Insets(0, 0, 0, 0);
        form.add(makeLabel("Solo personal autorizado · Dolusa © 2026",
                new Font("Segoe UI", Font.PLAIN, 11), C_FOOTER, SwingConstants.CENTER), gc);

        panel.add(form);
        return panel;
    }

    // ── Lógica ───────────────────────────────────────────────────────────────
    private void abrirDashboard() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa usuario y contraseña.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new Dashboard().setVisible(true);
        this.dispose();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private JLabel makeLabel(String text, Font font, Color color, int align) {
        JLabel lbl = new JLabel(text, align);
        lbl.setFont(font);
        lbl.setForeground(color);
        return lbl;
    }

    private void styleInput(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setForeground(C_WHITE);
        tf.setBackground(C_FIELD_BG);
        tf.setCaretColor(C_WHITE);
        tf.setPreferredSize(new Dimension(FORM_W, 42));
        tf.setMinimumSize(new Dimension(FORM_W, 42));
        tf.setBorder(new CompoundBorder(
            new LineBorder(C_FIELD_BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
    }

    private void addCentered(JPanel panel, JComponent comp, GridBagConstraints gc) {
        gc.fill = GridBagConstraints.NONE;
        gc.anchor = GridBagConstraints.CENTER;
        panel.add(comp, gc);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.CENTER;
    }

    // ── Componentes custom ───────────────────────────────────────────────────

    static class GradientPanel extends JPanel {
        private final Color top, bot;
        GradientPanel(Color top, Color bot) { this.top = top; this.bot = bot; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), bot));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    static class LogoCircle extends JPanel {
        private final int sz; private final Color bg; private final String letter;
        LogoCircle(int sz, Color bg, String letter) {
            this.sz = sz; this.bg = bg; this.letter = letter;
            setOpaque(false);
            setPreferredSize(new Dimension(sz, sz));
            setMinimumSize(new Dimension(sz, sz));
            setMaximumSize(new Dimension(sz, sz));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillOval(0, 0, sz, sz);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, sz / 2));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(letter, (sz - fm.stringWidth(letter)) / 2,
                    (sz - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    static class PurpleButton extends JButton {
        private static final Color NRM = new Color(0x7B, 0x5E, 0xF8);
        private static final Color HOV = new Color(0x6A, 0x4E, 0xE0);
        private Color cur = NRM;
        PurpleButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(Color.WHITE);
            setFocusPainted(false); setBorderPainted(false);
            setContentAreaFilled(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(0, 44));
            setMinimumSize(new Dimension(0, 44));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { cur = HOV; repaint(); }
                public void mouseExited (MouseEvent e) { cur = NRM; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(cur);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new Login().setVisible(true);
        });
    }
}