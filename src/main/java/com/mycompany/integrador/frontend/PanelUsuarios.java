package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class PanelUsuarios extends JPanel {

    private final Dashboard frame;
    private CardLayout cl;
    private JPanel cards;

    public PanelUsuarios(Dashboard frame) {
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

    // ── Lista de usuarios ────────────────────────────────────────────────────
    private JPanel buildLista() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        JLabel titulo = new JLabel("Usuarios del sistema");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);
        JButton btnNuevo = btnPrimario("+ Nuevo usuario");
        btnNuevo.addActionListener(e -> cl.show(cards, "form"));
        header.add(titulo, BorderLayout.WEST);
        header.add(btnNuevo, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        // Info box
        JPanel infoBox = new JPanel(new BorderLayout());
        infoBox.setBackground(new Color(0xEE, 0xED, 0xFE));
        infoBox.setBorder(new CompoundBorder(
            new LineBorder(new Color(0x53, 0x4A, 0xB7, 60), 1, true),
            new EmptyBorder(10, 14, 10, 14)
        ));
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel lInfo = new JLabel("Solo los administradores pueden crear, editar o desactivar usuarios.");
        lInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lInfo.setForeground(new Color(0x3C, 0x34, 0x89));
        infoBox.add(lInfo, BorderLayout.WEST);
        JPanel infoWrap = new JPanel(new BorderLayout());
        infoWrap.setOpaque(false);
        infoWrap.setBorder(new EmptyBorder(0, 0, 12, 0));
        infoWrap.add(infoBox, BorderLayout.CENTER);
        p.add(infoWrap, BorderLayout.SOUTH);

        // Tabla
        String[] cols = {"#", "Nombre completo", "Usuario", "Rol", "Estado", "Acciones"};
        Object[][] datos = {
            {"1", "Administrador", "admin", "admin", "activo", ""},
            {"2", "Jorge Quispe", "jquispe", "cajero", "activo", ""},
            {"3", "Sandra Flores", "sflores", "cajero", "activo", ""},
            {"4", "Miguel Ramos", "mramos", "cajero", "inactivo", ""},
        };

        DefaultTableModel model = new DefaultTableModel(datos, cols) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tabla = buildTable(model);
        tabla.getColumnModel().getColumn(0).setMaxWidth(35);

        // Renderer rol
        tabla.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(" " + val + " ", SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                l.setOpaque(true);
                if ("admin".equals(val.toString())) {
                    l.setBackground(new Color(0xEE, 0xED, 0xFE));
                    l.setForeground(new Color(0x3C, 0x34, 0x89));
                } else {
                    l.setBackground(new Color(0xF1, 0xEF, 0xE8));
                    l.setForeground(new Color(0x5F, 0x5E, 0x5A));
                }
                if (sel) {
                    l.setBackground(new Color(0xEE, 0xED, 0xFE));
                }
                return l;
            }
        });

        // Renderer estado
        tabla.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(" " + val + " ", SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                l.setOpaque(true);
                if ("activo".equals(val.toString())) {
                    l.setBackground(new Color(0xD6, 0xF5, 0xE3));
                    l.setForeground(new Color(0x0F, 0x6E, 0x56));
                } else {
                    l.setBackground(new Color(0xFC, 0xEB, 0xEB));
                    l.setForeground(new Color(0xA3, 0x2D, 0x2D));
                }
                return l;
            }
        });

        // Renderer acciones
        tabla.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JPanel rp = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 3));
                rp.setBackground(Color.WHITE);
                rp.add(smallBtn("Editar"));
                JButton btnDes = smallBtn("Desactivar");
                btnDes.setForeground(new Color(0xA3, 0x2D, 0x2D));
                rp.add(btnDes);
                return rp;
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(new CompoundBorder(
                new LineBorder(Dashboard.C_BORDER, 1, true),
                BorderFactory.createEmptyBorder()
        ));
        scroll.getViewport().setBackground(Color.WHITE);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ── Formulario nuevo usuario ─────────────────────────────────────────────
    private JPanel buildFormulario() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        JButton btnVolver = btnSecundario("← Volver");
        btnVolver.addActionListener(e -> cl.show(cards, "lista"));
        JLabel titulo = new JLabel("   Nuevo usuario");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);
        header.add(btnVolver);
        header.add(titulo);
        p.add(header, BorderLayout.NORTH);

        // Formulario
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new CompoundBorder(
                new LineBorder(Dashboard.C_BORDER, 1, true),
                new EmptyBorder(24, 28, 24, 28)
        ));

        // Fila 1: nombre y usuario
        JPanel fila1 = filaForm();
        fila1.add(formGroup("Nombre completo", new JTextField("Jorge Quispe")));
        fila1.add(formGroup("Nombre de usuario", new JTextField("jquispe")));
        form.add(fila1);
        form.add(Box.createVerticalStrut(14));

        // Fila 2: contraseña y rol
        JPanel fila2 = filaForm();
        JPasswordField pf = new JPasswordField();
        pf.setFont(Dashboard.F_MAIN);
        pf.setBorder(new CompoundBorder(
                new LineBorder(Dashboard.C_BORDER, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
        fila2.add(formGroup("Contraseña", pf));
        JComboBox<String> cbRol = new JComboBox<>(new String[]{"cajero", "admin"});
        cbRol.setFont(Dashboard.F_MAIN);
        fila2.add(formGroup("Rol", cbRol));
        form.add(fila2);
        form.add(Box.createVerticalStrut(14));

        // Fila 3: confirmar contraseña y estado
        JPanel fila3 = filaForm();
        JPasswordField pf2 = new JPasswordField();
        pf2.setFont(Dashboard.F_MAIN);
        pf2.setBorder(new CompoundBorder(
                new LineBorder(Dashboard.C_BORDER, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
        fila3.add(formGroup("Confirmar contraseña", pf2));
        JComboBox<String> cbEstado = new JComboBox<>(new String[]{"activo", "inactivo"});
        cbEstado.setFont(Dashboard.F_MAIN);
        fila3.add(formGroup("Estado", cbEstado));
        form.add(fila3);
        form.add(Box.createVerticalStrut(24));

        // Nota de roles
        JPanel notaBox = new JPanel(new BorderLayout());
        notaBox.setBackground(new Color(0xFA, 0xEE, 0xDA));
        notaBox.setBorder(new CompoundBorder(
                new LineBorder(new Color(0xBA, 0x75, 0x17, 80), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        notaBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        JLabel lNota = new JLabel("<html><b>Cajero:</b> puede registrar y consultar reservas y pagos.<br>"
                + "<b>Admin:</b> acceso completo, incluye configuración y usuarios.</html>");
        lNota.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lNota.setForeground(new Color(0x63, 0x38, 0x06));
        notaBox.add(lNota);
        notaBox.setAlignmentX(LEFT_ALIGNMENT);
        form.add(notaBox);
        form.add(Box.createVerticalStrut(20));

        // Botones
        JPanel bots = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bots.setOpaque(false);
        bots.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JButton btnCancelar = btnSecundario("Cancelar");
        JButton btnGuardar = btnPrimario("Guardar usuario");
        btnCancelar.addActionListener(e -> cl.show(cards, "lista"));
        btnGuardar.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Usuario creado correctamente.", "Listo", JOptionPane.INFORMATION_MESSAGE);
            cl.show(cards, "lista");
        });
        bots.add(btnCancelar);
        bots.add(btnGuardar);
        form.add(bots);

        // Centrar
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        form.setMaximumSize(new Dimension(560, 600));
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
        t.setSelectionBackground(new Color(0xEE, 0xED, 0xFE));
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
        b.setBackground(new Color(0x53, 0x4A, 0xB7));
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