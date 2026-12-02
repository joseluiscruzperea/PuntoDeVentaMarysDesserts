package Principal.PuntoVentaMarysDesserts.Modelo;

public class ReporteDevoluciones extends ReporteBase {
    public enum Tipo {
        POR_PERIODO("Devoluciones por Periodo", "devoluciones_periodo.jrxml", "Historial de devoluciones totales y parciales por rango de fechas"),
        PRODUCTOS_DEVUELTOS("Productos Devueltos", "productos_devueltos.jrxml", "Detalle de postres reingresados o cancelados");

        final String titulo; final String jrxml; final String desc;
        Tipo(String t, String j, String d) { this.titulo = t; this.jrxml = j; this.desc = d; }
    }
    public ReporteDevoluciones(Tipo tipo) { super(tipo.titulo, tipo.jrxml, tipo.desc); }
}
