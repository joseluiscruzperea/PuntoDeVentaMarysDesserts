package Principal.PuntoVentaMarysDesserts.Modelo;

import java.util.Objects;

/**
 * Representa un ingrediente dentro de la calculadora de costeo de recetas de Mary's Desserts.
 */
public class IngredienteReceta extends EntidadBase {
    private String nombreIngrediente;
    private double precioPaquete;
    private double gramosPaquete;
    private double gramosUsados;

    public IngredienteReceta(int id, String nombreIngrediente, double precioPaquete, double gramosPaquete, double gramosUsados) {
        super(id);
        this.nombreIngrediente = nombreIngrediente;
        this.precioPaquete = precioPaquete;
        this.gramosPaquete = gramosPaquete;
        this.gramosUsados = gramosUsados;
    }

    public String getNombreIngrediente() { return nombreIngrediente; }
    public double getPrecioPaquete() { return precioPaquete; }
    public double getGramosPaquete() { return gramosPaquete; }
    public double getGramosUsados() { return gramosUsados; }

    public double getCostoUsado() {
        if (gramosPaquete <= 0) return 0;
        return (precioPaquete / gramosPaquete) * gramosUsados;
    }

    public String getPrecioPaqueteFormateado() { return String.format("$%.2f", precioPaquete); }
    public String getGramosPaqueteFormateado() { return String.format("%.0f g", gramosPaquete); }
    public String getGramosUsadosFormateado() { return String.format("%.0f g", gramosUsados); }
    public String getCostoUsadoFormateado() { return String.format("$%.2f", getCostoUsado()); }

    @Override
    public String getResumen() {
        return nombreIngrediente + " (" + getGramosUsadosFormateado() + " = " + getCostoUsadoFormateado() + ")";
    }

    @Override
    public boolean validarDatos() {
        return nombreIngrediente != null && !nombreIngrediente.trim().isEmpty()
                && precioPaquete > 0 && gramosPaquete > 0 && gramosUsados > 0;
    }

    @Override
    public int hashCode() { return Objects.hash(nombreIngrediente.toLowerCase()); }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        IngredienteReceta other = (IngredienteReceta) obj;
        return nombreIngrediente != null && nombreIngrediente.equalsIgnoreCase(other.nombreIngrediente);
    }
}
