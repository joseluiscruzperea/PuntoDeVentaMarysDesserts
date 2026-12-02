package Principal.PuntoVentaMarysDesserts.Modelo;

public class DetallePedido extends EntidadBase {
    private int idPedido;
    private int idProducto;
    private String codigoSku;
    private String nombreProducto;
    private int cantidad;
    private double precioVenta;

    public DetallePedido(int id, int idPedido, int idProducto, String codigoSku, String nombreProducto, int cantidad, double precioVenta) {
        super(id);
        this.idPedido = idPedido;
        this.idProducto = idProducto;
        this.codigoSku = codigoSku;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioVenta = precioVenta;
    }

    public int getIdPedido() { return idPedido; }
    public int getIdProducto() { return idProducto; }
    public String getCodigoSku() { return codigoSku; }
    public String getNombreProducto() { return nombreProducto; }
    public int getCantidad() { return cantidad; }
    public double getPrecioVenta() { return precioVenta; }
    public double getSubtotal() { return cantidad * precioVenta; }
    public String getSubtotalFormateado() { return String.format("$%.2f", getSubtotal()); }

    @Override
    public String getResumen() { return cantidad + "x " + nombreProducto; }
    @Override
    public boolean validarDatos() { return cantidad > 0 && precioVenta > 0; }
}
