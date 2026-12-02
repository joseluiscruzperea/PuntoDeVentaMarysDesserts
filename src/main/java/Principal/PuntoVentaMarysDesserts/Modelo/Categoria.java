package Principal.PuntoVentaMarysDesserts.Modelo;

public class Categoria extends EntidadBase {
    private String nombreCategoria;
    private String descripcion;

    public Categoria(int id, String nombreCategoria, String descripcion) {
        super(id);
        this.nombreCategoria = nombreCategoria;
        this.descripcion = descripcion;
    }

    public String getNombreCategoria() { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    @Override
    public String getResumen() { return "Categoría #" + id + ": " + nombreCategoria; }
    @Override
    public boolean validarDatos() { return nombreCategoria != null && !nombreCategoria.trim().isEmpty(); }
    @Override
    public String toString() { return nombreCategoria; }
}
