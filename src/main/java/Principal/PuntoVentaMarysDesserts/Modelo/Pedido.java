package Principal.PuntoVentaMarysDesserts.Modelo;

public class Pedido extends EntidadBase {
    private String folioTicket;
    private int idCliente;
    private String nombreCliente;
    private String fechaPedido;
    private String fechaEntrega;
    private String estado;
    private String metodoPago;
    private String notasPedido;
    private double subtotal;
    private double descuento;
    private double impuesto;
    private double total;

    public Pedido(int id, String folioTicket, int idCliente, String nombreCliente, String fechaPedido,
                  String fechaEntrega, String estado, String metodoPago, String notasPedido,
                  double subtotal, double descuento, double impuesto, double total) {
        super(id);
        this.folioTicket = folioTicket;
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.fechaPedido = fechaPedido;
        this.fechaEntrega = fechaEntrega;
        this.estado = estado;
        this.metodoPago = metodoPago;
        this.notasPedido = notasPedido;
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.impuesto = impuesto;
        this.total = total;
    }

    public String getFolioTicket() { return folioTicket; }
    public int getIdCliente() { return idCliente; }
    public String getNombreCliente() { return nombreCliente; }
    public String getFechaPedido() { return fechaPedido; }
    public String getFechaEntrega() { return fechaEntrega; }
    public String getEstado() { return estado; }
    public String getMetodoPago() { return metodoPago; }
    public String getNotasPedido() { return notasPedido; }
    public double getSubtotal() { return subtotal; }
    public double getDescuento() { return descuento; }
    public double getImpuesto() { return impuesto; }
    public double getTotal() { return total; }
    public String getTotalFormateado() { return String.format("$%.2f", total); }

    @Override
    public String getResumen() { return folioTicket + " - " + nombreCliente + " (" + getTotalFormateado() + ")"; }
    @Override
    public boolean validarDatos() { return folioTicket != null && !folioTicket.isEmpty() && total >= 0; }
    @Override
    public String toString() { return folioTicket + " | " + fechaPedido + " | " + getTotalFormateado(); }
}
