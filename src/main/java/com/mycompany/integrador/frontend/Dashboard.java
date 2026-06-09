package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class Dashboard extends JFrame {

    // ── Paleta ───────────────────────────────────────────────────────────────
    static final Color C_SIDEBAR    = new Color(0x11, 0x0B, 0x26);
    static final Color C_SIDEBAR_H  = new Color(0x22, 0x18, 0x40);
    static final Color C_SIDEBAR_AC = new Color(0x2A, 0x1F, 0x50);
    static final Color C_ACCENT     = new Color(0x7B, 0x5E, 0xF8);
    static final Color C_BG         = new Color(0xF1, 0xEF, 0xE8);
    static final Color C_WHITE      = Color.WHITE;
    static final Color C_TEXT       = new Color(0x1A, 0x1A, 0x18);
    static final Color C_MUTED      = new Color(0x88, 0x87, 0x80);
    static final Color C_BORDER     = new Color(0xD3, 0xD1, 0xC7);
    static final Font  F_MAIN       = new Font("Segoe UI", Font.PLAIN,  13);
    static final Font  F_BOLD       = new Font("Segoe UI", Font.BOLD,   13);
    static final Font  F_SMALL      = new Font("Segoe UI", Font.PLAIN,  11);

    private JPanel     contenido;
    private CardLayout cardLayout;
    private NavItem    itemActivo;

    public Dashboard() {
        setTitle("Dolusa — Panel de administración");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 560));
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contenido  = new JPanel(cardLayout);
        contenido.setBackground(C_BG);

        // ── Paneles principales ─────────────────────────────────────────────
        contenido.add(new PanelDashboard(this), "dashboard");
        contenido.add(new PanelEventos(this),   "eventos");
        contenido.add(new PanelReservas(this),  "reservas");
        contenido.add(new PanelPagos(this),     "pagos");
        contenido.add(new PanelAreas(this),     "areas");
        contenido.add(new PanelUsuarios(this),  "usuarios");

        root.add(contenido, BorderLayout.CENTER);
        mostrarPanel("dashboard");
    }

    // ────────────────────────────────────────────────────────────────────────
    // SIDEBAR
    // ────────────────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel();
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(C_SIDEBAR);
        sb.setPreferredSize(new Dimension(210, 0));

        // ── Marca ─────────────────────────────────────────────────────────
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 14));
        brand.setBackground(C_SIDEBAR);
        brand.setMaximumSize(new Dimension(210, 64));

        JPanel logo = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("D",
                    (getWidth()  - fm.stringWidth("D")) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        logo.setOpaque(false);
        logo.setPreferredSize(new Dimension(34, 34));

        JPanel brandTxt = new JPanel();
        brandTxt.setLayout(new BoxLayout(brandTxt, BoxLayout.Y_AXIS));
        brandTxt.setBackground(C_SIDEBAR);

        JLabel lbrand = new JLabel("Dolusa");
        lbrand.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbrand.setForeground(Color.WHITE);

        JLabel lsubbrand = new JLabel("Panel admin");
        lsubbrand.setFont(F_SMALL);
        lsubbrand.setForeground(new Color(0x70, 0x68, 0x98));

        brandTxt.add(lbrand);
        brandTxt.add(lsubbrand);
        brand.add(logo);
        brand.add(brandTxt);
        sb.add(brand);

        // ── Navegación ────────────────────────────────────────────────────
        sb.add(separadorSidebar());
        sb.add(seccionLabel("Gestión"));

        NavItem navDash = new NavItem("Dashboard", "dashboard", true);
        NavItem navEv   = new NavItem("Eventos",   "eventos",   false);
        NavItem navRes  = new NavItem("Reservas",  "reservas",  false);
        NavItem navPag  = new NavItem("Pagos",     "pagos",     false);

        itemActivo = navDash;

        for (NavItem item : new NavItem[]{navDash, navEv, navRes, navPag}) {
            sb.add(item);
            item.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (!item.panelKey.isEmpty()) {
                        setActivo(item);
                        mostrarPanel(item.panelKey);
                    }
                }
                @Override public void mouseEntered(MouseEvent e) { item.setHover(true); }
                @Override public void mouseExited (MouseEvent e) { item.setHover(false); }
            });
        }

        sb.add(Box.createVerticalStrut(8));
        sb.add(separadorSidebar());
        sb.add(seccionLabel("Configuración"));

        // ── Áreas y Usuarios (ahora con navegación real) ───────────────────
        NavItem navAreas   = new NavItem("Áreas",    "areas",   false);
        NavItem navUsuarios = new NavItem("Usuarios", "usuarios", false);

        for (NavItem item : new NavItem[]{navAreas, navUsuarios}) {
            sb.add(item);
            item.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    setActivo(item);
                    mostrarPanel(item.panelKey);
                }
                @Override public void mouseEntered(MouseEvent e) { item.setHover(true); }
                @Override public void mouseExited (MouseEvent e) { item.setHover(false); }
            });
        }

        sb.add(Box.createVerticalGlue());

        // ── Pie de sidebar ────────────────────────────────────────────────
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        pie.setBackground(new Color(0x09, 0x05, 0x18));
        pie.setMaximumSize(new Dimension(210, 54));

        JPanel avatar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("A",
                    (getWidth()  - fm.stringWidth("A")) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(28, 28));

        JLabel lu = new JLabel("admin");
        lu.setFont(F_SMALL);
        lu.setForeground(new Color(0x80, 0x78, 0xA8));

        pie.add(avatar);
        pie.add(lu);
        sb.add(pie);

        return sb;
    }

    // ────────────────────────────────────────────────────────────────────────
    // NavItem — componente propio con estados sólidos
    // ────────────────────────────────────────────────────────────────────────
    class NavItem extends JPanel {
        final String panelKey;
        private boolean activo;
        private boolean hover;

        private static final Color BG_IDLE   = new Color(0x11, 0x0B, 0x26);
        private static final Color BG_HOVER  = new Color(0x1E, 0x15, 0x3C);
        private static final Color BG_ACTIVE = new Color(0x27, 0x1D, 0x50);
        private static final Color ACC_ON    = new Color(0x7B, 0x5E, 0xF8);
        private static final Color ACC_OFF   = new Color(0x11, 0x0B, 0x26);
        private static final Color TXT_ON    = Color.WHITE;
        private static final Color TXT_OFF   = new Color(0x9A, 0x92, 0xBF);

        private final JPanel acento;
        private final JLabel label;

        NavItem(String titulo, String panelKey, boolean activo) {
            this.panelKey = panelKey;
            this.activo   = activo;
            this.hover    = false;

            setLayout(new FlowLayout(FlowLayout.LEFT, 14, 0));
            setOpaque(true);
            setMaximumSize(new Dimension(210, 40));
            setPreferredSize(new Dimension(210, 40));
            setCursor(panelKey.isEmpty() ? Cursor.getDefaultCursor()
                    : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            acento = new JPanel();
            acento.setPreferredSize(new Dimension(3, 20));
            acento.setOpaque(true);

            label = new JLabel(titulo);
            label.setFont(F_MAIN);

            add(acento);
            add(label);
            refresh();
        }

        void setActivo(boolean v) { this.activo = v; refresh(); }
        void setHover (boolean v) { this.hover  = v; refresh(); }

        private void refresh() {
            Color bg  = activo ? BG_ACTIVE : (hover ? BG_HOVER : BG_IDLE);
            Color acc = activo ? ACC_ON    : ACC_OFF;
            Color txt = activo ? TXT_ON    : TXT_OFF;
            setBackground(bg);
            acento.setBackground(acc);
            label.setForeground(txt);
            repaint();
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // Gestión del ítem activo
    // ────────────────────────────────────────────────────────────────────────
    private void setActivo(NavItem nuevo) {
        if (itemActivo != null) itemActivo.setActivo(false);
        nuevo.setActivo(true);
        itemActivo = nuevo;
    }

    // ── Helpers sidebar ──────────────────────────────────────────────────────
    private JSeparator separadorSidebar() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x2A, 0x22, 0x48));
        sep.setBackground(new Color(0x2A, 0x22, 0x48));
        sep.setMaximumSize(new Dimension(210, 1));
        return sep;
    }

    private JLabel seccionLabel(String texto) {
        JLabel lbl = new JLabel(texto.toUpperCase());
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(new Color(0x55, 0x4E, 0x78));
        lbl.setBorder(new EmptyBorder(12, 16, 4, 0));
        lbl.setMaximumSize(new Dimension(210, 28));
        return lbl;
    }

    public void mostrarPanel(String key) {
        cardLayout.show(contenido, key);
    }

    // ── Helpers de tarjetas (usados por sub-paneles) ─────────────────────────
    public static JPanel tarjeta() {
        JPanel p = new JPanel();
        p.setBackground(C_WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(14, 16, 14, 16)
        ));
        return p;
    }

    public static JPanel statCard(String label, String valor, String sub) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(C_WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(14, 16, 14, 16)
        ));
        JLabel lLbl = new JLabel(label);
        lLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lLbl.setForeground(C_MUTED);

        JLabel lVal = new JLabel(valor);
        lVal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lVal.setForeground(C_TEXT);

        JLabel lSub = new JLabel(sub);
        lSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lSub.setForeground(C_MUTED);

        p.add(lLbl);
        p.add(Box.createVerticalStrut(4));
        p.add(lVal);
        p.add(Box.createVerticalStrut(2));
        p.add(lSub);
        return p;
    }

    // Punto de entrada directa (opcional)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new Dashboard().setVisible(true);
        });
    }
}