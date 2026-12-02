package Principal.PuntoVentaMarysDesserts.Modelo;

public class Cliente extends EntidadBase {
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;
    private String ciudad;
    private String fechaRegistro;

    public Cliente(int id, String nombre, String apellido, String correo, String telefono, String ciudad, String fechaRegistro) {
        super(id);
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.telefono = telefono;
        this.ciudad = ciudad;
        this.fechaRegistro = fechaRegistro;
    }

    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getNombreCompleto() { return nombre + " " + apellido; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getCiudad() { return ciudad; }
    public String getFechaRegistro() { return fechaRegistro; }

    @Override
    public String getResumen() { return getNombreCompleto(); }
    @Override
    public boolean validarDatos() { return nombre != null && !nombre.trim().isEmpty(); }
    @Override
    public String toString() { return getNombreCompleto(); }
}
