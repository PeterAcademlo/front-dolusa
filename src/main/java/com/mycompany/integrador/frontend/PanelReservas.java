package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class PanelReservas extends JPanel {

    private final Dashboard frame;

    public PanelReservas(Dashboard frame) {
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
        JLabel titulo = new JLabel("Gestión de reservas");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);
        JButton btnNueva = new JButton("+ Nueva reserva");
        btnNueva.setFont(Dashboard.F_BOLD);
        btnNueva.setForeground(Color.WHITE);
        btnNueva.setBackground(new Color(0x53,0x4A,0xB7));
        btnNueva.setOpaque(true);
        btnNueva.setBorderPainted(false);
        btnNueva.setFocusPainted(false);
        btnNueva.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        header.add(titulo,  BorderLayout.WEST);
        header.add(btnNueva, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Filtros ───────────────────────────────────────────────────────────
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.setBorder(new EmptyBorder(0, 0, 12, 0));

        JTextField buscar = new JTextField("Buscar cliente o DNI...");
        buscar.setPreferredSize(new Dimension(220, 32));
        buscar.setFont(Dashboard.F_MAIN);
        buscar.setForeground(Dashboard.C_MUTED);
        buscar.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(4, 10, 4, 10)
        ));

        JComboBox<String> cbEvento = new JComboBox<>(new String[]{"Todos los eventos","Noche latina","Reggaeton friday","Noche de salsa"});
        cbEvento.setFont(Dashboard.F_MAIN);
        cbEvento.setPreferredSize(new Dimension(180, 32));

        JComboBox<String> cbEstado = new JComboBox<>(new String[]{"Todos los estados","Pendiente","Confirmada","Cancelada"});
        cbEstado.setFont(Dashboard.F_MAIN);
        cbEstado.setPreferredSize(new Dimension(150, 32));

        filtros.add(buscar);
        filtros.add(cbEvento);
        filtros.add(cbEstado);
        add(filtros, BorderLayout.SOUTH);

        // ── Tabla ─────────────────────────────────────────────────────────────
        String[] cols = {"#","Cliente","DNI","Evento","Área","Personas","Estado","Acciones"};
        Object[][] datos = {
            {"1","Carlos Ramos",  "45123456","Noche latina",    "Zona VIP",    "4", "confirmada",""},
            {"2","María Torres",  "70987654","Noche latina",    "Terraza",     "6", "pendiente", ""},
            {"3","Luis Mendoza",  "42001122","Noche latina",    "Pista",       "10","confirmada",""},
            {"4","Ana Pérez",     "60554433","Reggaeton friday","Lounge",      "3", "cancelada", ""},
            {"5","Pedro Solís",   "38775566","Reggaeton friday","Barra",       "5", "confirmada",""},
            {"6","Gaby Quispe",   "71234567","Noche de salsa",  "Zona VIP",   "2", "pendiente", ""},
        };

        DefaultTableModel model = new DefaultTableModel(datos, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(model);
        tabla.setFont(Dashboard.F_MAIN);
        tabla.setForeground(Dashboard.C_TEXT);
        tabla.setRowHeight(34);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setBackground(Color.WHITE);
        tabla.setSelectionBackground(new Color(0xEE,0xED,0xFE));
        tabla.setSelectionForeground(Dashboard.C_TEXT);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tabla.getTableHeader().setForeground(Dashboard.C_MUTED);
        tabla.getTableHeader().setBackground(Color.WHITE);
        tabla.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,Dashboard.C_BORDER));
        tabla.getColumnModel().getColumn(0).setMaxWidth(35);
        tabla.getColumnModel().getColumn(5).setMaxWidth(70);

        // Renderer estado
        tabla.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(" " + val + " ", SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                lbl.setOpaque(true);
                switch (val.toString()) {
                    case "confirmada" -> { lbl.setBackground(new Color(0xD6,0xF5,0xE3)); lbl.setForeground(new Color(0x0F,0x6E,0x56)); }
                    case "pendiente"  -> { lbl.setBackground(new Color(0xFA,0xEE,0xDA)); lbl.setForeground(new Color(0x85,0x4F,0x0B)); }
                    case "cancelada"  -> { lbl.setBackground(new Color(0xFC,0xEB,0xEB)); lbl.setForeground(new Color(0xA3,0x2D,0x2D)); }
                    default           -> { lbl.setBackground(Color.WHITE); lbl.setForeground(Dashboard.C_MUTED); }
                }
                return lbl;
            }
        });

        // Renderer acciones
        tabla.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JPanel rp = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 3));
                rp.setBackground(Color.WHITE);
                JButton ver    = smallBtn("Ver");
                JButton pagar  = smallBtn("Pagar");
                pagar.setForeground(new Color(0x0F,0x6E,0x56));
                rp.add(ver); rp.add(pagar);
                return rp;
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            BorderFactory.createEmptyBorder()
        ));
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);
    }

    private JButton smallBtn(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        b.setForeground(Dashboard.C_MUTED);
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(2, 8, 2, 8)
        ));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}