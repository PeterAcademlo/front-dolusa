package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class Dashboard extends JFrame {

    // ── Paleta refinada ──────────────────────────────────────────────────────
    static final Color C_SIDEBAR      = new Color(0x0D, 0x0A, 0x1F);   // azul noche
    static final Color C_SIDEBAR_H    = new Color(0x1C, 0x15, 0x3A);
    static final Color C_SIDEBAR_AC   = new Color(0x23, 0x1B, 0x48);
    static final Color C_ACCENT       = new Color(0x7C, 0x5F, 0xFF);   // violeta vibrante
    static final Color C_ACCENT_SOFT  = new Color(0x9E, 0x85, 0xFF);
    static final Color C_ACCENT_DARK  = new Color(0x5A, 0x40, 0xD0);
    static final Color C_ACCENT_GLOW  = new Color(0x7C, 0x5F, 0xFF, 40); // semi-transparente
    static final Color C_BG           = new Color(0xF5, 0xF3, 0xFC);   // lavanda muy suave
    static final Color C_CARD         = Color.WHITE;
    static final Color C_TEXT         = new Color(0x12, 0x0F, 0x2B);
    static final Color C_MUTED        = new Color(0x8A, 0x85, 0xA8);
    static final Color C_BORDER       = new Color(0xE4, 0xE1, 0xF4);
    static final Color C_BORDER_LIGHT = new Color(0xF0, 0xEE, 0xFA);
    static final Color C_SUCCESS      = new Color(0x22, 0xC5, 0x8B);
    static final Color C_WARNING      = new Color(0xF5, 0xA6, 0x23);
    static final Color C_DANGER       = new Color(0xF5, 0x5A, 0x5A);
    static final Color C_INFO         = new Color(0x3B, 0xA9, 0xFF);

    static final Font F_MAIN   = new Font("Segoe UI", Font.PLAIN,  13);
    static final Font F_BOLD   = new Font("Segoe UI", Font.BOLD,   13);
    static final Font F_SMALL  = new Font("Segoe UI", Font.PLAIN,  11);
    static final Font F_TITLE  = new Font("Segoe UI", Font.BOLD,   20);

    private JPanel     contenido;
    private CardLayout cardLayout;
    private NavItem    itemActivo;

    public Dashboard() {
        ApiClient.init("admin", "admin123");
        setTitle("Dolusa — Panel de administración");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(920, 580));
        // Eliminar borde nativo para look más moderno
        setUndecorated(false);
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

        contenido.add(new PanelDashboard(this), "dashboard");
        contenido.add(new PanelEventos(this),   "eventos");
        contenido.add(new PanelReservas(this),  "reservas");
        contenido.add(new PanelPagos(this),     "pagos");
        contenido.add(new PanelAreas(this),     "areas");
        contenido.add(new PanelUsuarios(this),  "usuarios");

        root.add(contenido, BorderLayout.CENTER);
        mostrarPanel("dashboard");
    }

    // ── Sidebar ──────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Degradado sutil en el borde derecho del sidebar
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(
                    getWidth() - 1, 0, new Color(0x7C, 0x5F, 0xFF, 30),
                    getWidth(),     0, new Color(0x7C, 0x5F, 0xFF, 0)
                ));
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());
                g2.dispose();
            }
        };
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(C_SIDEBAR);
        sb.setPreferredSize(new Dimension(216, 0));

        // ── Brand ────────────────────────────────────────────────────────────
        sb.add(Box.createVerticalStrut(6));
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        brand.setBackground(C_SIDEBAR);
        brand.setMaximumSize(new Dimension(216, 62));

        // Logo con efecto de glow
        JPanel logo = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Sombra / glow
                g2.setColor(new Color(0x7C, 0x5F, 0xFF, 60));
                g2.fillOval(2, 2, getWidth() - 2, getHeight() - 2);
                // Fondo degradado
                GradientPaint gp = new GradientPaint(0, 0, C_ACCENT, getWidth(), getHeight(), C_ACCENT_DARK);
                g2.setPaint(gp);
                g2.fillOval(0, 0, getWidth() - 2, getHeight() - 2);
                // Letra
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
                FontMetrics fm = g2.getFontMetrics();
                String letter = "D";
                g2.drawString(letter,
                    (getWidth()  - 2 - fm.stringWidth(letter)) / 2,
                    (getHeight() - 2 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        logo.setOpaque(false);
        logo.setPreferredSize(new Dimension(36, 36));

        JPanel brandTxt = new JPanel();
        brandTxt.setLayout(new BoxLayout(brandTxt, BoxLayout.Y_AXIS));
        brandTxt.setBackground(C_SIDEBAR);

        JLabel lbrand = new JLabel("Dolusa");
        lbrand.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbrand.setForeground(Color.WHITE);

        JLabel lsubbrand = new JLabel("Panel de administración");
        lsubbrand.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lsubbrand.setForeground(new Color(0x64, 0x5A, 0x90));

        brandTxt.add(lbrand);
        brandTxt.add(lsubbrand);
        brand.add(logo);
        brand.add(brandTxt);
        sb.add(brand);

        sb.add(Box.createVerticalStrut(4));
        sb.add(separadorSidebar());
        sb.add(Box.createVerticalStrut(8));
        sb.add(seccionLabel("Gestión"));

        NavItem navDash = new NavItem("Dashboard",  "📊", "dashboard", true);
        NavItem navEv   = new NavItem("Eventos",    "📅", "eventos",   false);
        NavItem navRes  = new NavItem("Reservas",   "🎟", "reservas",  false);
        NavItem navPag  = new NavItem("Pagos",      "💳", "pagos",     false);
        itemActivo = navDash;

        for (NavItem item : new NavItem[]{navDash, navEv, navRes, navPag}) {
            sb.add(item);
            item.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (!item.panelKey.isEmpty()) { setActivo(item); mostrarPanel(item.panelKey); }
                }
                @Override public void mouseEntered(MouseEvent e) { item.setHover(true); }
                @Override public void mouseExited (MouseEvent e) { item.setHover(false); }
            });
        }

        sb.add(Box.createVerticalStrut(8));
        sb.add(separadorSidebar());
        sb.add(Box.createVerticalStrut(8));
        sb.add(seccionLabel("Configuración"));

        NavItem navAreas    = new NavItem("Áreas",    "🏛", "areas",    false);
        NavItem navUsuarios = new NavItem("Usuarios", "👥", "usuarios", false);

        for (NavItem item : new NavItem[]{navAreas, navUsuarios}) {
            sb.add(item);
            item.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { setActivo(item); mostrarPanel(item.panelKey); }
                @Override public void mouseEntered(MouseEvent e) { item.setHover(true); }
                @Override public void mouseExited (MouseEvent e) { item.setHover(false); }
            });
        }

        sb.add(Box.createVerticalGlue());

        // ── Cerrar sesión ─────────────────────────────────────────────────────
        sb.add(separadorSidebar());

        JPanel btnCerrar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        btnCerrar.setBackground(C_SIDEBAR);
        btnCerrar.setMaximumSize(new Dimension(216, 44));
        btnCerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Icono de salida (pequeño círculo rojo)
        JPanel iconCerrar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xF5, 0x5A, 0x5A, 180));
                g2.fillOval(2, 2, 8, 8);
                g2.dispose();
            }
        };
        iconCerrar.setOpaque(false);
        iconCerrar.setPreferredSize(new Dimension(12, 14));

        JLabel lblCerrar = new JLabel("Cerrar sesión");
        lblCerrar.setFont(F_SMALL);
        lblCerrar.setForeground(new Color(0xF5, 0x6C, 0x6C));

        btnCerrar.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btnCerrar.setBackground(new Color(0x2A, 0x0D, 0x0D));
                lblCerrar.setForeground(new Color(0xFF, 0x8A, 0x8A));
            }
            @Override public void mouseExited(MouseEvent e) {
                btnCerrar.setBackground(C_SIDEBAR);
                lblCerrar.setForeground(new Color(0xF5, 0x6C, 0x6C));
            }
            @Override public void mouseClicked(MouseEvent e) { cerrarSesion(); }
        });
        btnCerrar.add(iconCerrar);
        btnCerrar.add(lblCerrar);
        sb.add(btnCerrar);

        // ── Pie (usuario) ──────────────────────────────────────────────────────
        JPanel pie = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0x7C, 0x5F, 0xFF, 18));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        pie.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 10));
        pie.setBackground(new Color(0x07, 0x04, 0x14));
        pie.setMaximumSize(new Dimension(216, 56));

        JPanel avatar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, C_ACCENT, getWidth(), getHeight(), C_ACCENT_DARK);
                g2.setPaint(gp);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("A",
                    (getWidth()  - 1 - fm.stringWidth("A")) / 2,
                    (getHeight() - 1 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(30, 30));

        JPanel userInfo = new JPanel();
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setOpaque(false);

        JLabel lu = new JLabel("admin");
        lu.setFont(F_BOLD);
        lu.setForeground(new Color(0xCC, 0xC5, 0xFF));

        JLabel lrole = new JLabel("Administrador");
        lrole.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lrole.setForeground(new Color(0x55, 0x4E, 0x78));

        userInfo.add(lu);
        userInfo.add(lrole);

        pie.add(avatar);
        pie.add(userInfo);
        sb.add(pie);

        return sb;
    }

    // ────────────────────────────────────────────────────────────────────────
    // NavItem mejorado con ícono
    // ────────────────────────────────────────────────────────────────────────
    class NavItem extends JPanel {
        final String panelKey;
        private boolean activo;
        private boolean hover;

        private final JPanel  acento;
        private final JLabel  iconLabel;
        private final JLabel  label;
        private final JPanel  inner;

        NavItem(String titulo, String icon, String panelKey, boolean activo) {
            this.panelKey = panelKey;
            this.activo   = activo;
            this.hover    = false;

            setLayout(new BorderLayout());
            setOpaque(true);
            setMaximumSize(new Dimension(216, 42));
            setPreferredSize(new Dimension(216, 42));
            setCursor(panelKey.isEmpty() ? Cursor.getDefaultCursor()
                    : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            // Barra de acento izquierda (redondeada)
            acento = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 4, getWidth(), getHeight() - 8, 3, 3);
                    g2.dispose();
                }
            };
            acento.setPreferredSize(new Dimension(4, 0));
            acento.setOpaque(false);

            inner = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
            inner.setOpaque(false);

            iconLabel = new JLabel(icon);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));

            label = new JLabel(titulo);
            label.setFont(F_MAIN);

            inner.add(iconLabel);
            inner.add(label);

            add(acento, BorderLayout.WEST);
            add(inner,  BorderLayout.CENTER);

            refresh();
        }

        void setActivo(boolean v) { this.activo = v; refresh(); }
        void setHover (boolean v) { this.hover  = v; refresh(); }

        private void refresh() {
            if (activo) {
                setBackground(new Color(0x23, 0x1B, 0x48));
                acento.setBackground(C_ACCENT);
                label.setForeground(Color.WHITE);
                label.setFont(F_BOLD);
                iconLabel.setForeground(C_ACCENT_SOFT);
            } else if (hover) {
                setBackground(new Color(0x1C, 0x15, 0x3A));
                acento.setBackground(new Color(0x7C, 0x5F, 0xFF, 80));
                label.setForeground(new Color(0xCC, 0xC5, 0xFF));
                label.setFont(F_MAIN);
                iconLabel.setForeground(new Color(0xCC, 0xC5, 0xFF));
            } else {
                setBackground(C_SIDEBAR);
                acento.setBackground(new Color(0, 0, 0, 0));
                label.setForeground(new Color(0x8A, 0x82, 0xB8));
                label.setFont(F_MAIN);
                iconLabel.setForeground(new Color(0x8A, 0x82, 0xB8));
            }
            repaint();
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private void setActivo(NavItem nuevo) {
        if (itemActivo != null) itemActivo.setActivo(false);
        nuevo.setActivo(true);
        itemActivo = nuevo;
    }

    private JSeparator separadorSidebar() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x20, 0x18, 0x40));
        sep.setBackground(new Color(0x20, 0x18, 0x40));
        sep.setMaximumSize(new Dimension(216, 1));
        return sep;
    }

    private JLabel seccionLabel(String texto) {
        JLabel lbl = new JLabel("  " + texto.toUpperCase());
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lbl.setForeground(new Color(0x48, 0x42, 0x68));
        lbl.setBorder(new EmptyBorder(4, 8, 6, 0));
        lbl.setMaximumSize(new Dimension(216, 26));
        return lbl;
    }

    private void cerrarSesion() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Estás seguro de que deseas cerrar sesión?",
            "Cerrar sesión",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }

    public void mostrarPanel(String key) {
        cardLayout.show(contenido, key);
    }

    // ── Fábrica de tarjetas ──────────────────────────────────────────────────

    /** Tarjeta genérica con borde y padding */
    public static JPanel tarjeta() {
        JPanel p = new JPanel();
        p.setBackground(C_CARD);
        p.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(16, 18, 16, 18)
        ));
        return p;
    }

    /**
     * Tarjeta de estadística mejorada con barra de acento superior y badge de color.
     * @param label      Etiqueta descriptiva
     * @param valor      Número o texto principal (grande)
     * @param sub        Subtexto pequeño (ej: "+ 12% este mes")
     * @param accentColor Color del indicador lateral (C_SUCCESS, C_WARNING, etc.)
     */
    public static JPanel statCard(String label, String valor, String sub, Color accentColor) {
        JPanel outer = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Sombra muy sutil
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 8));
                g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 2, 10, 10);
                g2.dispose();
            }
        };
        outer.setOpaque(false);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_CARD);
        p.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(0, 0, 0, 0)
        ));

        // Barra superior de acento
        JPanel topBar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, accentColor, getWidth(), 0,
                    accentColor.darker());
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        topBar.setPreferredSize(new Dimension(0, 3));
        topBar.setOpaque(false);

        // Contenido interior
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(C_CARD);
        content.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lLbl = new JLabel(label);
        lLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lLbl.setForeground(C_MUTED);

        JLabel lVal = new JLabel(valor);
        lVal.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lVal.setForeground(C_TEXT);

        // Badge de subtext con fondo tintado
        JPanel subPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        subPanel.setOpaque(false);

        JLabel lSub = new JLabel(sub) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = new Color(accentColor.getRed(), accentColor.getGreen(),
                    accentColor.getBlue(), 20);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lSub.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lSub.setForeground(accentColor.darker());
        lSub.setBorder(new EmptyBorder(2, 6, 2, 6));
        lSub.setOpaque(false);
        subPanel.add(lSub);

        content.add(lLbl);
        content.add(Box.createVerticalStrut(6));
        content.add(lVal);
        content.add(Box.createVerticalStrut(6));
        content.add(subPanel);

        p.add(topBar,   BorderLayout.NORTH);
        p.add(content,  BorderLayout.CENTER);
        outer.add(p,    BorderLayout.CENTER);
        return outer;
    }

    /**
     * Sobrecarga de compatibilidad sin color (usa el acento por defecto)
     */
    public static JPanel statCard(String label, String valor, String sub) {
        return statCard(label, valor, sub, C_ACCENT);
    }

    // ── Botón de acción primario ─────────────────────────────────────────────
    public static JButton btnPrimary(String texto) {
        JButton btn = new JButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isPressed()  ? C_ACCENT_DARK
                           : getModel().isRollover() ? C_ACCENT_SOFT
                           : C_ACCENT;
                GradientPaint gp = new GradientPaint(0, 0, base, 0, getHeight(), base.darker());
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()  - fm.stringWidth(getText())) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {} // sin borde nativo
        };
        btn.setFont(F_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 20, 34));
        return btn;
    }

    /** Botón secundario (contorno) */
    public static JButton btnSecondary(String texto) {
        JButton btn = new JButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover()
                    ? new Color(C_ACCENT.getRed(), C_ACCENT.getGreen(), C_ACCENT.getBlue(), 15)
                    : Color.WHITE;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                Color border = getModel().isRollover() ? C_ACCENT : C_BORDER;
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(getModel().isRollover() ? C_ACCENT : C_TEXT);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()  - fm.stringWidth(getText())) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        btn.setFont(F_MAIN);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 20, 34));
        return btn;
    }

    /**
     * Encabezado de sección reutilizable (título + subtítulo)
     */
    public static JPanel pageHeader(String titulo, String subtitulo) {
        JPanel h = new JPanel();
        h.setLayout(new BoxLayout(h, BoxLayout.Y_AXIS));
        h.setOpaque(false);
        h.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel lt = new JLabel(titulo);
        lt.setFont(F_TITLE);
        lt.setForeground(C_TEXT);

        JLabel ls = new JLabel(subtitulo);
        ls.setFont(F_SMALL);
        ls.setForeground(C_MUTED);

        h.add(lt);
        h.add(Box.createVerticalStrut(2));
        h.add(ls);
        return h;
    }

    // ── Main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Intentar Nimbus para renderizado más suave
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        // Personalizar Nimbus
                        UIManager.put("control",          C_BG);
                        UIManager.put("info",             C_BG);
                        UIManager.put("nimbusBase",       C_ACCENT);
                        UIManager.put("nimbusBlueGrey",   C_BG);
                        UIManager.put("nimbusLightBackground", Color.WHITE);
                        UIManager.put("text",             C_TEXT);
                        break;
                    }
                }
            } catch (Exception ignored) {
                try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
                catch (Exception ignored2) {}
            }
            new Dashboard().setVisible(true);
        });
    }
}