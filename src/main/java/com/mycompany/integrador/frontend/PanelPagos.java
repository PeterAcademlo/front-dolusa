package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class PanelPagos extends JPanel {

    private final Dashboard frame;

    public PanelPagos(Dashboard frame) {
        this.frame = frame;
        setBackground(Dashboard.C_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        // ── Header ───────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 14, 0));
        JLabel titulo = new JLabel("Pagos y recaudación");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);
        JComboBox<String> cbEvento = new JComboBox<>(new String[]{"Noche latina — 03/05","Reggaeton friday — 10/05","Noche de salsa — 17/05"});
        cbEvento.setFont(Dashboard.F_MAIN);
        cbEvento.setPreferredSize(new Dimension(240, 32));
        header.add(titulo,   BorderLayout.WEST);
        header.add(cbEvento, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Body ─────────────────────────────────────────────────────────────
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        // Stats de recaudación
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0, 88));
        stats.add(Dashboard.statCard("Total recaudado",  "S/ 1,840", "9 pagos completados"));
        stats.add(Dashboard.statCard("Efectivo",         "S/ 860",   "5 transacciones"));
        stats.add(Dashboard.statCard("Yape / Transfer.", "S/ 980",   "4 transacciones"));
        stats.add(Dashboard.statCard("Pendientes",       "3",        "reservas sin pagar"));
        body.add(stats, BorderLayout.NORTH);

        // Fila: tabla pagos + resumen por área
        JPanel inferior = new JPanel(new GridLayout(1, 2, 12, 0));
        inferior.setOpaque(false);

        // Tabla de pagos
        JPanel cardTabla = Dashboard.tarjeta();
        cardTabla.setLayout(new BorderLayout());
        JLabel lTabla = new JLabel("Historial de pagos");
        lTabla.setFont(Dashboard.F_BOLD);
        lTabla.setForeground(Dashboard.C_TEXT);
        lTabla.setBorder(new EmptyBorder(0,0,10,0));
        cardTabla.add(lTabla, BorderLayout.NORTH);

        String[] cols = {"Comprobante","Cliente","Área","Monto","Método","Fecha"};
        Object[][] datos = {
            {"DOL-001","Carlos Ramos","Zona VIP",   "S/ 400","Yape",        "03/05 22:15"},
            {"DOL-002","María Torres","Terraza",     "S/ 180","Efectivo",    "03/05 22:30"},
            {"DOL-003","Luis Mendoza","Pista",       "S/ 150","Transferencia","03/05 23:00"},
            {"DOL-004","Pedro Solís", "Barra",       "S/ 100","Efectivo",    "03/05 23:10"},
            {"DOL-005","Gaby Quispe", "Lounge",      "S/ 75", "Yape",        "03/05 23:45"},
            {"DOL-006","Rosa Vera",   "Zona VIP",    "S/ 400","Efectivo",    "04/05 00:10"},
            {"DOL-007","Juan Huanca", "Terraza",     "S/ 180","Yape",        "04/05 00:30"},
            {"DOL-008","Carla Díaz",  "Pista",       "S/ 150","Efectivo",    "04/05 01:00"},
            {"DOL-009","Marco Palma", "Barra",       "S/ 100","Transferencia","04/05 01:20"},
        };
        DefaultTableModel model = new DefaultTableModel(datos, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(model);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setForeground(Dashboard.C_TEXT);
        tabla.setRowHeight(28);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0,0));
        tabla.setBackground(Color.WHITE);
        tabla.setSelectionBackground(new Color(0xEE,0xED,0xFE));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tabla.getTableHeader().setForeground(Dashboard.C_MUTED);
        tabla.getTableHeader().setBackground(Color.WHITE);
        tabla.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,Dashboard.C_BORDER));

        // Color en columna Monto
        tabla.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(val.toString(), SwingConstants.RIGHT);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setForeground(new Color(0x0F,0x6E,0x56));
                lbl.setOpaque(true);
                lbl.setBackground(sel ? new Color(0xEE,0xED,0xFE) : Color.WHITE);
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        cardTabla.add(scroll, BorderLayout.CENTER);
        inferior.add(cardTabla);

        // Resumen por área
        JPanel cardResumen = Dashboard.tarjeta();
        cardResumen.setLayout(new BoxLayout(cardResumen, BoxLayout.Y_AXIS));
        JLabel lResumen = new JLabel("Recaudación por área");
        lResumen.setFont(Dashboard.F_BOLD);
        lResumen.setForeground(Dashboard.C_TEXT);
        lResumen.setBorder(new EmptyBorder(0,0,14,0));
        lResumen.setAlignmentX(LEFT_ALIGNMENT);
        cardResumen.add(lResumen);

        String[][] resumen = {
            {"Zona VIP",       "S/ 800","2 reservas", "534AB7"},
            {"Terraza",        "S/ 360","2 reservas", "1D9E75"},
            {"Pista de baile", "S/ 300","2 reservas", "1D9E75"},
            {"Barra principal","S/ 200","2 reservas", "378ADD"},
            {"Zona lounge",    "S/ 75", "1 reserva",  "D4537E"},
        };
        for (String[] r : resumen) {
            cardResumen.add(filaResumen(r[0], r[1], r[2], Color.decode("#" + r[3])));
            cardResumen.add(Box.createVerticalStrut(10));
        }

        // Total
        JSeparator sep = new JSeparator();
        sep.setForeground(Dashboard.C_BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        cardResumen.add(sep);
        cardResumen.add(Box.createVerticalStrut(10));

        JPanel totalFila = new JPanel(new BorderLayout());
        totalFila.setOpaque(false);
        totalFila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel lTotalLbl = new JLabel("Total del evento");
        lTotalLbl.setFont(Dashboard.F_BOLD);
        lTotalLbl.setForeground(Dashboard.C_TEXT);
        JLabel lTotalVal = new JLabel("S/ 1,840");
        lTotalVal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lTotalVal.setForeground(new Color(0x0F,0x6E,0x56));
        totalFila.add(lTotalLbl, BorderLayout.WEST);
        totalFila.add(lTotalVal, BorderLayout.EAST);
        cardResumen.add(totalFila);
        cardResumen.add(Box.createVerticalGlue());

        // Botón exportar
        JButton btnExportar = new JButton("Exportar resumen");
        btnExportar.setFont(Dashboard.F_MAIN);
        btnExportar.setForeground(Dashboard.C_MUTED);
        btnExportar.setBackground(Color.WHITE);
        btnExportar.setOpaque(true);
        btnExportar.setBorder(new LineBorder(Dashboard.C_BORDER, 1, true));
        btnExportar.setFocusPainted(false);
        btnExportar.setAlignmentX(LEFT_ALIGNMENT);
        btnExportar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cardResumen.add(Box.createVerticalStrut(12));
        cardResumen.add(btnExportar);

        inferior.add(cardResumen);
        body.add(inferior, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel filaResumen(String area, String monto, String reservas, Color color) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        p.setAlignmentX(LEFT_ALIGNMENT);

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izq.setOpaque(false);
        JPanel dot = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(0, 4, 10, 10);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(16, 18));
        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);
        JLabel lNombre = new JLabel(area);
        lNombre.setFont(Dashboard.F_MAIN);
        lNombre.setForeground(Dashboard.C_TEXT);
        JLabel lReservas = new JLabel(reservas);
        lReservas.setFont(Dashboard.F_SMALL);
        lReservas.setForeground(Dashboard.C_MUTED);
        textos.add(lNombre);
        textos.add(lReservas);
        izq.add(dot);
        izq.add(textos);

        JLabel lMonto = new JLabel(monto);
        lMonto.setFont(Dashboard.F_BOLD);
        lMonto.setForeground(Dashboard.C_TEXT);

        p.add(izq,    BorderLayout.WEST);
        p.add(lMonto, BorderLayout.EAST);
        return p;
    }
}