package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class PanelEventos extends JPanel {
    private final Dashboard frame;

    // Datos
    private List<EventoData> eventos = new ArrayList<>();

    // Componentes
    private JTable tabla;
    private DefaultTableModel modelTabla;
    private JComboBox<String> cbEstadoFiltro;
    private JTextField txtBuscar;

    // ── DTO interno ──────────────────────────────────────────────────────────
    static class EventoData {
        int idEvento;
        String nombre;
        String fecha;
        String horaInicio;
        String horaFin;
        String descripcion;
        String estado;

        static EventoData fromJson(String json) {
            EventoData e = new EventoData();
            e.idEvento = extraerInt(json, "idEvento");
            e.nombre = extraerString(json, "nombre");
            e.fecha = extraerString(json, "fecha");
            e.horaInicio = formatearHora(extraerString(json, "horaInicio"));
            e.horaFin = formatearHora(extraerString(json, "horaFin"));
            e.descripcion = extraerString(json, "descripcion");
            e.estado = extraerString(json, "estado");
            return e;
        }

        private static String formatearHora(String h) {
            if (h == null || h.length() < 5) return "—";
            return h.substring(0, 5);
        }
    }

    public PanelEventos(Dashboard frame) {
        this.frame = frame;
        setBackground(Dashboard.C_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        initUI();
        cargarEventos();
    }

    private void initUI() {
        // Lista de eventos (única vista)
        JPanel panelLista = buildLista();
        add(panelLista, BorderLayout.CENTER);
    }

    // ── Carga desde el backend (solo GET) ────────────────────────────────────
    private void cargarEventos() {
        new Thread(() -> {
            try {
                String json = ApiClient.get().getEventos();
                eventos.clear();
                for (String obj : splitJsonArray(json)) {
                    eventos.add(EventoData.fromJson(obj));
                }
                SwingUtilities.invokeLater(this::actualizarTabla);
            } catch (ApiClient.HttpException e) {
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(frame,
                        "Error al cargar eventos: " + e.statusCode,
                        "Error", JOptionPane.ERROR_MESSAGE));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(frame,
                        "No se pudo conectar al backend.",
                        "Error de conexión", JOptionPane.WARNING_MESSAGE));
            }
        }).start();
    }

    private void actualizarTabla() {
        modelTabla.setRowCount(0);
        String filtroEstado = (String) cbEstadoFiltro.getSelectedItem();
        String filtroNombre = txtBuscar.getText().toLowerCase().trim();

        for (EventoData e : eventos) {
            // Filtro por estado
            if (!filtroEstado.equals("Todos los estados")
                    && !e.estado.equalsIgnoreCase(estadoDesdeCombo(filtroEstado))) continue;
            // Filtro por nombre
            if (!filtroNombre.isEmpty() && !filtroNombre.equals("buscar evento...")
                    && !e.nombre.toLowerCase().contains(filtroNombre)) continue;

            String estadoCapitalizado = e.estado.substring(0, 1).toUpperCase()
                    + e.estado.substring(1);
            modelTabla.addRow(new Object[]{
                String.valueOf(e.idEvento),
                e.nombre,
                formatearFecha(e.fecha),
                e.horaInicio + " — " + e.horaFin,
                estadoCapitalizado,
                "Ver"
            });
        }
    }

    private String formatearFecha(String fecha) {
        if (fecha == null || fecha.length() < 10) return "—";
        return fecha.substring(8, 10) + "/" + fecha.substring(5, 7) + "/" + fecha.substring(0, 4);
    }

    private String estadoDesdeCombo(String combo) {
        switch (combo) {
            case "Programado": return "programado";
            case "Activo": return "activo";
            case "Finalizado": return "finalizado";
            case "Cancelado": return "cancelado";
            default: return "";
        }
    }

    // ── Construcción de la lista ────────────────────────────────────────────
    private JPanel buildLista() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        // Header (sin botón "Nuevo evento")
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 14, 0));

        JLabel titulo = new JLabel("Todos los eventos");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);
        header.add(titulo, BorderLayout.WEST);
        p.add(header, BorderLayout.NORTH);

        // Filtros
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filtros.setOpaque(false);
        filtros.setBorder(new EmptyBorder(0, 0, 12, 0));

        txtBuscar = new JTextField("Buscar evento...");
        txtBuscar.setPreferredSize(new Dimension(260, 32));
        txtBuscar.setFont(Dashboard.F_MAIN);
        txtBuscar.setForeground(Dashboard.C_MUTED);
        txtBuscar.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(4, 10, 4, 10)));

        txtBuscar.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if ("Buscar evento...".equals(txtBuscar.getText())) {
                    txtBuscar.setText("");
                    txtBuscar.setForeground(Dashboard.C_TEXT);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (txtBuscar.getText().isEmpty()) {
                    txtBuscar.setText("Buscar evento...");
                    txtBuscar.setForeground(Dashboard.C_MUTED);
                }
            }
        });
        txtBuscar.addActionListener(e -> actualizarTabla());
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) { actualizarTabla(); }
        });

        cbEstadoFiltro = new JComboBox<>(new String[]{
            "Todos los estados", "Programado", "Activo", "Finalizado", "Cancelado"
        });
        cbEstadoFiltro.setFont(Dashboard.F_MAIN);
        cbEstadoFiltro.setPreferredSize(new Dimension(160, 32));
        cbEstadoFiltro.addActionListener(e -> actualizarTabla());

        filtros.add(txtBuscar);
        filtros.add(Box.createHorizontalStrut(8));
        filtros.add(cbEstadoFiltro);
        p.add(filtros, BorderLayout.SOUTH);

        // Tabla
        String[] cols = {"#", "Nombre del evento", "Fecha", "Horario", "Estado", ""};
        modelTabla = new DefaultTableModel(new Object[][]{}, cols) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelTabla);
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
        tabla.getTableHeader().setBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Dashboard.C_BORDER));
        tabla.getColumnModel().getColumn(0).setMaxWidth(40);
        tabla.getColumnModel().getColumn(5).setMaxWidth(60);

        // Renderer estado
        tabla.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(" " + val + " ", SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                lbl.setOpaque(true);
                switch (val.toString().toLowerCase()) {
                    case "activo": 
                        lbl.setBackground(new Color(0xD6, 0xF5, 0xE3));
                        lbl.setForeground(new Color(0x0F, 0x6E, 0x56));
                        break;
                    case "programado":
                        lbl.setBackground(new Color(0xE6, 0xF1, 0xFB));
                        lbl.setForeground(new Color(0x18, 0x5F, 0xA5));
                        break;
                    case "finalizado":
                        lbl.setBackground(new Color(0xF1, 0xEF, 0xE8));
                        lbl.setForeground(new Color(0x5F, 0x5E, 0x5A));
                        break;
                    case "cancelado":
                        lbl.setBackground(new Color(0xFC, 0xEB, 0xEB));
                        lbl.setForeground(new Color(0xA3, 0x2D, 0x2D));
                        break;
                    default:
                        lbl.setBackground(Color.WHITE);
                        lbl.setForeground(Dashboard.C_MUTED);
                }
                if (sel) lbl.setBackground(new Color(0xEE, 0xED, 0xFE));
                return lbl;
            }
        });

        // Botón "Ver"
        tabla.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
                panel.setBackground(sel ? new Color(0xEE, 0xED, 0xFE) : Color.WHITE);
                JButton btnVer = btnSecundario("Ver");
                btnVer.addActionListener(e2 -> {
                    int r = t.convertRowIndexToModel(row);
                    Object idObj = modelTabla.getValueAt(r, 0);
                    int id = Integer.parseInt(idObj.toString());
                    mostrarDetalleEvento(id);
                });
                panel.add(btnVer);
                return panel;
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            BorderFactory.createEmptyBorder()));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel tablaWrap = new JPanel(new BorderLayout());
        tablaWrap.setOpaque(false);
        tablaWrap.setBorder(new EmptyBorder(12, 0, 0, 0));
        tablaWrap.add(scroll);

        p.add(tablaWrap, BorderLayout.CENTER);
        return p;
    }

    // ── Mostrar detalles en un diálogo (solo GET) ───────────────────────────
    private void mostrarDetalleEvento(int id) {
        new Thread(() -> {
            try {
                String json = ApiClient.get().getEvento(id);
                String nombre = extraerString(json, "nombre");
                String fecha = extraerString(json, "fecha");
                String hi = extraerString(json, "horaInicio");
                String hf = extraerString(json, "horaFin");
                String desc = extraerString(json, "descripcion");
                String estado = extraerString(json, "estado");

                SwingUtilities.invokeLater(() -> {
                    String msg = String.format(
                        "<html><b>Nombre:</b> %s<br><b>Fecha:</b> %s<br><b>Horario:</b> %s - %s<br><b>Estado:</b> %s<br><b>Descripción:</b> %s</html>",
                        nombre, fecha, hi, hf, estado, desc);
                    JOptionPane.showMessageDialog(frame, msg, "Detalle del evento",
                            JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(frame,
                        "No se pudo cargar el detalle.", "Error",
                        JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }

    // ── Estilo de botón secundario ─────────────────────────────────────────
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

    // ── Clases auxiliares para adaptadores (evitan warnings) ───────────────
    private static class FocusAdapter extends java.awt.event.FocusAdapter {}
    private static class KeyAdapter extends java.awt.event.KeyAdapter {}

    // ═════════════════════════════════════════════════════════════════════════
    //  MÉTODOS ESTÁTICOS DE PARSEO JSON
    // ═════════════════════════════════════════════════════════════════════════

    private static List<String> splitJsonArray(String json) {
        List<String> lista = new ArrayList<>();
        if (json == null || json.isEmpty() || json.equals("[]")) return lista;
        json = json.trim();
        if (!json.startsWith("[")) return lista;
        json = json.substring(1);
        int depth = 0, start = -1;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{' && depth == 0) {
                start = i;
                depth = 1;
            } else if (c == '{') {
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start != -1) {
                    lista.add(json.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return lista;
    }

    private static String extraerString(String json, String campo) {
        String buscar = "\"" + campo + "\":";
        int idx = json.indexOf(buscar);
        if (idx == -1) return null;
        idx += buscar.length();
        while (idx < json.length() && json.charAt(idx) == ' ') idx++;
        if (idx >= json.length()) return null;
        char c = json.charAt(idx);
        if (c == '"') {
            int fin = json.indexOf('"', idx + 1);
            return fin > idx ? json.substring(idx + 1, fin) : null;
        } else {
            int fin = idx;
            while (fin < json.length() && json.charAt(fin) != ',' && json.charAt(fin) != '}') fin++;
            return json.substring(idx, fin).trim();
        }
    }

    private static String extraerNested(String json, String padre, String hijo) {
        int idx = json.indexOf("\"" + padre + "\":");
        if (idx == -1) return null;
        int start = json.indexOf('{', idx);
        int end = json.indexOf('}', idx);
        if (start == -1 || end == -1) return null;
        return extraerString(json.substring(start, end + 1), hijo);
    }

    private static int extraerInt(String json, String campo) {
        String v = extraerString(json, campo);
        try {
            return v == null ? 0 : Integer.parseInt(v);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}