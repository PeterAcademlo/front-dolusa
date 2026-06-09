package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class PanelDashboard extends JPanel {

    private final Dashboard frame;

    public PanelDashboard(Dashboard frame) {
        this.frame = frame;
        setBackground(Dashboard.C_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        // ── Encabezado ───────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        JLabel titulo = new JLabel("Resumen del día");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);
        JLabel fecha = new JLabel("sábado, 3 de mayo de 2025  ·  Noche latina activa");
        fecha.setFont(Dashboard.F_SMALL);
        fecha.setForeground(Dashboard.C_MUTED);
        header.add(titulo, BorderLayout.WEST);
        header.add(fecha, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Cuerpo ───────────────────────────────────────────────────────────
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        // Stats grid
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        stats.add(Dashboard.statCard("Reservas hoy",    "12",      "3 pendientes de pago"));
        stats.add(Dashboard.statCard("Recaudado",       "S/ 1,840","evento activo"));
        stats.add(Dashboard.statCard("Evento activo",   "Noche latina", "22:00 — 05:00"));
        stats.add(Dashboard.statCard("Ocupación total", "68%",     "282 / 420 personas"));
        body.add(stats);
        body.add(Box.createVerticalStrut(14));

        // Fila inferior: tabla + barras
        JPanel inferior = new JPanel(new GridLayout(1, 2, 12, 0));
        inferior.setOpaque(false);

        // Tabla últimas reservas
        JPanel cardTabla = Dashboard.tarjeta();
        cardTabla.setLayout(new BorderLayout());
        JLabel tituloTabla = new JLabel("Últimas reservas");
        tituloTabla.setFont(Dashboard.F_BOLD);
        tituloTabla.setForeground(Dashboard.C_TEXT);
        tituloTabla.setBorder(new EmptyBorder(0, 0, 10, 0));
        cardTabla.add(tituloTabla, BorderLayout.NORTH);

        String[] cols = {"Cliente", "Área", "Personas", "Estado"};
        Object[][] datos = {
            {"Carlos Ramos",  "Zona VIP",   "4",  "confirmada"},
            {"María Torres",  "Terraza",    "6",  "pendiente"},
            {"Luis Mendoza",  "Pista",      "10", "confirmada"},
            {"Ana Pérez",     "Lounge",     "3",  "cancelada"},
            {"Pedro Solís",   "Barra",      "5",  "confirmada"},
        };
        JTable tabla = buildTable(cols, datos);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        cardTabla.add(scroll, BorderLayout.CENTER);
        inferior.add(cardTabla);

        // Barras de ocupación
        JPanel cardBarras = Dashboard.tarjeta();
        cardBarras.setLayout(new BoxLayout(cardBarras, BoxLayout.Y_AXIS));
        JLabel tituloBarras = new JLabel("Ocupación por área");
        tituloBarras.setFont(Dashboard.F_BOLD);
        tituloBarras.setForeground(Dashboard.C_TEXT);
        tituloBarras.setBorder(new EmptyBorder(0, 0, 12, 0));
        cardBarras.add(tituloBarras);

        String[][] areas = {
            {"Zona VIP",      "24","30",  "534AB7"},
            {"Pista de baile","145","200","1D9E75"},
            {"Terraza",       "52","80",  "BA7517"},
            {"Zona lounge",   "28","50",  "D4537E"},
            {"Barra principal","33","60", "378ADD"},
        };
        for (String[] a : areas) {
            cardBarras.add(barraArea(a[0], Integer.parseInt(a[1]), Integer.parseInt(a[2]),
                Color.decode("#" + a[3])));
            cardBarras.add(Box.createVerticalStrut(8));
        }
        inferior.add(cardBarras);

        body.add(inferior);
        add(body, BorderLayout.CENTER);
    }

    private JTable buildTable(String[] cols, Object[][] datos) {
        DefaultTableModel model = new DefaultTableModel(datos, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(model);
        t.setFont(Dashboard.F_MAIN);
        t.setForeground(Dashboard.C_TEXT);
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setBackground(Color.WHITE);
        t.setSelectionBackground(new Color(0xEE, 0xED, 0xFE));
        t.setSelectionForeground(Dashboard.C_TEXT);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.PLAIN, 11));
        t.getTableHeader().setForeground(Dashboard.C_MUTED);
        t.getTableHeader().setBackground(Color.WHITE);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Dashboard.C_BORDER));

        // Renderer de estado con badge de color
        t.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(val.toString(), SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                lbl.setOpaque(true);
                switch (val.toString()) {
                    case "confirmada" -> { lbl.setBackground(new Color(0xD6,0xF5,0xE3)); lbl.setForeground(new Color(0x0F,0x6E,0x56)); }
                    case "pendiente"  -> { lbl.setBackground(new Color(0xFA,0xEE,0xDA)); lbl.setForeground(new Color(0x85,0x4F,0x0B)); }
                    case "cancelada"  -> { lbl.setBackground(new Color(0xFC,0xEB,0xEB)); lbl.setForeground(new Color(0xA3,0x2D,0x2D)); }
                    default           -> { lbl.setBackground(Color.WHITE); lbl.setForeground(Dashboard.C_MUTED); }
                }
                if (sel) lbl.setBackground(new Color(0xEE, 0xED, 0xFE));
                return lbl;
            }
        });
        return t;
    }

    private JPanel barraArea(String nombre, int actual, int max, Color color) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        JLabel lNombre = new JLabel(nombre);
        lNombre.setFont(Dashboard.F_MAIN);
        lNombre.setForeground(Dashboard.C_TEXT);
        JLabel lCap = new JLabel(actual + " / " + max);
        lCap.setFont(Dashboard.F_SMALL);
        lCap.setForeground(Dashboard.C_MUTED);
        fila.add(lNombre, BorderLayout.WEST);
        fila.add(lCap, BorderLayout.EAST);

        // Barra de progreso
        int pct = (int)(((double) actual / max) * 100);
        JProgressBar barra = new JProgressBar(0, 100);
        barra.setValue(pct);
        barra.setStringPainted(false);
        barra.setBackground(Dashboard.C_BORDER);
        barra.setForeground(color);
        barra.setBorder(BorderFactory.createEmptyBorder());
        barra.setPreferredSize(new Dimension(0, 6));

        p.add(fila, BorderLayout.NORTH);
        p.add(barra, BorderLayout.CENTER);
        return p;
    }
}