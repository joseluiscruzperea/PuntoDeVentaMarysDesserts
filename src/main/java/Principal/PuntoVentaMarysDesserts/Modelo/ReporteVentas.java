package Principal.PuntoVentaMarysDesserts.Modelo;

public class ReporteVentas extends ReporteBase {
    public enum Tipo {
        DIARIAS("Ventas Diarias", "ventas_diarias.jrxml", "Detalle de ventas realizadas en una fecha específica"),
        POR_PERIODO("Ventas por Periodo", "ventas_periodo.jrxml", "Ventas filtradas entre fecha de inicio y fin"),
        POR_CATEGORIA("Ventas por Categoría", "ventas_categoria.jrxml", "Ingresos y piezas vendidas agrupadas por categoría"),
        MAS_VENDIDOS("Productos Más Vendidos", "productos_mas_vendidos.jrxml", "Ranking de los postres favoritos de Mary's Desserts"),
        TICKET("Ticket de Venta", "ticket_venta.jrxml", "Comprobante individual de venta por folio");

        final String titulo; final String jrxml; final String desc;
        Tipo(String t, String j, String d) { this.titulo = t; this.jrxml = j; this.desc = d; }
    }
    public ReporteVentas(Tipo tipo) { super(tipo.titulo, tipo.jrxml, tipo.desc); }
}
