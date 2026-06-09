package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class PanelAreas extends JPanel {

    private final Dashboard frame;
    private CardLayout cl;
    private JPanel cards;

    public PanelAreas(Dashboard frame) {
        this.frame = frame;
        setBackground(Dashboard.C_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        cl = new CardLayout();
        cards = new JPanel(cl);
        cards.setOpaque(false);
        cards.add(buildLista(), "lista");
        cards.add(buildFormulario(), "form");
        add(cards, BorderLayout.CENTER);
        cl.show(cards, "lista");
    }

    // ── Lista de áreas ───────────────────────────────────────────────────────
    private JPanel buildLista() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 0, 0));
        JLabel titulo = new JLabel("Áreas de la discoteca");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);
        JButton btnNueva = btnPrimario("+ Nueva área");
        btnNueva.addActionListener(e -> cl.show(cards, "form"));
        header.add(titulo, BorderLayout.WEST);
        header.add(btnNueva, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        // ── Parte central: tabla izquierda + mapa derecha ────────────────────
        JPanel centro = new JPanel(new GridLayout(1, 2, 14, 0));
        centro.setOpaque(false);

        // Tabla
        String[] cols = {"#", "Nombre", "Tipo", "Piso", "Cap.", "Precio", "Reservable", "Estado"};
        Object[][] datos = {
            {"1", "Entrada / Recepción", "Servicio", "1", "40",  "S/ 0",   "No", "activa"},
            {"2", "Barra principal",     "Barra",    "1", "60",  "S/ 20",  "Sí", "activa"},
            {"3", "Baños",               "Servicio", "1", "—",   "S/ 0",   "No", "activa"},
            {"4", "Pista de baile",      "Pista",    "1", "200", "S/ 15",  "Sí", "activa"},
            {"5", "Zona VIP",            "VIP",      "2", "30",  "S/ 80",  "Sí", "activa"},
            {"6", "Terraza",             "Terraza",  "2", "80",  "S/ 30",  "Sí", "activa"},
            {"7", "Zona lounge",         "Lounge",   "2", "50",  "S/ 25",  "Sí", "activa"},
            {"8", "DJ Booth",            "Servicio", "2", "—",   "S/ 0",   "No", "activa"},
        };

        DefaultTableModel model = new DefaultTableModel(datos, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = buildTable(model);
        tabla.getColumnModel().getColumn(0).setMaxWidth(28);
        tabla.getColumnModel().getColumn(3).setMaxWidth(40);
        tabla.getColumnModel().getColumn(4).setMaxWidth(46);
        tabla.getColumnModel().getColumn(6).setMaxWidth(76);

        // Renderer reservable
        tabla.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(val.toString(), SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                l.setOpaque(true);
                l.setBackground("Sí".equals(val.toString())
                    ? new Color(0xD6,0xF5,0xE3) : new Color(0xF1,0xEF,0xE8));
                l.setForeground("Sí".equals(val.toString())
                    ? new Color(0x0F,0x6E,0x56) : new Color(0x5F,0x5E,0x5A));
                if (sel) l.setBackground(new Color(0xEE,0xED,0xFE));
                return l;
            }
        });

        // Renderer estado
        tabla.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(" " + val + " ", SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                l.setOpaque(true);
                l.setBackground("activa".equals(val.toString())
                    ? new Color(0xD6,0xF5,0xE3) : new Color(0xFC,0xEB,0xEB));
                l.setForeground("activa".equals(val.toString())
                    ? new Color(0x0F,0x6E,0x56) : new Color(0xA3,0x2D,0x2D));
                return l;
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            BorderFactory.createEmptyBorder()
        ));
        scroll.getViewport().setBackground(Color.WHITE);
        centro.add(scroll);

        // ── Mapa de la discoteca ─────────────────────────────────────────────
        centro.add(buildMapa());

        p.add(centro, BorderLayout.CENTER);
        return p;
    }

    // ── Mapa visual de los dos pisos ─────────────────────────────────────────
    private JPanel buildMapa() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(14, 14, 14, 14)
        ));

        JLabel lTitulo = new JLabel("Distribución de la discoteca");
        lTitulo.setFont(Dashboard.F_BOLD);
        lTitulo.setForeground(Dashboard.C_TEXT);
        lTitulo.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(lTitulo);
        wrapper.add(Box.createVerticalStrut(4));

        JLabel lSub = new JLabel("Vista por piso — áreas reservables marcadas con ●");
        lSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lSub.setForeground(Dashboard.C_MUTED);
        lSub.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(lSub);
        wrapper.add(Box.createVerticalStrut(12));

        // ── Piso 1 ────────────────────────────────────────────────────────────
        wrapper.add(pisoLabel("Piso 1"));
        wrapper.add(Box.createVerticalStrut(6));

        JPanel fila1a = new JPanel(new GridLayout(1, 3, 6, 0));
        fila1a.setOpaque(false);
        fila1a.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        fila1a.add(zonaChip("Entrada", "Servicio", false, new Color(0xF1,0xEF,0xE8), new Color(0x5F,0x5E,0x5A)));
        fila1a.add(zonaChip("Barra", "Reservable ●", true, new Color(0xEE,0xED,0xFE), new Color(0x3C,0x34,0x89)));
        fila1a.add(zonaChip("Baños", "Servicio", false, new Color(0xF1,0xEF,0xE8), new Color(0x5F,0x5E,0x5A)));
        fila1a.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(fila1a);
        wrapper.add(Box.createVerticalStrut(6));

        JPanel fila1b = new JPanel(new GridLayout(1, 1, 0, 0));
        fila1b.setOpaque(false);
        fila1b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        fila1b.add(zonaChip("Pista de baile", "Reservable ●  ·  cap. 200", true,
            new Color(0xFD,0xF0,0xED), new Color(0x8B,0x2E,0x12)));
        fila1b.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(fila1b);
        wrapper.add(Box.createVerticalStrut(12));

        // ── Piso 2 ────────────────────────────────────────────────────────────
        wrapper.add(pisoLabel("Piso 2"));
        wrapper.add(Box.createVerticalStrut(6));

        JPanel fila2a = new JPanel(new GridLayout(1, 2, 6, 0));
        fila2a.setOpaque(false);
        fila2a.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        fila2a.add(zonaChip("Zona VIP", "Reservable ●  ·  cap. 30", true,
            new Color(0xFE,0xF3,0xDC), new Color(0x7A,0x45,0x0A)));
        fila2a.add(zonaChip("Terraza", "Reservable ●  ·  cap. 80", true,
            new Color(0xE8,0xF5,0xE2), new Color(0x2E,0x6B,0x0F)));
        fila2a.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(fila2a);
        wrapper.add(Box.createVerticalStrut(6));

        JPanel fila2b = new JPanel(new GridLayout(1, 2, 6, 0));
        fila2b.setOpaque(false);
        fila2b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        fila2b.add(zonaChip("Zona lounge", "Reservable ●  ·  cap. 50", true,
            new Color(0xFC,0xEA,0xF3), new Color(0x7A,0x26,0x53)));
        fila2b.add(zonaChip("DJ Booth", "Solo staff", false,
            new Color(0xF1,0xEF,0xE8), new Color(0x5F,0x5E,0x5A)));
        fila2b.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(fila2b);

        wrapper.add(Box.createVerticalGlue());

        // Leyenda
        wrapper.add(Box.createVerticalStrut(12));
        JSeparator sep = new JSeparator();
        sep.setForeground(Dashboard.C_BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(sep);
        wrapper.add(Box.createVerticalStrut(8));

        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leyenda.setOpaque(false);
        leyenda.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        leyenda.setAlignmentX(LEFT_ALIGNMENT);
        leyenda.add(leyendaItem("● Reservable", new Color(0x3C,0x34,0x89)));
        leyenda.add(leyendaItem("■ Solo staff / servicio", new Color(0x88,0x87,0x80)));
        wrapper.add(leyenda);

        return wrapper;
    }

    private JPanel zonaChip(String nombre, String detalle, boolean reservable,
                             Color bgColor, Color textColor) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(bgColor);
        p.setBorder(new CompoundBorder(
            new LineBorder(textColor.brighter(), 1, true),
            new EmptyBorder(7, 10, 7, 10)
        ));

        JLabel lNombre = new JLabel(nombre);
        lNombre.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lNombre.setForeground(textColor);
        lNombre.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lDetalle = new JLabel(detalle);
        lDetalle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lDetalle.setForeground(textColor);
        lDetalle.setAlignmentX(LEFT_ALIGNMENT);

        p.add(lNombre);
        p.add(Box.createVerticalStrut(2));
        p.add(lDetalle);
        return p;
    }

    private JLabel pisoLabel(String texto) {
        JLabel l = new JLabel(texto.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(Dashboard.C_MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JLabel leyendaItem(String texto, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        l.setForeground(color);
        return l;
    }

    // ── Formulario nueva área ────────────────────────────────────────────────
    private JPanel buildFormulario() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        JButton btnVolver = btnSecundario("← Volver");
        btnVolver.addActionListener(e -> cl.show(cards, "lista"));
        JLabel titulo = new JLabel("   Nueva área");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);
        header.add(btnVolver);
        header.add(titulo);
        p.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(24, 28, 24, 28)
        ));

        JPanel fila1 = filaForm();
        fila1.add(formGroup("Nombre del área", new JTextField("Zona VIP")));
        JComboBox<String> cbTipo = new JComboBox<>(new String[]{"VIP","Pista","Barra","Terraza","Lounge","Servicio"});
        cbTipo.setFont(Dashboard.F_MAIN);
        fila1.add(formGroup("Tipo", cbTipo));
        form.add(fila1);
        form.add(Box.createVerticalStrut(14));

        JPanel fila2 = filaForm();
        JComboBox<String> cbPiso = new JComboBox<>(new String[]{"Piso 1","Piso 2"});
        cbPiso.setFont(Dashboard.F_MAIN);
        fila2.add(formGroup("Piso", cbPiso));
        fila2.add(formGroup("Capacidad (personas)", new JTextField("30")));
        form.add(fila2);
        form.add(Box.createVerticalStrut(14));

        JPanel fila3 = filaForm();
        fila3.add(formGroup("Precio base (S/)", new JTextField("80.00")));
        JPanel grupoRes = new JPanel(new BorderLayout());
        grupoRes.setOpaque(false);
        JLabel lrLabel = new JLabel("Reservable por clientes");
        lrLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lrLabel.setForeground(Dashboard.C_MUTED);
        JCheckBox cbReservable = new JCheckBox("Sí, los clientes pueden reservar esta área");
        cbReservable.setFont(Dashboard.F_MAIN);
        cbReservable.setForeground(Dashboard.C_TEXT);
        cbReservable.setOpaque(false);
        cbReservable.setSelected(true);
        grupoRes.add(lrLabel, BorderLayout.NORTH);
        grupoRes.add(cbReservable, BorderLayout.CENTER);
        fila3.add(grupoRes);
        form.add(fila3);
        form.add(Box.createVerticalStrut(14));

        JTextArea desc = new JTextArea("Zona exclusiva con servicio dedicado.", 3, 0);
        desc.setFont(Dashboard.F_MAIN);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        JPanel descGrp = formGroup("Descripción (opcional)", desc);
        descGrp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        form.add(descGrp);
        form.add(Box.createVerticalStrut(24));

        JPanel bots = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bots.setOpaque(false);
        bots.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JButton btnCancelar = btnSecundario("Cancelar");
        JButton btnGuardar = btnPrimario("Guardar área");
        btnCancelar.addActionListener(e -> cl.show(cards, "lista"));
        btnGuardar.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Área guardada correctamente.", "Listo", JOptionPane.INFORMATION_MESSAGE);
            cl.show(cards, "lista");
        });
        bots.add(btnCancelar);
        bots.add(btnGuardar);
        form.add(bots);

        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        form.setMaximumSize(new Dimension(600, 600));
        wrap.add(form);
        p.add(wrap, BorderLayout.CENTER);
        return p;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private JTable buildTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(Dashboard.F_MAIN);
        t.setForeground(Dashboard.C_TEXT);
        t.setRowHeight(32);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setBackground(Color.WHITE);
        t.setSelectionBackground(new Color(0xEE,0xED,0xFE));
        t.setSelectionForeground(Dashboard.C_TEXT);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.PLAIN, 11));
        t.getTableHeader().setForeground(Dashboard.C_MUTED);
        t.getTableHeader().setBackground(Color.WHITE);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Dashboard.C_BORDER));
        return t;
    }

    private JPanel filaForm() {
        JPanel p = new JPanel(new GridLayout(1, 2, 14, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        return p;
    }

    private JPanel formGroup(String label, JComponent campo) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(Dashboard.C_MUTED);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        campo.setAlignmentX(LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        if (campo instanceof JTextField tf) {
            tf.setFont(Dashboard.F_MAIN);
            tf.setBorder(new CompoundBorder(
                new LineBorder(Dashboard.C_BORDER, 1, true),
                new EmptyBorder(4, 10, 4, 10)
            ));
        }
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        p.add(campo);
        return p;
    }

    private JButton btnPrimario(String texto) {
        JButton b = new JButton(texto);
        b.setFont(Dashboard.F_BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(0x53,0x4A,0xB7));
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton btnSecundario(String texto) {
        JButton b = new JButton(texto);
        b.setFont(Dashboard.F_MAIN);
        b.setForeground(Dashboard.C_MUTED);
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setBorder(new LineBorder(Dashboard.C_BORDER, 1, true));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}