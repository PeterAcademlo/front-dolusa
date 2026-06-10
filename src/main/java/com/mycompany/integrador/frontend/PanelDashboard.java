package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PanelDashboard extends JPanel {

    private final JFrame frame;

    // Colores y fuentes propios
    private static final Color C_BG        = new Color(0xF5, 0xF7, 0xFA);
    private static final Color C_TEXT      = new Color(0x1E, 0x29, 0x3B);
    private static final Color C_MUTED     = new Color(0x65, 0x73, 0x88);
    private static final Color C_BORDER    = new Color(0xE2, 0xE8, 0xF0);
    private static final Font   F_SMALL    = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font   F_BIG      = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font   F_MAIN     = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font   F_BOLD     = new Font("Segoe UI", Font.BOLD, 13);

    // Componentes
    private JLabel lblReservas, lblReservasSub;
    private JLabel lblRecaudado, lblRecaudadoSub;
    private JLabel lblEventoActivo, lblEventoActivoSub;
    private JLabel lblOcupacionValor, lblOcupacionSub;
    private JTable tablaReservas;
    private DefaultTableModel modelTabla;

    public PanelDashboard(JFrame frame) {
        this.frame = frame;
        setBackground(C_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        initUI();
        cargarDatos();
    }

    private void initUI() {
        // Encabezado
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel titulo = new JLabel("Resumen del día");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(C_TEXT);

        JLabel fecha = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy")), SwingConstants.RIGHT);
        fecha.setFont(F_SMALL);
        fecha.setForeground(C_MUTED);

        header.add(titulo, BorderLayout.WEST);
        header.add(fecha, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Cuerpo
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        // Stats grid (construcción manual de tarjetas)
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        // Tarjeta: Reservas hoy
        JPanel cardReservas = new JPanel(new BorderLayout());
        cardReservas.setBackground(Color.WHITE);
        cardReservas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel titReservas = new JLabel("Reservas hoy");
        titReservas.setFont(F_SMALL);
        titReservas.setForeground(C_MUTED);
        lblReservas = new JLabel("—");
        lblReservas.setFont(F_BIG);
        lblReservas.setForeground(C_TEXT);
        lblReservasSub = new JLabel("cargando...");
        lblReservasSub.setFont(F_SMALL);
        lblReservasSub.setForeground(C_MUTED);
        JPanel textReservas = new JPanel(new GridLayout(0, 1));
        textReservas.setOpaque(false);
        textReservas.add(lblReservas);
        textReservas.add(lblReservasSub);
        cardReservas.add(titReservas, BorderLayout.NORTH);
        cardReservas.add(textReservas, BorderLayout.CENTER);
        stats.add(cardReservas);

        // Tarjeta: Recaudado
        JPanel cardRecaudado = new JPanel(new BorderLayout());
        cardRecaudado.setBackground(Color.WHITE);
        cardRecaudado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel titRecaudado = new JLabel("Recaudado");
        titRecaudado.setFont(F_SMALL);
        titRecaudado.setForeground(C_MUTED);
        lblRecaudado = new JLabel("—");
        lblRecaudado.setFont(F_BIG);
        lblRecaudado.setForeground(C_TEXT);
        lblRecaudadoSub = new JLabel("cargando...");
        lblRecaudadoSub.setFont(F_SMALL);
        lblRecaudadoSub.setForeground(C_MUTED);
        JPanel textRecaudado = new JPanel(new GridLayout(0, 1));
        textRecaudado.setOpaque(false);
        textRecaudado.add(lblRecaudado);
        textRecaudado.add(lblRecaudadoSub);
        cardRecaudado.add(titRecaudado, BorderLayout.NORTH);
        cardRecaudado.add(textRecaudado, BorderLayout.CENTER);
        stats.add(cardRecaudado);

        // Tarjeta: Evento activo
        JPanel cardEvento = new JPanel(new BorderLayout());
        cardEvento.setBackground(Color.WHITE);
        cardEvento.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel titEvento = new JLabel("Evento activo");
        titEvento.setFont(F_SMALL);
        titEvento.setForeground(C_MUTED);
        lblEventoActivo = new JLabel("—");
        lblEventoActivo.setFont(F_BIG);
        lblEventoActivo.setForeground(C_TEXT);
        lblEventoActivoSub = new JLabel("cargando...");
        lblEventoActivoSub.setFont(F_SMALL);
        lblEventoActivoSub.setForeground(C_MUTED);
        JPanel textEvento = new JPanel(new GridLayout(0, 1));
        textEvento.setOpaque(false);
        textEvento.add(lblEventoActivo);
        textEvento.add(lblEventoActivoSub);
        cardEvento.add(titEvento, BorderLayout.NORTH);
        cardEvento.add(textEvento, BorderLayout.CENTER);
        stats.add(cardEvento);

        // Tarjeta: Ocupación total
        JPanel cardOcupacion = new JPanel(new BorderLayout());
        cardOcupacion.setBackground(Color.WHITE);
        cardOcupacion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel titOcupacion = new JLabel("Ocupación total");
        titOcupacion.setFont(F_SMALL);
        titOcupacion.setForeground(C_MUTED);
        lblOcupacionValor = new JLabel("—");
        lblOcupacionValor.setFont(F_BIG);
        lblOcupacionValor.setForeground(C_TEXT);
        lblOcupacionSub = new JLabel("cargando...");
        lblOcupacionSub.setFont(F_SMALL);
        lblOcupacionSub.setForeground(C_MUTED);
        JPanel textOcupacion = new JPanel(new GridLayout(0, 1));
        textOcupacion.setOpaque(false);
        textOcupacion.add(lblOcupacionValor);
        textOcupacion.add(lblOcupacionSub);
        cardOcupacion.add(titOcupacion, BorderLayout.NORTH);
        cardOcupacion.add(textOcupacion, BorderLayout.CENTER);
        stats.add(cardOcupacion);

        body.add(stats);
        body.add(Box.createVerticalStrut(14));

        // Fila inferior: tabla + barras
        JPanel inferior = new JPanel(new GridLayout(1, 2, 12, 0));
        inferior.setOpaque(false);

        // Tabla últimas reservas
        JPanel cardTabla = new JPanel(new BorderLayout());
        cardTabla.setBackground(Color.WHITE);
        cardTabla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel tituloTabla = new JLabel("Últimas reservas");
        tituloTabla.setFont(F_BOLD);
        tituloTabla.setForeground(C_TEXT);
        tituloTabla.setBorder(new EmptyBorder(0, 0, 10, 0));
        cardTabla.add(tituloTabla, BorderLayout.NORTH);

        String[] cols = {"Cliente", "Área", "Personas", "Estado"};
        modelTabla = new DefaultTableModel(new Object[][]{}, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaReservas = buildTable(modelTabla);
        JScrollPane scroll = new JScrollPane(tablaReservas);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        cardTabla.add(scroll, BorderLayout.CENTER);
        inferior.add(cardTabla);

        // Barras de ocupación (placeholder)
        JPanel cardBarras = new JPanel();
        cardBarras.setBackground(Color.WHITE);
        cardBarras.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        cardBarras.setLayout(new BoxLayout(cardBarras, BoxLayout.Y_AXIS));
        JLabel tituloBarras = new JLabel("Ocupación por área");
        tituloBarras.setFont(F_BOLD);
        tituloBarras.setForeground(C_TEXT);
        tituloBarras.setBorder(new EmptyBorder(0, 0, 12, 0));
        cardBarras.add(tituloBarras);
        cardBarras.add(Box.createVerticalStrut(200));
        inferior.add(cardBarras);

        body.add(inferior);
        add(body, BorderLayout.CENTER);
    }

    private JTable buildTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(F_MAIN);
        t.setForeground(C_TEXT);
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setBackground(Color.WHITE);
        t.setSelectionBackground(new Color(0xEE, 0xED, 0xFE));
        t.setSelectionForeground(C_TEXT);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.PLAIN, 11));
        t.getTableHeader().setForeground(C_MUTED);
        t.getTableHeader().setBackground(Color.WHITE);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER));

        t.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(val == null ? "" : val.toString(), SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                lbl.setOpaque(true);
                String v = val == null ? "" : val.toString();
                switch (v) {
                    case "confirmada" -> { lbl.setBackground(new Color(0xD6,0xF5,0xE3)); lbl.setForeground(new Color(0x0F,0x6E,0x56)); }
                    case "pendiente"  -> { lbl.setBackground(new Color(0xFA,0xEE,0xDA)); lbl.setForeground(new Color(0x85,0x4F,0x0B)); }
                    case "cancelada"  -> { lbl.setBackground(new Color(0xFC,0xEB,0xEB)); lbl.setForeground(new Color(0xA3,0x2D,0x2D)); }
                    case "asistio"    -> { lbl.setBackground(new Color(0xD6,0xF5,0xE3)); lbl.setForeground(new Color(0x0F,0x6E,0x56)); }
                    default           -> { lbl.setBackground(Color.WHITE); lbl.setForeground(C_MUTED); }
                }
                if (sel) lbl.setBackground(new Color(0xEE, 0xED, 0xFE));
                return lbl;
            }
        });
        return t;
    }

    // ── Carga de datos (con parseo corregido) ───────────────────────────
    private void cargarDatos() {
        new Thread(() -> {
            try {
                String jsonEventos = ApiClient.get().getEventos();
                String eventoActivoNombre = "Sin evento activo";
                String horasEvento = "";
                Integer idEventoActivo = null;

                for (String ev : splitJsonArray(jsonEventos)) {
                    if (ev.contains("\"activo\"")) {
                        idEventoActivo = extraerInt(ev, "idEvento");
                        eventoActivoNombre = extraerString(ev, "nombre");
                        String ini = extraerString(ev, "horaInicio");
                        String fin = extraerString(ev, "horaFin");
                        horasEvento = (ini != null && ini.length()>=5 ? ini.substring(0,5) : "?") 
                                    + " — " + (fin != null && fin.length()>=5 ? fin.substring(0,5) : "?");
                        break;
                    }
                }

                String jsonReservas = ApiClient.get().getReservas();
                String totalRecaudado = "S/ 0";
                String subRecaudado = "sin datos";
                if (idEventoActivo != null) {
                    try {
                        String jsonReporte = ApiClient.get().getRecaudacion(idEventoActivo);
                        String total = extraerString(jsonReporte, "totalRecaudado");
                        String cantidad = extraerString(jsonReporte, "totalReservas");
                        if (total != null) totalRecaudado = "S/ " + total;
                        if (cantidad != null) subRecaudado = cantidad + " reservas confirmadas";
                    } catch (Exception e) {
                        subRecaudado = "error al cargar";
                    }
                }

                final int reservasHoy = contarReservas(jsonReservas);
                final String recaudadoTexto = totalRecaudado;
                final String recaudadoSubTexto = subRecaudado;
                final String eventoNombreFinal = eventoActivoNombre;
                final String eventoHorasFinal = horasEvento.isEmpty() ? "—" : horasEvento;

                final List<Object[]> filasTabla = new ArrayList<>();
                int count = 0;
                for (String r : splitJsonArray(jsonReservas)) {
                    if (count++ >= 10) break;
                    String nombreCliente = extraerNested(r, "cliente", "nombre");
                    String apellidoCliente = extraerNested(r, "cliente", "apellido");
                    String cliente = (nombreCliente != null ? nombreCliente : "") + " " + (apellidoCliente != null ? apellidoCliente : "");
                    if (cliente.trim().isEmpty()) cliente = "—";
                    String area = extraerNested(r, "area", "nombre");
                    if (area == null) area = "—";
                    String personas = String.valueOf(extraerInt(r, "cantidadPersonas"));
                    String estado = extraerNested(r, "estado", "nombre");
                    if (estado == null) estado = "—";
                    filasTabla.add(new Object[]{cliente, area, personas, estado});
                }

                SwingUtilities.invokeLater(() -> {
                    lblReservas.setText(String.valueOf(reservasHoy));
                    lblReservasSub.setText("reservas registradas");
                    lblRecaudado.setText(recaudadoTexto);
                    lblRecaudadoSub.setText(recaudadoSubTexto);
                    lblEventoActivo.setText(eventoNombreFinal);
                    lblEventoActivoSub.setText(eventoHorasFinal);
                    lblOcupacionValor.setText("0%");
                    lblOcupacionSub.setText("capacidad total");
                    modelTabla.setRowCount(0);
                    for (Object[] fila : filasTabla) {
                        modelTabla.addRow(fila);
                    }
                });

            } catch (ApiClient.HttpException e) {
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(frame,
                        "Error del servidor: " + e.statusCode, "Error",
                        JOptionPane.ERROR_MESSAGE));
            } catch (Exception e) {
                e.printStackTrace();
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(frame,
                        "No se pudo cargar los datos.\n¿Está corriendo el backend?",
                        "Error de conexión", JOptionPane.WARNING_MESSAGE));
            }
        }).start();
    }

    // ── Parsing JSON (estático y robusto) ───────────────────────────────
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
            if (fin == -1) return null;
            return json.substring(idx + 1, fin);
        } else {
            int fin = idx;
            while (fin < json.length() && json.charAt(fin) != ',' && json.charAt(fin) != '}') fin++;
            if (fin == idx) return null;
            return json.substring(idx, fin).trim();
        }
    }

    private static String extraerNested(String json, String padre, String hijo) {
        String buscar = "\"" + padre + "\":";
        int idx = json.indexOf(buscar);
        if (idx == -1) return null;
        int start = json.indexOf('{', idx);
        if (start == -1) return null;
        int end = start;
        int depth = 0;
        for (int i = start; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (ch == '{') depth++;
            else if (ch == '}') {
                depth--;
                if (depth == 0) {
                    end = i;
                    break;
                }
            }
        }
        if (end <= start) return null;
        String subJson = json.substring(start, end + 1);
        return extraerString(subJson, hijo);
    }

    private static int extraerInt(String json, String campo) {
        String v = extraerString(json, campo);
        if (v == null) return 0;
        try { return Integer.parseInt(v); }
        catch (NumberFormatException e) { return 0; }
    }

    private static int contarReservas(String json) {
        return splitJsonArray(json).size();
    }
}