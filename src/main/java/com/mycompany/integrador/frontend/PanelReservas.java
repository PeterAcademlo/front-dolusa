package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PanelReservas extends JPanel {

    private final Dashboard frame;

    // Datos
    private List<ReservaData> reservas = new ArrayList<>();

    // Componentes
    private JTable tabla;
    private DefaultTableModel modelTabla;
    private JComboBox<String> cbEvento;
    private JComboBox<String> cbEstado;
    private JTextField txtBuscar;
    private Map<Integer, String> eventosMap = new HashMap<>();

    // ── DTO ──────────────────────────────────────────────────────────────
    static class ReservaData {
        int idReserva;
        int idCliente;
        String nombreCliente;
        String apellidoCliente;
        String dni;
        int idEvento;
        String nombreEvento;
        int idArea;
        String nombreArea;
        int cantidadPersonas;
        String estado;

        static ReservaData fromJson(String json) {
            ReservaData r = new ReservaData();
            r.idReserva = extraerInt(json, "idReserva");
            r.idCliente = extraerInt(json, "idCliente");
            r.nombreCliente = capitalize(extraerNested(json, "cliente", "nombre"));
            r.apellidoCliente = capitalize(extraerNested(json, "cliente", "apellido"));
            r.dni = extraerNested(json, "cliente", "dni");
            r.idEvento = extraerInt(json, "idEvento");
            r.nombreEvento = capitalize(extraerNested(json, "evento", "nombre"));
            r.idArea = extraerInt(json, "idArea");
            r.nombreArea = capitalize(extraerNested(json, "area", "nombre"));
            r.cantidadPersonas = extraerInt(json, "cantidadPersonas");
            r.estado = extraerString(json, "estado");
            return r;
        }
    }

    public PanelReservas(Dashboard frame) {
        this.frame = frame;
        setBackground(Dashboard.C_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        initUI();
        cargarEventosDisponibles();
        cargarReservas();
    }

    private void initUI() {
        // ── Header ───────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 14, 0));

        JLabel titulo = new JLabel("Gestión de reservas");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);

        // Botón Nueva reserva
        JButton btnNueva = new JButton("+ Nueva reserva");
        btnNueva.setFont(Dashboard.F_BOLD);
        btnNueva.setForeground(Color.WHITE);
        btnNueva.setBackground(new Color(0x53, 0x4A, 0xB7));
        btnNueva.setOpaque(true);
        btnNueva.setBorderPainted(false);
        btnNueva.setFocusPainted(false);
        btnNueva.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnNueva.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame,
                "Funcionalidad en desarrollo.\nPróximamente podrás crear reservas.",
                "Aviso", JOptionPane.INFORMATION_MESSAGE);
        });

       // Botón Exportar reservas
        JButton btnExportar = new JButton("Exportar reservas");

        btnExportar.setFont(Dashboard.F_BOLD);
        btnExportar.setForeground(Color.WHITE);
        btnExportar.setBackground(new Color(0x53, 0x4A, 0xB7));
        btnExportar.setOpaque(true);
        btnExportar.setBorderPainted(false);
        btnExportar.setFocusPainted(false);
        btnExportar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnExportar.addActionListener(e -> {
            ReporteReservas.exportar(frame, modelTabla, "Reservas");
        });

        // Panel derecho con ambos botones
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(btnNueva);
        rightPanel.add(btnExportar);

        header.add(titulo, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Filtros ─────────────────────────────────────────────────────
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.setBorder(new EmptyBorder(0, 0, 12, 0));

        txtBuscar = new JTextField("Buscar cliente o DNI...");
        txtBuscar.setPreferredSize(new Dimension(220, 32));
        txtBuscar.setFont(Dashboard.F_MAIN);
        txtBuscar.setForeground(Dashboard.C_MUTED);
        txtBuscar.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(4, 10, 4, 10)));

        txtBuscar.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if ("Buscar cliente o DNI...".equals(txtBuscar.getText())) {
                    txtBuscar.setText("");
                    txtBuscar.setForeground(Dashboard.C_TEXT);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (txtBuscar.getText().isEmpty()) {
                    txtBuscar.setText("Buscar cliente o DNI...");
                    txtBuscar.setForeground(Dashboard.C_MUTED);
                }
            }
        });
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                actualizarTabla();
            }
        });

        cbEvento = new JComboBox<>();
        cbEvento.setFont(Dashboard.F_MAIN);
        cbEvento.setPreferredSize(new Dimension(180, 32));
        cbEvento.addActionListener(e -> actualizarTabla());

        cbEstado = new JComboBox<>(new String[]{
            "Todos los estados", "Pendiente", "Confirmada", "Cancelada", "Asistio"});
        cbEstado.setFont(Dashboard.F_MAIN);
        cbEstado.setPreferredSize(new Dimension(150, 32));
        cbEstado.addActionListener(e -> actualizarTabla());

        filtros.add(txtBuscar);
        filtros.add(cbEvento);
        filtros.add(cbEstado);
        add(filtros, BorderLayout.SOUTH);

        // ── Tabla ────────────────────────────────────────────────────────
        String[] cols = {"#", "Cliente", "DNI", "Evento", "Área", "Pers.", "Estado", "Acciones"};
        modelTabla = new DefaultTableModel(new Object[][]{}, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelTabla);
        tabla.setFont(Dashboard.F_MAIN);
        tabla.setForeground(Dashboard.C_TEXT);
        tabla.setRowHeight(34);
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
        tabla.getColumnModel().getColumn(0).setMaxWidth(35);
        tabla.getColumnModel().getColumn(5).setMaxWidth(50);

        // Renderer estado
        tabla.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(" " + val + " ", SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                lbl.setOpaque(true);
                String v = val.toString().toLowerCase();
                switch (v) {
                    case "confirmada":
                        lbl.setBackground(new Color(0xD6, 0xF5, 0xE3));
                        lbl.setForeground(new Color(0x0F, 0x6E, 0x56));
                        break;
                    case "pendiente":
                        lbl.setBackground(new Color(0xFA, 0xEE, 0xDA));
                        lbl.setForeground(new Color(0x85, 0x4F, 0x0B));
                        break;
                    case "cancelada":
                        lbl.setBackground(new Color(0xFC, 0xEB, 0xEB));
                        lbl.setForeground(new Color(0xA3, 0x2D, 0x2D));
                        break;
                    case "asistio":
                        lbl.setBackground(new Color(0xD6, 0xF5, 0xE3));
                        lbl.setForeground(new Color(0x0F, 0x6E, 0x56));
                        break;
                    default:
                        lbl.setBackground(Color.WHITE);
                        lbl.setForeground(Dashboard.C_MUTED);
                }
                if (sel) lbl.setBackground(new Color(0xEE, 0xED, 0xFE));
                return lbl;
            }
        });

        // Renderer acciones
        tabla.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JPanel rp = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 3));
                rp.setBackground(sel ? new Color(0xEE, 0xED, 0xFE) : Color.WHITE);
                JButton ver = smallBtn("Ver");
                JButton pagar = smallBtn("Pagar");
                pagar.setForeground(new Color(0x0F, 0x6E, 0x56));

                ver.addActionListener(e2 -> {
                    int r = t.convertRowIndexToModel(row);
                    Object idObj = modelTabla.getValueAt(r, 0);
                    int idReserva = Integer.parseInt(idObj.toString());
                    mostrarDetalleReserva(idReserva);
                });
                pagar.addActionListener(e2 -> {
                    int r = t.convertRowIndexToModel(row);
                    Object idObj = modelTabla.getValueAt(r, 0);
                    int idReserva = Integer.parseInt(idObj.toString());
                    JOptionPane.showMessageDialog(frame,
                        "Registrar pago para reserva #" + idReserva + "\n(Próximamente)",
                        "Pago", JOptionPane.INFORMATION_MESSAGE);
                });

                rp.add(ver);
                rp.add(pagar);
                return rp;
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            BorderFactory.createEmptyBorder()));
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);
    }

    // ── Mostrar detalle de reserva (solo lectura) ────────────────────────
    private void mostrarDetalleReserva(int idReserva) {
        new Thread(() -> {
            try {
                String json = ApiClient.get().getReserva(idReserva);
                String nombre = extraerNested(json, "cliente", "nombre");
                String apellido = extraerNested(json, "cliente", "apellido");
                String dni = extraerNested(json, "cliente", "dni");
                String evento = extraerNested(json, "evento", "nombre");
                String area = extraerNested(json, "area", "nombre");
                String cantidad = extraerString(json, "cantidadPersonas");
                String estado = extraerString(json, "estado");
                String monto = extraerString(json, "montoTotal");
                final String finalMonto = (monto == null || monto.isEmpty()) ? "0" : monto;

                SwingUtilities.invokeLater(() -> {
                    String msg = String.format(
                        "<html><b>Reserva #%d</b><br><br>" +
                        "<b>Cliente:</b> %s %s<br>" +
                        "<b>DNI:</b> %s<br>" +
                        "<b>Evento:</b> %s<br>" +
                        "<b>Área:</b> %s<br>" +
                        "<b>Personas:</b> %s<br>" +
                        "<b>Estado:</b> %s<br>" +
                        "<b>Monto total:</b> S/ %s</html>",
                        idReserva, nombre, apellido, dni, evento, area, cantidad, estado, finalMonto);
                    JOptionPane.showMessageDialog(frame, msg, "Detalle de reserva",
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

    // ── Cargar eventos para el filtro ───────────────────────────────────
    private void cargarEventosDisponibles() {
        new Thread(() -> {
            try {
                String json = ApiClient.get().getEventos();
                List<String> items = new ArrayList<>();
                items.add("Todos los eventos");
                eventosMap.clear();
                for (String obj : splitJsonArray(json)) {
                    int id = extraerInt(obj, "idEvento");
                    String nombre = capitalize(extraerString(obj, "nombre"));
                    String fecha = formatearFecha(extraerString(obj, "fecha"));
                    eventosMap.put(id, nombre + " — " + fecha);
                    items.add(nombre + " — " + fecha);
                }
                final List<String> finalItems = items;
                SwingUtilities.invokeLater(() -> {
                    cbEvento.removeAllItems();
                    for (String item : finalItems) cbEvento.addItem(item);
                });
            } catch (Exception e) {
                // Silently fail
            }
        }).start();
    }

    // ── Cargar reservas desde el backend ───────────────────────────────
    private void cargarReservas() {
        new Thread(() -> {
            try {
                String json = ApiClient.get().getReservas();
                reservas.clear();
                for (String obj : splitJsonArray(json)) {
                    reservas.add(ReservaData.fromJson(obj));
                }
                SwingUtilities.invokeLater(this::actualizarTabla);
            } catch (ApiClient.HttpException e) {
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(frame,
                        "Error al cargar reservas: " + e.statusCode,
                        "Error", JOptionPane.ERROR_MESSAGE));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(frame,
                        "No se pudo conectar al backend.",
                        "Error de conexión", JOptionPane.WARNING_MESSAGE));
            }
        }).start();
    }

    // ── Actualizar tabla según filtros ──────────────────────────────────
    private void actualizarTabla() {
        modelTabla.setRowCount(0);

        String filtroEvento = (String) cbEvento.getSelectedItem();
        String filtroEstado = (String) cbEstado.getSelectedItem();
        String filtroBuscar = txtBuscar.getText().toLowerCase().trim();

        int idEventoFiltro = -1;
        if (filtroEvento != null && !filtroEvento.equals("Todos los eventos")) {
            for (Map.Entry<Integer, String> entry : eventosMap.entrySet()) {
                if (entry.getValue().equals(filtroEvento)) {
                    idEventoFiltro = entry.getKey();
                    break;
                }
            }
        }

        String estadoFiltro = estadoDesdeCombo(filtroEstado);

        for (ReservaData r : reservas) {
            if (idEventoFiltro > 0 && r.idEvento != idEventoFiltro) continue;
            if (!estadoFiltro.isEmpty() && !r.estado.equalsIgnoreCase(estadoFiltro)) continue;
            if (!filtroBuscar.isEmpty() && !"buscar cliente o dni...".equals(filtroBuscar)) {
                String nombreCompleto = (r.nombreCliente + " " + r.apellidoCliente).toLowerCase();
                String dni = r.dni == null ? "" : r.dni.toLowerCase();
                if (!nombreCompleto.contains(filtroBuscar) && !dni.contains(filtroBuscar)) continue;
            }

            String estadoCapitalizado = r.estado.substring(0, 1).toUpperCase() + r.estado.substring(1);
            modelTabla.addRow(new Object[]{
                String.valueOf(r.idReserva),
                r.nombreCliente + " " + r.apellidoCliente,
                r.dni == null ? "—" : r.dni,
                r.nombreEvento == null ? "—" : r.nombreEvento,
                r.nombreArea == null ? "—" : r.nombreArea,
                String.valueOf(r.cantidadPersonas),
                estadoCapitalizado,
                "acciones"
            });
        }
    }

    private String estadoDesdeCombo(String combo) {
        if (combo == null || combo.equals("Todos los estados")) return "";
        switch (combo) {
            case "Pendiente": return "pendiente";
            case "Confirmada": return "confirmada";
            case "Cancelada": return "cancelada";
            case "Asistio": return "asistio";
            default: return "";
        }
    }

    private String formatearFecha(String fecha) {
        if (fecha == null || fecha.length() < 10) return "—";
        return fecha.substring(8, 10) + "/" + fecha.substring(5, 7) + "/" + fecha.substring(0, 4);
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    // ── Helpers ─────────────────────────────────────────────────────────
    private JButton smallBtn(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        b.setForeground(Dashboard.C_MUTED);
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setBorder(new CompoundBorder(
            new LineBorder(Dashboard.C_BORDER, 1, true),
            new EmptyBorder(2, 8, 2, 8)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MÉTODOS ESTÁTICOS DE PARSEO JSON
    // ═══════════════════════════════════════════════════════════════════════
    private static List<String> splitJsonArray(String json) {
        List<String> lista = new ArrayList<>();
        if (json == null || json.isEmpty() || json.equals("[]")) return lista;
        json = json.trim();
        if (!json.startsWith("[")) return lista;
        json = json.substring(1);
        int depth = 0, start = -1;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{' && depth == 0) { start = i; depth = 1; }
            else if (c == '{') depth++;
            else if (c == '}') {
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
        try { return v == null ? 0 : Integer.parseInt(v); }
        catch (NumberFormatException e) { return 0; }
    }
}