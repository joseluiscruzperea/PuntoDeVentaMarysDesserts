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
 * Recomendación de compra, plan de horneado/reabastecimiento sugerido,
 * predicción de demanda, resumen ejecutivo y chat de consulta empresarial.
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
        sb.append("=== PLAN DE HORNEADO Y REABASTECIMIENTO INTELIGENTE (IA) ===\n");
        sb.append("Postres detectados con stock bajo o mínimo: ").append(filas.size()).append("\n\n");

        int limite = Math.min(filas.size(), 15);
        for (int i = 0; i < limite; i++) {
            String[] f = filas.get(i);
            int stock = Integer.parseInt(f[2]);
            int min = Integer.parseInt(f[3]);
            int vendidos = (int) Double.parseDouble(f[6]);
            int sugerido = Math.max((min * 2) - stock, vendidos + min);
            String urgencia = stock <= 2 ? "CRÍTICA" : "ALTA";
            sb.append(String.format("• [%s] %s - %s | Stock: %d (Mín: %d) -> Hornear/Surtir: %d u. (Prov. insumos: %s)\n",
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
        sb.append(String.format("• Devoluciones/Cancelaciones: %d ($%,.2f MXN)\n", numDev, montoDev));
        sb.append(String.format("• Alertas de bajo stock: %d postres\n\n", alertas));
        sb.append("📈 PREDICCIÓN DE DEMANDA (PRÓXIMO MES):\n");
        sb.append(String.format("Se proyectan ingresos estimados de $%,.2f MXN impulsados por '%s'.\n", proyeccionProxMes, catLider));
        sb.append("Recomendación IA: priorizar horneado de Roles de Canela, Muffins de Nutella y atender los ").append(alertas).append(" productos con bajo stock.");
        return sb.toString();
    }

    public String responderConsultaEmpresarial(String pregunta) {
        if (pregunta == null || pregunta.trim().isEmpty()) {
            return "Escribe una consulta, por ejemplo: '¿Qué postres son los más vendidos?', 'Plan de horneado / bajo stock' o 'Resumen ejecutivo'.";
        }
        String p = pregunta.toLowerCase();
        if (p.contains("reabastec") || p.contains("stock") || p.contains("horne") || p.contains("agot")) {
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
        if (p.contains("devoluc") || p.contains("cancel")) {
            Conexion_Access conexion = new Conexion_Access("", rutaBd, "", "");
            BaseDatos bd = new BaseDatos(conexion.getConexion());
            ArrayList<String[]> devs = bd.consultarSQL(
                    "SELECT folio_comprobante, fecha_devolucion, tipo_devolucion, monto_reembolsado, motivo FROM devoluciones ORDER BY id_devolucion DESC");
            conexion.cerrarConexion();
            StringBuilder sb = new StringBuilder("↩️ ANÁLISIS DE DEVOLUCIONES:\n");
            for (String[] d : devs) {
                sb.append(String.format("• %s (%s) [%s] -$%,.2f | %s\n",
                        d[0], d[1], d[2], Double.parseDouble(d[3]), d[4]));
            }
            return sb.toString();
        }
        return "🤖 Asistente IA Mary's Desserts:\nPuedo responderte sobre:\n• Resumen ejecutivo y predicción de demanda\n• Top postres más vendidos\n• Plan de horneado / bajo stock\n• Análisis de devoluciones";
    }
}
