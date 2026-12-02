package Principal.PuntoVentaMarysDesserts.Modelo;

public class ReporteInventario extends ReporteBase {
    public enum Tipo {
        GENERAL("Inventario General", "inventario_general.jrxml", "Listado completo de postres activos con existencias y precios"),
        POR_CATEGORIA("Inventario por Categoría", "inventario_categoria.jrxml", "Existencias filtradas por categoría de repostería"),
        POR_SUBCATEGORIA("Inventario por Subcategoría", "inventario_subcategoria.jrxml", "Existencias filtradas por subcategoría"),
        BAJO_STOCK("Productos con Bajo Stock", "productos_bajo_stock.jrxml", "Alerta de postres con stock igual o inferior al mínimo");

        final String titulo; final String jrxml; final String desc;
        Tipo(String t, String j, String d) { this.titulo = t; this.jrxml = j; this.desc = d; }
    }
    public ReporteInventario(Tipo tipo) { super(tipo.titulo, tipo.jrxml, tipo.desc); }
}
