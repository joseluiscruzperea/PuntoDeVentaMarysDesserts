package Principal.PuntoVentaMarysDesserts.Librerias;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import Principal.PuntoVentaMarysDesserts.Modelo.BaseDatos;
import Principal.PuntoVentaMarysDesserts.Modelo.Conexion_Access;
import Principal.PuntoVentaMarysDesserts.Modelo.Producto;

/**
 * Motor de Inteligencia Artificial con integración a Ollama (http://localhost:11434)
 * y respaldo local inteligente para Mary's Desserts (@marys.dssrts).
 */
public class MotorInteligenciaReposteria {

    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";
    private final String rutaBd;
    private final HttpClient httpClient;
    private String modeloOllama = "qwen2.5:3b";

    public MotorInteligenciaReposteria(String rutaBd) {
        this.rutaBd = rutaBd;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public String getModeloOllama() { return modeloOllama; }
    public void setModeloOllama(String modeloOllama) {
        if (modeloOllama != null && !modeloOllama.trim().isEmpty()) {
            this.modeloOllama = modeloOllama.trim();
        }
    }

    /**
     * Consulta al modelo LLM local en Ollama inyectando datos reales de Mary's Desserts.
     * Si Ollama no está encendido, responde automáticamente con el motor local de respaldo.
     */
    public String consultarOllamaConContexto(String preguntaUsuario) {
        if (preguntaUsuario == null || preguntaUsuario.trim().isEmpty()) {
            return "Escribe una pregunta para Ollama, por ejemplo: '¿Qué postres están en tendencia para Navidad?' o 'Ayúdame a costear 20 roles de canela con 30% de ganancia'.";
        }

        String contextoNegocio = construirContextoNegocio();
        String promptCompleto = "Eres el asistente de Inteligencia Artificial oficial de 'Mary's Desserts' (@marys.dssrts), "
                + "un emprendimiento mexicano de repostería artesanal que trabaja sobre pedido (roles de canela, muffins rellenos de Nutella, "
                + "cheesecakes en rebanada y enteros, mini pays de nuez, chunky cookies, galletas glaseadas y besos de nuez). "
                + "Responde siempre en español claro, práctico, amigable y conciso (máximo 200 palabras).\n\n"
                + "DATOS ACTUALES DEL NEGOCIO (desde Access):\n" + contextoNegocio + "\n\n"
                + "PREGUNTA DE MARY:\n" + preguntaUsuario;

        try {
            String jsonBody = "{\"model\":\"" + escaparJson(modeloOllama)
                    + "\",\"prompt\":\"" + escaparJson(promptCompleto)
                    + "\",\"stream\":false}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(OLLAMA_URL))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .timeout(Duration.ofSeconds(60))
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                String texto = extraerCampoResponseJson(response.body());
                if (texto != null && !texto.isEmpty()) {
                    return "🤖 Ollama (" + modeloOllama + ") · Mary's Desserts:\n\n" + texto.trim();
                }
            }
            return "⚠️ Ollama respondió con código " + response.statusCode() + ".\n\n"
                    + responderConsultaLocal(preguntaUsuario);
        } catch (Exception ex) {
            return "⚠️ No se pudo conectar con Ollama en localhost:11434 (verifica que Ollama esté ejecutándose).\n"
                    + "Usando motor local de respaldo:\n\n" + responderConsultaLocal(preguntaUsuario);
        }
    }

    private String construirContextoNegocio() {
        Conexion_Access conexion = new Conexion_Access("", rutaBd, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        ArrayList<String[]> kpis = bd.consultarSQL(
                "SELECT COUNT(id_pedido), COALESCE(SUM(total), 0) FROM pedidos WHERE estado <> 'Cancelado'");
        ArrayList<String[]> top = bd.consultarSQL(
                "SELECT p.nombre_producto, SUM(dp.cantidad) AS uds FROM productos p "
                + "INNER JOIN detalle_pedido dp ON p.id_producto = dp.id_producto "
                + "INNER JOIN pedidos pe ON dp.id_pedido = pe.id_pedido WHERE pe.estado <> 'Cancelado' "
                + "GROUP BY p.nombre_producto ORDER BY uds DESC");
        ArrayList<String[]> bajo = bd.consultarSQL(
                "SELECT COUNT(id_producto) FROM productos WHERE activo = 1 AND stock <= stock_minimo");
        conexion.cerrarConexion();

        StringBuilder sb = new StringBuilder();
        if (!kpis.isEmpty()) {
            sb.append("- Pedidos válidos: ").append(kpis.get(0)[0])
              .append(" | Ingresos acumulados: $").append(kpis.get(0)[1]).append(" MXN\n");
        }
        if (!bajo.isEmpty()) {
            sb.append("- Productos/insumos en alerta de bajo stock: ").append(bajo.get(0)[0]).append("\n");
        }
        sb.append("- Top postres más vendidos: ");
        int lim = Math.min(top.size(), 4);
        for (int i = 0; i < lim; i++) {
            sb.append(top.get(i)[0]).append(" (").append(top.get(i)[1]).append(" pzas)");
            if (i < lim - 1) sb.append(", ");
        }
        return sb.toString();
    }

    private String escaparJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }

    private String extraerCampoResponseJson(String json) {
        String clave = "\"response\":\"";
        int idx = json.indexOf(clave);
        if (idx == -1) return null;
        int i = idx + clave.length();
        StringBuilder sb = new StringBuilder();
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char next = json.charAt(i + 1);
                if (next == 'n') { sb.append('\n'); i += 2; continue; }
                if (next == 'r') { i += 2; continue; }
                if (next == 't') { sb.append('\t'); i += 2; continue; }
                if (next == '"') { sb.append('"'); i += 2; continue; }
                if (next == '\\') { sb.append('\\'); i += 2; continue; }
                if (next == 'u' && i + 5 < json.length()) {
                    try {
                        int code = Integer.parseInt(json.substring(i + 2, i + 6), 16);
                        sb.append((char) code);
                        i += 6;
                        continue;
                    } catch (NumberFormatException ignored) {}
                }
            }
            if (c == '"') break;
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    public List<String> recomendarCompra(Producto productoSeleccionado, List<Producto> catalogo) {
        List<String> recomendaciones = new ArrayList<>();
        if (productoSeleccionado == null) {
            recomendaciones.add("Selecciona un postre para recibir sugerencias de combinación inteligente.");
            return recomendaciones;
        }

        Conexion_Access conexion = new Conexion_Access("", rutaBd, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        String sql = "SELECT p.codigo_sku, p.nombre_producto, p.precio_unitario, COUNT(dp2.id_producto) AS veces "
                + "FROM detalle_pedido dp1 "
                + "INNER JOIN detalle_pedido dp2 ON dp1.id_pedido = dp2.id_pedido AND dp1.id_producto <> dp2.id_producto "
                + "INNER JOIN productos p ON dp2.id_producto = p.id_producto "
                + "WHERE dp1.id_producto = " + productoSeleccionado.getId() + " AND p.activo = 1 AND p.stock > 0 "
                + "GROUP BY p.codigo_sku, p.nombre_producto, p.precio_unitario ORDER BY veces DESC";
        ArrayList<String[]> coocurrencias = bd.consultarSQL(sql);
        conexion.cerrarConexion();

        for (String[] fila : coocurrencias) {
            recomendaciones.add("🧁 Frecuentemente combinado con este postre: "
                    + fila[0] + " - " + fila[1] + " ($" + fila[2] + ")");
        }

        if (recomendaciones.size() < 3 && catalogo != null) {
            List<Producto> similares = catalogo.stream()
                    .filter(p -> p.isActivo() && p.getStock() > 0 && p.getId() != productoSeleccionado.getId())
                    .filter(p -> p.getIdCategoria() == productoSeleccionado.getIdCategoria()
                            || p.getIdCategoria() == 18 || p.getIdCategoria() == 19)
                    .sorted(Comparator.comparingDouble(p -> Math.abs(p.getPrecioUnitario() - productoSeleccionado.getPrecioUnitario() * 0.7)))
                    .limit(3 - recomendaciones.size())
                    .collect(Collectors.toList());
            for (Producto sim : similares) {
                recomendaciones.add("✨ Sugerencia de acompañamiento: " + sim.getCodigoSku()
                        + " - " + sim.getNombreProducto() + " (" + sim.getPrecioFormateado() + ")");
            }
        }
        return recomendaciones;
    }

    public String generarTendenciasTemporada(String temporada) {
        return consultarOllamaConContexto("¿Qué 5 postres están en tendencia para " + temporada
                + " que encajen con Mary's Desserts (roles de canela, muffins, cheesecakes, galletas y pays) y qué precio sugerirías en MXN?");
    }

    public String generarPlanReabastecimiento() {
        Conexion_Access conexion = new Conexion_Access("", rutaBd, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        String sql = "SELECT p.codigo_sku, p.nombre_producto, p.stock, p.stock_minimo, pr.nombre_empresa "
                + "FROM productos p INNER JOIN proveedores pr ON p.id_proveedor = pr.id_proveedor "
                + "WHERE p.activo = 1 AND p.stock <= p.stock_minimo ORDER BY p.stock ASC";
        ArrayList<String[]> filas = bd.consultarSQL(sql);
        conexion.cerrarConexion();

        StringBuilder sb = new StringBuilder();
        sb.append("=== PLAN DE HORNEADO Y REABASTECIMIENTO DE INSUMOS ===\n");
        sb.append("Productos con alerta de stock mínimo: ").append(filas.size()).append("\n\n");
        int limite = Math.min(filas.size(), 15);
        for (int i = 0; i < limite; i++) {
            String[] f = filas.get(i);
            int stock = Integer.parseInt(f[2]);
            int min = Integer.parseInt(f[3]);
            sb.append(String.format("• %s - %s | Stock: %d (Mín: %d) -> Surtir: %d u. (%s)\n",
                    f[0], f[1], stock, min, Math.max(min * 2 - stock, 6), f[4]));
        }
        return sb.toString();
    }

    public String generarResumenEjecutivoAutomatico() {
        return consultarOllamaConContexto("Dame un resumen ejecutivo breve del desempeño actual de Mary's Desserts "
                + "con los datos reales proporcionados y 3 recomendaciones prácticas para aumentar las ventas este mes.");
    }

    public String responderConsultaLocal(String pregunta) {
        String p = pregunta == null ? "" : pregunta.toLowerCase();
        if (p.contains("navidad") || p.contains("tendencia") || p.contains("temporada")) {
            return "🎄 TENDENCIAS NAVIDEÑAS:\n1. Roles de Canela con especias y nuez.\n2. Galletas glaseadas navideñas.\n3. Cheesecake Tortuga / Biscoff.\n4. Charolas de Besos de Nuez y Mini Pays.";
        }
        if (p.contains("reabastec") || p.contains("stock") || p.contains("insumo")) {
            return generarPlanReabastecimiento();
        }
        return "🤖 Respaldo local Mary's Desserts:\nContexto actual:\n" + construirContextoNegocio();
    }
}
