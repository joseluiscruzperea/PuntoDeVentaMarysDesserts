package Principal.PuntoVentaMarysDesserts.Modelo;

public class Subcategoria extends EntidadBase {
    private int idCategoria;
    private String nombreSubcategoria;
    private String descripcion;

    public Subcategoria(int id, int idCategoria, String nombreSubcategoria, String descripcion) {
        super(id);
        this.idCategoria = idCategoria;
        this.nombreSubcategoria = nombreSubcategoria;
        this.descripcion = descripcion;
    }

    public int getIdCategoria() { return idCategoria; }
    public String getNombreSubcategoria() { return nombreSubcategoria; }
    public String getDescripcion() { return descripcion; }

    @Override
    public String getResumen() { return "Subcategoría #" + id + ": " + nombreSubcategoria; }
    @Override
    public boolean validarDatos() { return idCategoria > 0 && nombreSubcategoria != null && !nombreSubcategoria.trim().isEmpty(); }
    @Override
    public String toString() { return nombreSubcategoria; }
}
