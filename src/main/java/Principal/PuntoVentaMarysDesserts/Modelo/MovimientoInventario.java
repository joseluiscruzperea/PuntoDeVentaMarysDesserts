package Principal.PuntoVentaMarysDesserts.Modelo;

public class MovimientoInventario extends EntidadBase {
    private int idProducto;
    private String codigoSku;
    private String nombreProducto;
    private String tipoMovimiento;
    private int cantidad;
    private int stockAnterior;
    private int stockNuevo;
    private String motivo;
    private String fechaMovimiento;

    public MovimientoInventario(int id, int idProducto, String codigoSku, String nombreProducto, String tipoMovimiento,
                                int cantidad, int stockAnterior, int stockNuevo, String motivo, String fechaMovimiento) {
        super(id);
        this.idProducto = idProducto;
        this.codigoSku = codigoSku;
        this.nombreProducto = nombreProducto;
        this.tipoMovimiento = tipoMovimiento;
        this.cantidad = cantidad;
        this.stockAnterior = stockAnterior;
        this.stockNuevo = stockNuevo;
        this.motivo = motivo;
        this.fechaMovimiento = fechaMovimiento;
    }

    public int getIdProducto() { return idProducto; }
    public String getCodigoSku() { return codigoSku; }
    public String getNombreProducto() { return nombreProducto; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public int getCantidad() { return cantidad; }
    public int getStockAnterior() { return stockAnterior; }
    public int getStockNuevo() { return stockNuevo; }
    public String getMotivo() { return motivo; }
    public String getFechaMovimiento() { return fechaMovimiento; }

    @Override
    public String getResumen() { return tipoMovimiento + " (" + cantidad + ") - " + codigoSku; }
    @Override
    public boolean validarDatos() { return idProducto > 0 && cantidad > 0 && tipoMovimiento != null; }
}
