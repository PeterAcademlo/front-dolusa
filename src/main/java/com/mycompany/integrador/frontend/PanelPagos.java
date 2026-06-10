package com.mycompany.integrador.frontend;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

public class PanelPagos extends JPanel {

    private final Dashboard frame;

    // Componentes que se actualizan con datos reales
    private JLabel lblTotal, lblTotalSub;
    private JLabel lblEfectivo, lblEfectivoSub;
    private JLabel lblDigital, lblDigitalSub;
    private JLabel lblPendientes, lblPendientesSub;
    private JLabel lblTotalEvento;
    private JTable tabla;
    private DefaultTableModel modelTabla;
    private JComboBox<EventoOption> cbEvento;   // tipado con EventoOption
    private JPanel panelResumenAreas;           // contenedor para las filas dinámicas

    private int idEventoSeleccionado = -1;

    // ── DTO interno para el combo ─────────────────────────────────────────
    static class EventoOption {
        int id;
        String texto;
        EventoOption(int id, String texto) { this.id = id; this.texto = texto; }
        @Override public String toString() { return texto; }
    }

    public PanelPagos(Dashboard frame) {
        this.frame = frame;
        setBackground(Dashboard.C_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        initUI();
        cargarEventos();
    }

    private void initUI() {
        // ── Header ───────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 14, 0));

        JLabel titulo = new JLabel("Pagos y recaudación");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Dashboard.C_TEXT);

        cbEvento = new JComboBox<>();
        cbEvento.setFont(Dashboard.F_MAIN);
        cbEvento.setPreferredSize(new Dimension(240, 32));
        cbEvento.addActionListener(e -> {
            EventoOption sel = (EventoOption) cbEvento.getSelectedItem();
            if (sel != null && sel.id > 0 && sel.id != idEventoSeleccionado) {
                idEventoSeleccionado = sel.id;
                cargarDatosEvento(sel.id);
            }
        });

        header.add(titulo, BorderLayout.WEST);
        header.add(cbEvento, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Body ─────────────────────────────────────────────────────────
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        // Stats grid – construimos manualmente las tarjetas
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0, 88));

        // Tarjeta: Total recaudado
        JPanel cardTotal = crearTarjeta("Total recaudado", "—", "cargando...");
        lblTotal = (JLabel) ((JPanel) cardTotal.getComponent(1)).getComponent(0);
        lblTotalSub = (JLabel) ((JPanel) cardTotal.getComponent(1)).getComponent(1);
        stats.add(cardTotal);

        // Tarjeta: Efectivo
        JPanel cardEfectivo = crearTarjeta("Efectivo", "—", "cargando...");
        lblEfectivo = (JLabel) ((JPanel) cardEfectivo.getComponent(1)).getComponent(0);
        lblEfectivoSub = (JLabel) ((JPanel) cardEfectivo.getComponent(1)).getComponent(1);
        stats.add(cardEfectivo);

        // Tarjeta: Yape / Transfer.
        JPanel cardDigital = crearTarjeta("Yape / Transfer.", "—", "cargando...");
        lblDigital = (JLabel) ((JPanel) cardDigital.getComponent(1)).getComponent(0);
        lblDigitalSub = (JLabel) ((JPanel) cardDigital.getComponent(1)).getComponent(1);
        stats.add(cardDigital);

        // Tarjeta: Pendientes
        JPanel cardPendientes = crearTarjeta("Pendientes", "—", "cargando...");
        lblPendientes = (JLabel) ((JPanel) cardPendientes.getComponent(1)).getComponent(0);
        lblPendientesSub = (JLabel) ((JPanel) cardPendientes.getComponent(1)).getComponent(1);
        stats.add(cardPendientes);

        body.add(stats, BorderLayout.NORTH);

        // Fila inferior: tabla + resumen por área
        JPanel inferior = new JPanel(new GridLayout(1, 2, 12, 0));
        inferior.setOpaque(false);

        // Tabla de pagos
        JPanel cardTabla = Dashboard.tarjeta();
        cardTabla.setLayout(new BorderLayout());
        JLabel lTabla = new JLabel("Historial de pagos");
        lTabla.setFont(Dashboard.F_BOLD);
        lTabla.setForeground(Dashboard.C_TEXT);
        lTabla.setBorder(new EmptyBorder(0, 0, 10, 0));
        cardTabla.add(lTabla, BorderLayout.NORTH);

        String[] cols = {"Comprobante", "Cliente", "Área", "Monto", "Método", "Fecha"};
        modelTabla = new DefaultTableModel(new Object[][]{}, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelTabla);
        tabla.setFont(Dashboard.F_MAIN);
        tabla.setForeground(Dashboard.C_TEXT);
        tabla.setRowHeight(28);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setBackground(Color.WHITE);
        tabla.setSelectionBackground(new Color(0xEE, 0xED, 0xFE));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tabla.getTableHeader().setForeground(Dashboard.C_MUTED);
        tabla.getTableHeader().setBackground(Color.WHITE);
        tabla.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Dashboard.C_BORDER));

        // Renderer para columna Monto (derecha)
        tabla.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(val == null ? "S/ 0" : val.toString(), SwingConstants.RIGHT);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setForeground(new Color(0x0F, 0x6E, 0x56));
                lbl.setOpaque(true);
                lbl.setBackground(sel ? new Color(0xEE, 0xED, 0xFE) : Color.WHITE);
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
        lResumen.setBorder(new EmptyBorder(0, 0, 14, 0));
        lResumen.setAlignmentX(LEFT_ALIGNMENT);
        cardResumen.add(lResumen);

        panelResumenAreas = new JPanel();
        panelResumenAreas.setLayout(new BoxLayout(panelResumenAreas, BoxLayout.Y_AXIS));
        panelResumenAreas.setOpaque(false);
        cardResumen.add(panelResumenAreas);

        // Total del evento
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
        lblTotalEvento = new JLabel("S/ 0");
        lblTotalEvento.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotalEvento.setForeground(new Color(0x0F, 0x6E, 0x56));
        totalFila.add(lTotalLbl, BorderLayout.WEST);
        totalFila.add(lblTotalEvento, BorderLayout.EAST);
        cardResumen.add(totalFila);
        cardResumen.add(Box.createVerticalGlue());

        // Botón exportar (placeholder)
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

    // ── Crea una tarjeta con título, valor y subtítulo ─────────────────────
   private JPanel crearTarjeta(String titulo, String valorInicial, String subInicial) {
    JPanel card = new JPanel(new BorderLayout());
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Dashboard.C_BORDER),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
    ));

    JLabel titleLabel = new JLabel(titulo);
    titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));   // equivalente a F_SMALL
    titleLabel.setForeground(Dashboard.C_MUTED);

    JLabel valueLabel = new JLabel(valorInicial);
    valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));    // F_BIG
    valueLabel.setForeground(Dashboard.C_TEXT);

    JLabel subLabel = new JLabel(subInicial);
    subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));     // F_SMALL
    subLabel.setForeground(Dashboard.C_MUTED);

    JPanel textPanel = new JPanel(new GridLayout(0, 1));
    textPanel.setOpaque(false);
    textPanel.add(valueLabel);
    textPanel.add(subLabel);

    card.add(titleLabel, BorderLayout.NORTH);
    card.add(textPanel, BorderLayout.CENTER);

    return card;
}
    // ── Cargar eventos en el combo ────────────────────────────────────────
    private void cargarEventos() {
        new Thread(() -> {
            try {
                String json = ApiClient.get().getEventos();
                java.util.List<EventoOption> opts = new ArrayList<>();
                opts.add(new EventoOption(-1, "— Seleccionar evento —"));
                for (String ev : splitJsonArray(json)) {
                    int id = extraerInt(ev, "idEvento");
                    String nombre = extraerString(ev, "nombre");
                    String fecha = extraerString(ev, "fecha");
                    String estado = extraerString(ev, "estado");
                    String label = nombre + " — " + (fecha != null ? fecha : "?") + " [" + estado + "]";
                    opts.add(new EventoOption(id, label));
                }
                SwingUtilities.invokeLater(() -> {
                    cbEvento.removeAllItems();
                    for (EventoOption o : opts) cbEvento.addItem(o);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(frame,
                        "No se pudieron cargar los eventos.", "Error",
                        JOptionPane.WARNING_MESSAGE));
            }
        }).start();
    }

    // ── Cargar datos del evento seleccionado ──────────────────────────────
    private void cargarDatosEvento(int idEvento) {
        new Thread(() -> {
            try {
                String jsonReporte = ApiClient.get().getRecaudacion(idEvento);
                String totalStr = extraerString(jsonReporte, "totalRecaudado");
                String totalReservas = extraerString(jsonReporte, "totalReservas");
                double total = totalStr == null ? 0 : Double.parseDouble(totalStr);

                // Por método de pago
                double efectivo = 0, digital = 0;
                int cntEfec = 0, cntDig = 0;
                String metodosJson = extraerString(jsonReporte, "porMetodo");
                for (String m : splitJsonArray(metodosJson)) {
                    String metodo = extraerString(m, "metodo");
                    String cantidad = extraerString(m, "cantidad");
                    String monto = extraerString(m, "total");
                    int cant = cantidad == null ? 0 : Integer.parseInt(cantidad);
                    double montoVal = monto == null ? 0 : Double.parseDouble(monto);
                    if ("Efectivo".equalsIgnoreCase(metodo)) {
                        efectivo = montoVal;
                        cntEfec = cant;
                    } else {
                        digital += montoVal;
                        cntDig += cant;
                    }
                }

                // Reservas pendientes
                String jsonReservas = ApiClient.get().getReservasPorEvento(idEvento);
                int pendientes = 0;
                for (String r : splitJsonArray(jsonReservas)) {
                    String estado = extraerNested(r, "estado", "nombre");
                    if ("pendiente".equalsIgnoreCase(estado)) pendientes++;
                }

                // Resumen por área
                String jsonResumen = ApiClient.get().getResumenReporte(idEvento);
                String porAreaJson = extraerString(jsonResumen, "porArea");
                java.util.List<String> listaPorArea = splitJsonArray(porAreaJson);

                // Tabla de pagos (desde reservas confirmadas/asistieron)
                java.util.List<Object[]> filasPagos = new ArrayList<>();
                for (String r : splitJsonArray(jsonReservas)) {
                    String estado = extraerNested(r, "estado", "nombre");
                    if ("confirmada".equalsIgnoreCase(estado) || "asistio".equalsIgnoreCase(estado)) {
                        String comprobante = extraerString(r, "codigoReserva");
                        if (comprobante == null) comprobante = "R-" + extraerString(r, "idReserva");
                        String cliente = extraerString(r, "nombre") + " " + extraerString(r, "apellido");
                        String area = extraerNested(r, "area", "nombre");
                        String monto = extraerString(r, "montoTotal");
                        if (monto == null) monto = extraerString(r, "precioTotal");
                        String metodo = extraerString(r, "metodoPago");
                        if (metodo == null) metodo = "Efectivo";
                        String fecha = extraerString(r, "fechaReserva");
                        if (fecha == null) fecha = extraerString(r, "fecha");
                        filasPagos.add(new Object[]{comprobante, cliente, area, "S/ " + monto, metodo, fecha});
                    }
                }

                final double fTotal = total;
                final double fEfectivo = efectivo;
                final double fDigital = digital;
                final int fCntEfec = cntEfec;
                final int fCntDig = cntDig;
                final int fPendientes = pendientes;
                final String fTotalReservas = totalReservas == null ? "0" : totalReservas;
                final java.util.List<Object[]> fFilasPagos = filasPagos;
                final java.util.List<String> fListaAreas = listaPorArea;

                SwingUtilities.invokeLater(() -> {
                    lblTotal.setText(fTotal == 0 ? "S/ 0" : String.format("S/ %.2f", fTotal));
                    lblTotalSub.setText(fTotalReservas + " pagos completados");

                    lblEfectivo.setText(fEfectivo == 0 ? "S/ 0" : String.format("S/ %.2f", fEfectivo));
                    lblEfectivoSub.setText(fCntEfec + " transacciones");

                    lblDigital.setText(fDigital == 0 ? "S/ 0" : String.format("S/ %.2f", fDigital));
                    lblDigitalSub.setText(fCntDig + " transacciones");

                    lblPendientes.setText(String.valueOf(fPendientes));
                    lblPendientesSub.setText("reservas sin pagar");

                    lblTotalEvento.setText(fTotal == 0 ? "S/ 0" : String.format("S/ %.2f", fTotal));

                    // Actualizar tabla
                    modelTabla.setRowCount(0);
                    for (Object[] fila : fFilasPagos) modelTabla.addRow(fila);

                    // Actualizar resumen áreas
                    actualizarResumenAreas(fListaAreas);
                });

            } catch (ApiClient.HttpException e) {
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(frame,
                        "Error al cargar datos: " + e.statusCode,
                        "Error", JOptionPane.ERROR_MESSAGE));
            } catch (Exception e) {
                e.printStackTrace();
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(frame,
                        "No se pudo conectar al backend.",
                        "Error de conexión", JOptionPane.WARNING_MESSAGE));
            }
        }).start();
    }

    private void actualizarResumenAreas(java.util.List<String> areasJson) {
        panelResumenAreas.removeAll();
        if (areasJson.isEmpty()) {
            JLabel vacio = new JLabel("Sin datos de áreas");
            vacio.setFont(Dashboard.F_SMALL);
            vacio.setForeground(Dashboard.C_MUTED);
            vacio.setAlignmentX(LEFT_ALIGNMENT);
            panelResumenAreas.add(vacio);
        } else {
            for (String areaStr : areasJson) {
                String nombre = extraerString(areaStr, "area");
                String totalStr = extraerString(areaStr, "total");
                String cantidadStr = extraerString(areaStr, "cantidad");
                double total = totalStr == null ? 0 : Double.parseDouble(totalStr);
                int cantidad = cantidadStr == null ? 0 : Integer.parseInt(cantidadStr);

                JPanel fila = new JPanel(new BorderLayout(8, 0));
                fila.setOpaque(false);
                fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
                fila.setAlignmentX(LEFT_ALIGNMENT);

                JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                izq.setOpaque(false);
                JPanel dot = new JPanel() {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(0x4F, 0x46, 0xE5));
                        g2.fillOval(0, 4, 10, 10);
                        g2.dispose();
                    }
                };
                dot.setOpaque(false);
                dot.setPreferredSize(new Dimension(16, 18));
                JPanel textos = new JPanel();
                textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
                textos.setOpaque(false);
                JLabel lNombre = new JLabel(nombre);
                lNombre.setFont(Dashboard.F_MAIN);
                lNombre.setForeground(Dashboard.C_TEXT);
                JLabel lReservas = new JLabel(cantidad + " reserva" + (cantidad != 1 ? "s" : ""));
                lReservas.setFont(Dashboard.F_SMALL);
                lReservas.setForeground(Dashboard.C_MUTED);
                textos.add(lNombre);
                textos.add(lReservas);
                izq.add(dot);
                izq.add(textos);

                JLabel lMonto = new JLabel(String.format("S/ %.2f", total));
                lMonto.setFont(Dashboard.F_BOLD);
                lMonto.setForeground(Dashboard.C_TEXT);

                fila.add(izq, BorderLayout.WEST);
                fila.add(lMonto, BorderLayout.EAST);

                panelResumenAreas.add(fila);
                panelResumenAreas.add(Box.createVerticalStrut(8));
            }
        }
        panelResumenAreas.revalidate();
        panelResumenAreas.repaint();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MÉTODOS ESTÁTICOS DE PARSEO JSON (necesarios para el DTO y este panel)
    // ═══════════════════════════════════════════════════════════════════════

    private static java.util.List<String> splitJsonArray(String json) {
        java.util.List<String> lista = new ArrayList<>();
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