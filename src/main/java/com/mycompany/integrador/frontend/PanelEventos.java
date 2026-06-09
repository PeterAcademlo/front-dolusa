package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class PanelEventos extends JPanel {

    private final Dashboard frame;
    private JPanel panelLista;
    private JPanel panelForm;
    private CardLayout cl;

    public PanelEventos(Dashboard frame) {
        this.frame = frame;
        setBackground(Dashboard.C_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        cl = new CardLayout();
        JPanel cards = new JPanel(cl);
        cards.setOpaque(false);

        panelLista = buildLista();
        panelForm  = buildFormulario();

        cards.add(panelLista, "lista");
        cards.add(panelForm,  "form");
        add(cards, BorderLayout.CENTER);
        cl.show(cards, "lista");
    }

    // ── Lista de eventos ─────────────────────────────────────────────────────
    private JPanel buildLista() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 14, 0));
        JLabel titulo = new JLabel("Todos los eventos");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);
        JButton btnNuevo = btnPrimario("+ Nuevo evento");
        btnNuevo.addActionListener(e -> cl.show((JPanel) getComponent(0), "form"));
        header.add(titulo, BorderLayout.WEST);
        header.add(btnNuevo, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        // Filtros
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filtros.setOpaque(false);
        filtros.setBorder(new EmptyBorder(0, 0, 12, 0));
        JTextField buscar = new JTextField("Buscar evento...");
        buscar.setPreferredSize(new Dimension(260, 32));
        buscar.setFont(Dashboard.F_MAIN);
        buscar.setForeground(Dashboard.C_MUTED);
        buscar.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(4, 10, 4, 10)
        ));
        JComboBox<String> cbEstado = new JComboBox<>(new String[]{"Todos los estados","Programado","Activo","Finalizado","Cancelado"});
        cbEstado.setFont(Dashboard.F_MAIN);
        cbEstado.setPreferredSize(new Dimension(160, 32));
        filtros.add(buscar);
        filtros.add(Box.createHorizontalStrut(8));
        filtros.add(cbEstado);
        p.add(filtros, BorderLayout.SOUTH);

        // Tabla
        String[] cols = {"#", "Nombre del evento", "Fecha", "Horario", "Estado", "Acciones"};
        Object[][] datos = {
            {"1", "Noche latina",     "03/05/2025", "22:00 — 05:00", "activo",      ""},
            {"2", "Reggaeton friday", "10/05/2025", "22:00 — 05:00", "programado",  ""},
            {"3", "Noche de salsa",   "17/05/2025", "21:00 — 04:00", "programado",  ""},
            {"4", "Trap night",       "24/05/2025", "22:00 — 05:00", "programado",  ""},
            {"5", "Aniversario Dolusa","26/04/2025","21:00 — 06:00", "finalizado",  ""},
        };

        DefaultTableModel model = new DefaultTableModel(datos, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(model);
        tabla.setFont(Dashboard.F_MAIN);
        tabla.setForeground(Dashboard.C_TEXT);
        tabla.setRowHeight(32);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setBackground(Color.WHITE);
        tabla.setSelectionBackground(new Color(0xEE, 0xED, 0xFE));
        tabla.setSelectionForeground(Dashboard.C_TEXT);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tabla.getTableHeader().setForeground(Dashboard.C_MUTED);
        tabla.getTableHeader().setBackground(Color.WHITE);
        tabla.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Dashboard.C_BORDER));
        tabla.getColumnModel().getColumn(0).setMaxWidth(40);

        // Renderer estado
        tabla.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(" " + val + " ", SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                lbl.setOpaque(true);
                switch (val.toString()) {
                    case "activo"     -> { lbl.setBackground(new Color(0xD6,0xF5,0xE3)); lbl.setForeground(new Color(0x0F,0x6E,0x56)); }
                    case "programado" -> { lbl.setBackground(new Color(0xE6,0xF1,0xFB)); lbl.setForeground(new Color(0x18,0x5F,0xA5)); }
                    case "finalizado" -> { lbl.setBackground(new Color(0xF1,0xEF,0xE8)); lbl.setForeground(new Color(0x5F,0x5E,0x5A)); }
                    case "cancelado"  -> { lbl.setBackground(new Color(0xFC,0xEB,0xEB)); lbl.setForeground(new Color(0xA3,0x2D,0x2D)); }
                    default           -> { lbl.setBackground(Color.WHITE); lbl.setForeground(Dashboard.C_MUTED); }
                }
                return lbl;
            }
        });

        // Renderer acciones
        tabla.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
                row2.setBackground(Color.WHITE);
                JButton ver  = btnSecundario("Ver");
                JButton edit = btnSecundario("Editar");
                row2.add(ver); row2.add(edit);
                return row2;
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            BorderFactory.createEmptyBorder()
        ));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel tablaWrap = new JPanel(new BorderLayout());
        tablaWrap.setOpaque(false);
        tablaWrap.setBorder(new EmptyBorder(12, 0, 0, 0));
        tablaWrap.add(scroll);
        p.add(tablaWrap, BorderLayout.CENTER);

        return p;
    }

    // ── Formulario nuevo evento ──────────────────────────────────────────────
    private JPanel buildFormulario() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        JButton btnVolver = btnSecundario("← Volver");
        btnVolver.addActionListener(e -> cl.show((JPanel) getComponent(0), "lista"));
        JLabel titulo = new JLabel("   Nuevo evento");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);
        header.add(btnVolver);
        header.add(titulo);
        p.add(header, BorderLayout.NORTH);

        // Dos columnas: datos del evento | áreas
        JPanel body = new JPanel(new GridLayout(1, 2, 14, 0));
        body.setOpaque(false);

        // ── Col 1: datos ──────────────────────────────────────────────────────
        JPanel colDatos = new JPanel();
        colDatos.setLayout(new BoxLayout(colDatos, BoxLayout.Y_AXIS));
        colDatos.setBackground(Color.WHITE);
        colDatos.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel lblDatos = new JLabel("Datos del evento");
        lblDatos.setFont(Dashboard.F_BOLD);
        lblDatos.setForeground(Dashboard.C_TEXT);
        lblDatos.setAlignmentX(LEFT_ALIGNMENT);
        colDatos.add(lblDatos);
        colDatos.add(Box.createVerticalStrut(14));

        colDatos.add(formGroup("Nombre del evento", new JTextField("Reggaeton friday")));
        colDatos.add(Box.createVerticalStrut(10));

        JPanel fila1 = new JPanel(new GridLayout(1, 2, 10, 0));
        fila1.setOpaque(false);
        fila1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        fila1.add(formGroup("Fecha", new JTextField("10/05/2025")));
        JComboBox<String> cbEst = new JComboBox<>(new String[]{"Programado","Activo","Finalizado"});
        cbEst.setFont(Dashboard.F_MAIN);
        fila1.add(formGroup("Estado", cbEst));
        colDatos.add(fila1);
        colDatos.add(Box.createVerticalStrut(10));

        JPanel fila2 = new JPanel(new GridLayout(1, 2, 10, 0));
        fila2.setOpaque(false);
        fila2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        fila2.add(formGroup("Hora inicio", new JTextField("22:00")));
        fila2.add(formGroup("Hora fin",    new JTextField("05:00")));
        colDatos.add(fila2);
        colDatos.add(Box.createVerticalStrut(10));

        JTextArea desc = new JTextArea("Noche de reggaeton con DJ invitado. Consumo mínimo en VIP.", 3, 0);
        desc.setFont(Dashboard.F_MAIN);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        JPanel descGroup = formGroup("Descripción", desc);
        descGroup.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        colDatos.add(descGroup);
        colDatos.add(Box.createVerticalGlue());

        // ── Col 2: áreas ──────────────────────────────────────────────────────
        JPanel colAreas = new JPanel();
        colAreas.setLayout(new BoxLayout(colAreas, BoxLayout.Y_AXIS));
        colAreas.setBackground(Color.WHITE);
        colAreas.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel lblAreas = new JLabel("Áreas habilitadas para este evento");
        lblAreas.setFont(Dashboard.F_BOLD);
        lblAreas.setForeground(Dashboard.C_TEXT);
        lblAreas.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblAreasSub = new JLabel("Activa las zonas y ajusta el precio.");
        lblAreasSub.setFont(Dashboard.F_SMALL);
        lblAreasSub.setForeground(Dashboard.C_MUTED);
        lblAreasSub.setAlignmentX(LEFT_ALIGNMENT);
        colAreas.add(lblAreas);
        colAreas.add(Box.createVerticalStrut(2));
        colAreas.add(lblAreasSub);
        colAreas.add(Box.createVerticalStrut(14));

        // Chips de áreas
        String[][] areasDef = {
            {"Zona VIP",       "Piso 2 · cap. 30",  "100.00", "true"},
            {"Pista de baile", "Piso 1 · cap. 200", "15.00",  "true"},
            {"Terraza",        "Piso 2 · cap. 80",  "30.00",  "true"},
            {"Zona lounge",    "Piso 2 · cap. 50",  "25.00",  "false"},
            {"Barra principal","Piso 1 · cap. 60",  "20.00",  "false"},
        };
        for (String[] a : areasDef) {
            colAreas.add(areaChip(a[0], a[1], a[2], Boolean.parseBoolean(a[3])));
            colAreas.add(Box.createVerticalStrut(8));
        }
        colAreas.add(Box.createVerticalGlue());

        // Botones
        JPanel botonesWrap = new JPanel(new GridLayout(1, 2, 8, 0));
        botonesWrap.setOpaque(false);
        botonesWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JButton btnCancelar = btnSecundario("Cancelar");
        JButton btnGuardar  = btnPrimario("Guardar evento");
        btnCancelar.addActionListener(e -> cl.show((JPanel) getComponent(0), "lista"));
        botonesWrap.add(btnCancelar);
        botonesWrap.add(btnGuardar);
        colAreas.add(Box.createVerticalStrut(14));
        colAreas.add(botonesWrap);

        body.add(colDatos);
        body.add(colAreas);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    // ── Chip de área con checkbox y precio ───────────────────────────────────
    private JPanel areaChip(String nombre, String info, String precio, boolean activo) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        p.setBackground(activo ? new Color(0xEE, 0xED, 0xFE) : Color.WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(activo ? new Color(0x53,0x4A,0xB7) : Dashboard.C_BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        p.setAlignmentX(LEFT_ALIGNMENT);

        JCheckBox cb = new JCheckBox();
        cb.setSelected(activo);
        cb.setOpaque(false);

        JPanel izq = new JPanel();
        izq.setLayout(new BoxLayout(izq, BoxLayout.Y_AXIS));
        izq.setOpaque(false);
        JLabel lNombre = new JLabel(nombre);
        lNombre.setFont(Dashboard.F_BOLD);
        lNombre.setForeground(activo ? new Color(0x3C,0x34,0x89) : Dashboard.C_TEXT);
        JLabel lInfo = new JLabel(info);
        lInfo.setFont(Dashboard.F_SMALL);
        lInfo.setForeground(activo ? new Color(0x53,0x4A,0xB7) : Dashboard.C_MUTED);
        izq.add(lNombre);
        izq.add(lInfo);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        der.setOpaque(false);
        JLabel lSol = new JLabel("S/");
        lSol.setFont(Dashboard.F_SMALL);
        lSol.setForeground(activo ? new Color(0x53,0x4A,0xB7) : Dashboard.C_MUTED);
        JTextField tfPrecio = new JTextField(precio, 5);
        tfPrecio.setFont(Dashboard.F_MAIN);
        tfPrecio.setEnabled(activo);
        tfPrecio.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(2, 6, 2, 6)
        ));
        der.add(lSol);
        der.add(tfPrecio);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(izq, BorderLayout.WEST);
        centro.add(der, BorderLayout.EAST);

        p.add(cb,     BorderLayout.WEST);
        p.add(centro, BorderLayout.CENTER);
        return p;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private JPanel formGroup(String label, JComponent campo) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(Dashboard.C_MUTED);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        campo.setAlignmentX(LEFT_ALIGNMENT);
        if (campo instanceof JTextField || campo instanceof JComboBox) {
            campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        }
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