package Principal.PuntoVentaMarysDesserts.Modelo;

public class Proveedor extends EntidadBase {
    private String nombreEmpresa;
    private String nombreContacto;
    private String telefono;
    private String correo;
    private String ciudad;

    public Proveedor(int id, String nombreEmpresa, String nombreContacto, String telefono, String correo, String ciudad) {
        super(id);
        this.nombreEmpresa = nombreEmpresa;
        this.nombreContacto = nombreContacto;
        this.telefono = telefono;
        this.correo = correo;
        this.ciudad = ciudad;
    }

    public String getNombreEmpresa() { return nombreEmpresa; }
    public String getNombreContacto() { return nombreContacto; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public String getCiudad() { return ciudad; }

    @Override
    public String getResumen() { return nombreEmpresa + " (" + ciudad + ")"; }
    @Override
    public boolean validarDatos() { return nombreEmpresa != null && !nombreEmpresa.trim().isEmpty(); }
    @Override
    public String toString() { return nombreEmpresa; }
}
