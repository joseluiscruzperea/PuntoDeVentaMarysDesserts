package Principal.PuntoVentaMarysDesserts.Modelo;

import java.util.Objects;

public class ItemCarrito {
    private Producto producto;
    private int cantidad;

    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() { return producto; }
    public String getCodigoSku() { return producto.getCodigoSku(); }
    public String getNombreProducto() { return producto.getNombreProducto(); }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public double getPrecioUnitario() { return producto.getPrecioUnitario(); }
    public double getSubtotal() { return producto.getPrecioUnitario() * cantidad; }
    public String getPrecioFormateado() { return String.format("$%.2f", getPrecioUnitario()); }
    public String getSubtotalFormateado() { return String.format("$%.2f", getSubtotal()); }

    @Override
    public int hashCode() { return Objects.hash(producto.getCodigoSku()); }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ItemCarrito other = (ItemCarrito) obj;
        return Objects.equals(producto.getCodigoSku(), other.producto.getCodigoSku());
    }
}
