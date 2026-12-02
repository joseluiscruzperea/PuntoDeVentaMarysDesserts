package Principal.PuntoVentaMarysDesserts.Modelo;

import java.sql.Connection;
import java.util.Map;

public interface IReporteable {
    String getTituloReporte();
    String getArchivoJrxml();
    void mostrarVistaPrevia(Connection conexion, Map<String, Object> parametros) throws Exception;
    void exportarPdf(Connection conexion, Map<String, Object> parametros, String rutaSalida) throws Exception;
}
