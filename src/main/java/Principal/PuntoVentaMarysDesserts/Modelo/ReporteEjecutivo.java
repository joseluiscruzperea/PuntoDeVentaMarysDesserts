package Principal.PuntoVentaMarysDesserts.Modelo;

public class ReporteEjecutivo extends ReporteBase {
    public enum Tipo {
        INGRESOS_PERIODO("Ingresos por Periodo", "ingresos_periodo.jrxml", "Resumen financiero de subtotal, descuentos, IVA e ingresos netos"),
        COMPARATIVO_MENSUAL("Comparativo Mensual", "comparativo_mensual.jrxml", "Comparativo de ventas e ingresos agrupados por mes"),
        ESTADISTICAS_GENERALES("Estadísticas Generales", "estadisticas_generales.jrxml", "Indicadores globales de catálogo, ventas y devoluciones");

        final String titulo; final String jrxml; final String desc;
        Tipo(String t, String j, String d) { this.titulo = t; this.jrxml = j; this.desc = d; }
    }
    public ReporteEjecutivo(Tipo tipo) { super(tipo.titulo, tipo.jrxml, tipo.desc); }
}
