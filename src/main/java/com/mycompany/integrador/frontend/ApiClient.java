package com.mycompany.integrador.frontend;

import java.net.HttpURLConnection;
import java.net.*;
import java.util.Base64;

public class ApiClient {

    private static ApiClient instancia;
    private final String encodedAuth;
    private static final String BASE = "http://localhost:8081";
    private ApiClient(String usuario, String password) {
        this.encodedAuth = Base64.getEncoder().encodeToString((usuario + ":" + password).getBytes());
    }

    // ── Inicialización ─────────────────────────────────────────────────────
    public static void init(String usuario, String password) {
        instancia = new ApiClient(usuario, password);
    }

    public static ApiClient get() {
        if (instancia == null) {
            throw new IllegalStateException("ApiClient no inicializado. Llama init(user, pass) primero.");
        }
        return instancia;
    }

    // ══════════════════════════════════════════════════════════════════════
    // EVENTOS
    // ══════════════════════════════════════════════════════════════════════

    public String getEventos() throws Exception {
        return get("/api/eventos");
    }

    public String getEvento(int id) throws Exception {
        return get("/api/eventos/" + id);
    }

    public String crearEvento(String json) throws Exception {
        return post("/api/eventos", json);
    }

    public String actualizarEvento(int id, String json) throws Exception {
        return put("/api/eventos/" + id, json);
    }

    public int cancelarEvento(int id) throws Exception {
        return delete("/api/eventos/" + id);
    }

    public String getAreasDeEvento(int idEvento) throws Exception {
        return get("/api/eventos/" + idEvento + "/areas");
    }

    public String asignarAreasAEvento(int idEvento, String json) throws Exception {
        return post("/api/eventos/" + idEvento + "/areas", json);
    }

    // ══════════════════════════════════════════════════════════════════════
    // RESERVAS
    // ══════════════════════════════════════════════════════════════════════

    public String getReservas() throws Exception {
        return get("/api/reservas");
    }

    public String getReservasPorEvento(int idEvento) throws Exception {
        return get("/api/reservas/evento/" + idEvento);
    }

    public String getReserva(int id) throws Exception {
        return get("/api/reservas/" + id);
    }

    public String crearReserva(String json) throws Exception {
        return post("/api/reservas", json);
    }

    public String cambiarEstadoReserva(int id, String json) throws Exception {
        return put("/api/reservas/" + id + "/estado", json);
    }

    public int eliminarReserva(int id) throws Exception {
        return delete("/api/reservas/" + id);
    }

    // ══════════════════════════════════════════════════════════════════════
    // PAGOS
    // ══════════════════════════════════════════════════════════════════════

    public String registrarPago(String json) throws Exception {
        return post("/api/pagos", json);
    }

    public String getPagoPorReserva(int idReserva) throws Exception {
        return get("/api/pagos/" + idReserva);
    }

    public String actualizarEstadoPago(int id, String json) throws Exception {
        return put("/api/pagos/" + id + "/estado", json);
    }

    public String getRecaudacion(int idEvento) throws Exception {
        return get("/api/pagos/recaudacion?evento=" + idEvento);
    }

    // ══════════════════════════════════════════════════════════════════════
    // ÁREAS
    // ══════════════════════════════════════════════════════════════════════

    public String getAreas() throws Exception {
        return get("/api/areas");
    }

    public String getArea(int id) throws Exception {
        return get("/api/areas/" + id);
    }

    public String crearArea(String json) throws Exception {
        return post("/api/areas", json);
    }

    public String actualizarArea(int id, String json) throws Exception {
        return put("/api/areas/" + id, json);
    }

    public int desactivarArea(int id) throws Exception {
        return delete("/api/areas/" + id);
    }

    public String disponibilidadArea(int idArea, int idEvento) throws Exception {
        return get("/api/areas/" + idArea + "/disponibilidad?evento=" + idEvento);
    }

    // ══════════════════════════════════════════════════════════════════════
    // CLIENTES
    // ══════════════════════════════════════════════════════════════════════

    public String getClientes() throws Exception {
        return get("/api/clientes");
    }

    public String buscarClientePorDni(String dni) throws Exception {
        return get("/api/clientes?dni=" + dni);
    }

    public String getCliente(int id) throws Exception {
        return get("/api/clientes/" + id);
    }

    public String crearCliente(String json) throws Exception {
        return post("/api/clientes", json);
    }

    public String actualizarCliente(int id, String json) throws Exception {
        return put("/api/clientes/" + id, json);
    }

    // ══════════════════════════════════════════════════════════════════════
    // REPORTES
    // ══════════════════════════════════════════════════════════════════════

    public String getResumenReporte(int idEvento) throws Exception {
        return get("/api/reportes/resumen?evento=" + idEvento);
    }

    // ══════════════════════════════════════════════════════════════════════
    // HTTP PRIMITIVES
    // ══════════════════════════════════════════════════════════════════════

    public String get(String path) throws Exception {
        HttpURLConnection conn = abrirConn(path, "GET");
        conn.setRequestProperty("Accept", "application/json");
        return leerRespuesta(conn);
    }

    public String post(String path, String bodyJson) throws Exception {
        HttpURLConnection conn = abrirConn(path, "POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        conn.getOutputStream().write(bodyJson.getBytes());
        conn.getOutputStream().flush();
        return leerRespuesta(conn);
    }

    public String put(String path, String bodyJson) throws Exception {
        HttpURLConnection conn = abrirConn(path, "PUT");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.getOutputStream().write(bodyJson.getBytes());
        conn.getOutputStream().flush();
        return leerRespuesta(conn);
    }

    public int delete(String path) throws Exception {
        HttpURLConnection conn = abrirConn(path, "DELETE");
        return conn.getResponseCode();
    }

    // ── Helpers internos ───────────────────────────────────────────────────

    private HttpURLConnection abrirConn(String path, String metodo) throws Exception {
        URL url = new URL(BASE + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(metodo);
        conn.setRequestProperty("Authorization", "Basic " + encodedAuth);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(10000);
        return conn;
    }

    private String leerRespuesta(HttpURLConnection conn) throws Exception {
        int code = conn.getResponseCode();
        java.io.InputStream is = (code >= 200 && code < 300)
                ? conn.getInputStream()
                : conn.getErrorStream();
        if (is == null) is = conn.getInputStream();
        StringBuilder sb = new StringBuilder();
        try (java.io.BufferedReader r = new java.io.BufferedReader(
                new java.io.InputStreamReader(is, "UTF-8"))) {
            String linea;
            while ((linea = r.readLine()) != null) sb.append(linea);
        }
        conn.disconnect();
        if (code >= 400) {
            throw new HttpException("HTTP " + code + ": " + sb, code);
        }
        return sb.toString();
    }

    // ── Excepción custom ───────────────────────────────────────────────────

    public static class HttpException extends Exception {
        public final int statusCode;
        public HttpException(String msg, int code) {
            super(msg);
            this.statusCode = code;
        }
    }
}