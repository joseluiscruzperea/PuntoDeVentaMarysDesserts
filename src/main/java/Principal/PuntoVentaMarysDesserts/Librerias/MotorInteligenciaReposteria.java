package Principal.PuntoVentaMarysDesserts.Librerias;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import Principal.PuntoVentaMarysDesserts.Modelo.BaseDatos;
import Principal.PuntoVentaMarysDesserts.Modelo.Conexion_Access;
import Principal.PuntoVentaMarysDesserts.Modelo.Producto;

/**
 * Motor de Inteligencia Artificial local para Mary's Desserts.
 * Incluye recomendación de compra, tendencias por temporada (Navidad, San Valentín, etc.),
 * asesoría de costeo de recetas, plan de horneado/insumos y chat empresarial.
 */
public class MotorInteligenciaReposteria {

    private final String rutaBd;

    public MotorInteligenciaReposteria(String rutaBd) {
        this.rutaBd = rutaBd;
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

    /**
     * Genera recomendaciones de postres en tendencia por temporada (solicitado en entrevista).
     */
    public String generarTendenciasTemporada(String temporada) {
        String t = temporada == null ? "" : temporada.toLowerCase();
        if (t.contains("san valent") || t.contains("febrero") || t.contains("amor")) {
            return "=== 💘 TENDENCIAS DE REPOSTERÍA · SAN VALENTÍN (IA) ===\n\n"
                    + "1. Cajas de Galletas Glaseadas en forma de corazón (alta demanda en Instagram).\n"
                    + "2. Bento Cakes personalizados con dedicatorias cortas.\n"
                    + "3. Fresas cubiertas con chocolate y roles de canela Red Velvet.\n"
                    + "4. Cajas degustación mixtas (2 roles + 2 chunky cookies + 2 muffins Nutella).\n\n"
                    + "💡 Tip de margen: en cajas de regalo puedes aplicar entre 35% y 45% de ganancia.";
        }
        if (t.contains("madre") || t.contains("mayo")) {
            return "=== 💐 TENDENCIAS DE REPOSTERÍA · DÍA DE LAS MADRES (IA) ===\n\n"
                    + "1. Cheesecakes enteros de frutos rojos / zarzamora con decoración floral.\n"
                    + "2. Charolas de Mini Pays de Nuez y Besos de Nuez en caja de regalo.\n"
                    + "3. Ramo de cupcakes artesanales con betún de queso crema.\n\n"
                    + "💡 Tip: abrir agenda de pedidos con 7 días de anticipación y 50% de anticipo.";
        }
        return "=== 🎄 TENDENCIAS DE POSTRES PARA NAVIDAD Y TEMPORADA INVIERNO (IA) ===\n\n"
                + "1. Roles de Canela Navideños (glaseado de queso crema, nuez caramelizada y toque de especias).\n"
                + "2. Cajas de Galletas de Jengibre y Mantequilla Glaseadas (árboles, estrellas y corazones).\n"
                + "3. Cheesecake Entero Tortuga / Ferrero / Lotus Biscoff para cenas familiares.\n"
                + "4. Charolas de Besos de Nuez y Mini Pays de Nuez listos para regalar en intercambios.\n"
                + "5. Muffins rellenos de Nutella y Brownie Bites en caja navideña con sticker Mary's.\n\n"
                + "💡 Estrategia sugerida para @marys.dssrts:\n"
                + "• Ofrecer preventa por paquete (cajas de 6 y 12 piezas) cerrando pedidos 48h antes.\n"
                + "• Usar la pestaña 'Costeo Recetas' para asegurar mínimo 30%–40% de margen incluyendo gas y empaque.";
    }

    public String generarPlanReabastecimiento() {
        Conexion_Access conexion = new Conexion_Access("", rutaBd, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        String sql = "SELECT p.codigo_sku, p.nombre_producto, p.stock, p.stock_minimo, pr.nombre_empresa, pr.telefono, "
                + "COALESCE((SELECT SUM(dp.cantidad) FROM detalle_pedido dp WHERE dp.id_producto = p.id_producto), 0) AS vendidos "
                + "FROM productos p INNER JOIN proveedores pr ON p.id_proveedor = pr.id_proveedor "
                + "WHERE p.activo = 1 AND p.stock <= p.stock_minimo ORDER BY p.stock ASC";
        ArrayList<String[]> filas = bd.consultarSQL(sql);
        conexion.cerrarConexion();

        StringBuilder sb = new StringBuilder();
        sb.append("=== PLAN DE HORNEADO Y REABASTECIMIENTO DE INSUMOS (IA) ===\n");
        sb.append("Postres/insumos detectados por debajo del stock mínimo: ").append(filas.size()).append("\n\n");

        int limite = Math.min(filas.size(), 15);
        for (int i = 0; i < limite; i++) {
            String[] f = filas.get(i);
            int stock = Integer.parseInt(f[2]);
            int min = Integer.parseInt(f[3]);
            int vendidos = (int) Double.parseDouble(f[6]);
            int sugerido = Math.max((min * 2) - stock, vendidos + min);
            String urgencia = stock <= 2 ? "CRÍTICA" : "ALTA";
            sb.append(String.format("• [%s] %s - %s | Stock: %d (Mín: %d) -> Surtir/Hornear: %d u. (%s)\n",
                    urgencia, f[0], f[1], stock, min, sugerido, f[4]));
        }
        return sb.toString();
    }

    public String generarResumenEjecutivoAutomatico() {
        Conexion_Access conexion = new Conexion_Access("", rutaBd, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        ArrayList<String[]> kpis = bd.consultarSQL(
                "SELECT COUNT(id_pedido), COALESCE(SUM(total), 0), COALESCE(AVG(total), 0) FROM pedidos WHERE estado <> 'Cancelado'");
        ArrayList<String[]> topCat = bd.consultarSQL(
                "SELECT c.nombre_categoria, SUM(dp.cantidad * dp.precio_venta) AS ingresos "
                + "FROM categorias c INNER JOIN productos p ON c.id_categoria = p.id_categoria "
                + "INNER JOIN detalle_pedido dp ON p.id_producto = dp.id_producto "
                + "INNER JOIN pedidos pe ON dp.id_pedido = pe.id_pedido "
                + "WHERE pe.estado <> 'Cancelado' GROUP BY c.nombre_categoria ORDER BY ingresos DESC");
        ArrayList<String[]> bajoStock = bd.consultarSQL(
                "SELECT COUNT(id_producto) FROM productos WHERE activo = 1 AND stock <= stock_minimo");
        ArrayList<String[]> devTotal = bd.consultarSQL(
                "SELECT COUNT(id_devolucion), COALESCE(SUM(monto_reembolsado), 0) FROM devoluciones");
        conexion.cerrarConexion();

        int numVentas = kpis.isEmpty() ? 0 : Integer.parseInt(kpis.get(0)[0]);
        double ingresos = kpis.isEmpty() ? 0 : Double.parseDouble(kpis.get(0)[1]);
        double ticketProm = kpis.isEmpty() ? 0 : Double.parseDouble(kpis.get(0)[2]);
        int alertas = bajoStock.isEmpty() ? 0 : Integer.parseInt(bajoStock.get(0)[0]);
        int numDev = devTotal.isEmpty() ? 0 : Integer.parseInt(devTotal.get(0)[0]);
        double montoDev = devTotal.isEmpty() ? 0 : Double.parseDouble(devTotal.get(0)[1]);
        String catLider = topCat.isEmpty() ? "Sin datos" : topCat.get(0)[0];
        double ingLider = topCat.isEmpty() ? 0 : Double.parseDouble(topCat.get(0)[1]);
        double proyeccionProxMes = ingresos * 0.45;

        StringBuilder sb = new StringBuilder();
        sb.append("=== RESUMEN EJECUTIVO AUTOMÁTICO · MARY'S DESSERTS (@marys.dssrts) ===\n\n");
        sb.append(String.format("• Pedidos válidos registrados: %d\n", numVentas));
        sb.append(String.format("• Ingresos acumulados: $%,.2f MXN\n", ingresos));
        sb.append(String.format("• Ticket promedio por pedido: $%,.2f MXN\n", ticketProm));
        sb.append(String.format("• Categoría estrella: %s ($%,.2f MXN)\n", catLider, ingLider));
        sb.append(String.format("• Cancelaciones/Devoluciones: %d ($%,.2f MXN)\n", numDev, montoDev));
        sb.append(String.format("• Alertas de bajo stock: %d productos\n\n", alertas));
        sb.append("📈 PREDICCIÓN DE DEMANDA (PRÓXIMO MES):\n");
        sb.append(String.format("Se proyectan ingresos estimados de $%,.2f MXN impulsados por '%s'.\n", proyeccionProxMes, catLider));
        return sb.toString();
    }

    public String responderConsultaEmpresarial(String pregunta) {
        if (pregunta == null || pregunta.trim().isEmpty()) {
            return "Escribe una consulta, por ejemplo: 'Postres en tendencia para Navidad', 'Cómo costear mi receta con 30% de ganancia' o 'Top postres vendidos'.";
        }
        String p = pregunta.toLowerCase();
        if (p.contains("navidad") || p.contains("tendencia") || p.contains("temporada") || p.contains("san valent") || p.contains("madre")) {
            return generarTendenciasTemporada(p);
        }
        if (p.contains("receta") || p.contains("ingrediente") || p.contains("gramo") || p.contains("ganancia") || p.contains("coste") || p.contains("precio")) {
            return "🥣 ASISTENTE IA DE COSTEO DE RECETAS:\n\n"
                    + "Para calcular el precio exacto de cualquier receta:\n"
                    + "1. Ve a la sección '🥣 Costeo Recetas' en el menú izquierdo.\n"
                    + "2. Ingresa cada ingrediente con su precio de compra, gramos totales del paquete y gramos usados.\n"
                    + "3. Agrega tu gasto estimado de gas, luz y empaques (domos/stickers).\n"
                    + "4. Indica cuántas porciones salen y tu porcentaje de ganancia (ej. 30%).\n\n"
                    + "Fórmula aplicada: Precio Sugerido = (Costo Total / Porciones) × (1 + Margen%).";
        }
        if (p.contains("reabastec") || p.contains("stock") || p.contains("horne") || p.contains("agot") || p.contains("insumo")) {
            return generarPlanReabastecimiento();
        }
        if (p.contains("resumen") || p.contains("ejecutivo") || p.contains("predic") || p.contains("demanda") || p.contains("ingreso")) {
            return generarResumenEjecutivoAutomatico();
        }
        if (p.contains("vendid") || p.contains("estrella") || p.contains("popular") || p.contains("top")) {
            Conexion_Access conexion = new Conexion_Access("", rutaBd, "", "");
            BaseDatos bd = new BaseDatos(conexion.getConexion());
            ArrayList<String[]> top = bd.consultarSQL(
                    "SELECT p.codigo_sku, p.nombre_producto, SUM(dp.cantidad) AS uds, SUM(dp.cantidad * dp.precio_venta) AS total "
                    + "FROM productos p INNER JOIN detalle_pedido dp ON p.id_producto = dp.id_producto "
                    + "INNER JOIN pedidos pe ON dp.id_pedido = pe.id_pedido WHERE pe.estado <> 'Cancelado' "
                    + "GROUP BY p.codigo_sku, p.nombre_producto ORDER BY uds DESC");
            conexion.cerrarConexion();

            StringBuilder sb = new StringBuilder("🏆 TOP POSTRES MÁS VENDIDOS (Mary's Desserts):\n");
            int max = Math.min(top.size(), 5);
            for (int i = 0; i < max; i++) {
                String[] f = top.get(i);
                sb.append(String.format("%d. %s - %s | %s pzas | $%,.2f\n",
                        i + 1, f[0], f[1], f[2], Double.parseDouble(f[3])));
            }
            return sb.toString();
        }
        return "🤖 Asistente IA Mary's Desserts:\nPuedo ayudarte con:\n"
                + "• 'Postres en tendencia para Navidad / San Valentín'\n"
                + "• 'Cómo costear una receta con 30% de ganancia'\n"
                + "• 'Resumen ejecutivo y predicción de demanda'\n"
                + "• 'Top postres más vendidos'\n"
                + "• 'Plan de horneado e insumos'";
    }
}
