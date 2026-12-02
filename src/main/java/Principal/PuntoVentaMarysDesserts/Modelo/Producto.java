package Principal.PuntoVentaMarysDesserts.Modelo;

import java.util.Objects;

public class Producto extends EntidadBase {
    private String codigoSku;
    private String nombreProducto;
    private String presentacion;
    private double precioUnitario;
    private int stock;
    private int stockMinimo;
    private int idCategoria;
    private int idSubcategoria;
    private int idProveedor;
    private String nombreCategoria;
    private String nombreSubcategoria;
    private String rutaImagen;
    private String descripcion;

    public Producto(int id, String codigoSku, String nombreProducto, String presentacion, double precioUnitario,
                    int stock, int stockMinimo, int idCategoria, int idSubcategoria, int idProveedor,
                    String nombreCategoria, String nombreSubcategoria, String rutaImagen, boolean activo, String descripcion) {
        super(id, activo);
        this.codigoSku = codigoSku;
        this.nombreProducto = nombreProducto;
        this.presentacion = presentacion;
        this.precioUnitario = precioUnitario;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.idCategoria = idCategoria;
        this.idSubcategoria = idSubcategoria;
        this.idProveedor = idProveedor;
        this.nombreCategoria = nombreCategoria;
        this.nombreSubcategoria = nombreSubcategoria;
        this.rutaImagen = rutaImagen;
        this.descripcion = descripcion;
    }

    public String getCodigoSku() { return codigoSku; }
    public String getNombreProducto() { return nombreProducto; }
    public String getPresentacion() { return presentacion; }
    public double getPrecioUnitario() { return precioUnitario; }
    public int getStock() { return stock; }
    public int getStockMinimo() { return stockMinimo; }
    public int getIdCategoria() { return idCategoria; }
    public int getIdSubcategoria() { return idSubcategoria; }
    public int getIdProveedor() { return idProveedor; }
    public String getNombreCategoria() { return nombreCategoria; }
    public String getNombreSubcategoria() { return nombreSubcategoria; }
    public String getRutaImagen() { return rutaImagen; }
    public String getDescripcion() { return descripcion; }

    public String getEstadoStock() {
        if (stock <= 0) return "AGOTADO";
        if (stock <= stockMinimo) return "BAJO STOCK";
        return "DISPONIBLE";
    }

    public String getPrecioFormateado() { return String.format("$%.2f", precioUnitario); }

    @Override
    public String getResumen() { return codigoSku + " - " + nombreProducto + " (" + getPrecioFormateado() + ")"; }

    @Override
    public boolean validarDatos() {
        return codigoSku != null && !codigoSku.trim().isEmpty()
                && nombreProducto != null && !nombreProducto.trim().isEmpty()
                && precioUnitario > 0 && stock >= 0;
    }

    @Override
    public int hashCode() { return Objects.hash(codigoSku); }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Producto other = (Producto) obj;
        return Objects.equals(codigoSku, other.codigoSku);
    }

    @Override
    public String toString() { return codigoSku + " - " + nombreProducto; }
}
