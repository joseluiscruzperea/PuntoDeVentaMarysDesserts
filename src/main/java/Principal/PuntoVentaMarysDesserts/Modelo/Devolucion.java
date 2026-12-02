package Principal.PuntoVentaMarysDesserts.Modelo;

public class Devolucion extends EntidadBase {
    private String folioComprobante;
    private int idPedido;
    private String folioPedido;
    private String fechaDevolucion;
    private String tipoDevolucion;
    private String motivo;
    private double montoReembolsado;

    public Devolucion(int id, String folioComprobante, int idPedido, String folioPedido,
                      String fechaDevolucion, String tipoDevolucion, String motivo, double montoReembolsado) {
        super(id);
        this.folioComprobante = folioComprobante;
        this.idPedido = idPedido;
        this.folioPedido = folioPedido;
        this.fechaDevolucion = fechaDevolucion;
        this.tipoDevolucion = tipoDevolucion;
        this.motivo = motivo;
        this.montoReembolsado = montoReembolsado;
    }

    public String getFolioComprobante() { return folioComprobante; }
    public int getIdPedido() { return idPedido; }
    public String getFolioPedido() { return folioPedido; }
    public String getFechaDevolucion() { return fechaDevolucion; }
    public String getTipoDevolucion() { return tipoDevolucion; }
    public String getMotivo() { return motivo; }
    public double getMontoReembolsado() { return montoReembolsado; }
    public String getMontoFormateado() { return String.format("$%.2f", montoReembolsado); }

    @Override
    public String getResumen() { return folioComprobante + " (" + tipoDevolucion + ") - " + getMontoFormateado(); }
    @Override
    public boolean validarDatos() { return idPedido > 0 && montoReembolsado >= 0; }
}
