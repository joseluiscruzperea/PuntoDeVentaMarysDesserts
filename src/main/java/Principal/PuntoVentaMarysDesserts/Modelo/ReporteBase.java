package Principal.PuntoVentaMarysDesserts.Modelo;

import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public abstract class ReporteBase implements IReporteable {

    protected String tituloReporte;
    protected String archivoJrxml;
    protected String descripcion;

    public ReporteBase(String tituloReporte, String archivoJrxml, String descripcion) {
        this.tituloReporte = tituloReporte;
        this.archivoJrxml = archivoJrxml;
        this.descripcion = descripcion;
    }

    @Override
    public String getTituloReporte() { return tituloReporte; }
    @Override
    public String getArchivoJrxml() { return archivoJrxml; }
    public String getDescripcion() { return descripcion; }

    protected Map<String, Object> prepararParametrosComunes(Map<String, Object> parametrosUsuario) {
        Map<String, Object> params = new HashMap<>();
        if (parametrosUsuario != null) {
            params.putAll(parametrosUsuario);
        }
        params.putIfAbsent("TITULO_REPORTE", tituloReporte);
        params.putIfAbsent("NOMBRE_NEGOCIO", "Mary's Desserts (@marys.dssrts)");
        params.putIfAbsent("FECHA_GENERACION",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        File logo = new File("src/main/java/Principal/PuntoVentaMarysDesserts/Vista/logo_marys_desserts.png");
        params.putIfAbsent("RUTA_LOGO", logo.getAbsolutePath());
        return params;
    }

    protected JasperPrint compilarYLlenar(Connection conexion, Map<String, Object> parametrosUsuario) throws Exception {
        Map<String, Object> params = prepararParametrosComunes(parametrosUsuario);
        JasperReport jasperReport;
        File archivoLocal = new File("reportes/" + archivoJrxml);
        if (archivoLocal.exists()) {
            jasperReport = JasperCompileManager.compileReport(archivoLocal.getAbsolutePath());
        } else {
            try (InputStream is = getClass().getResourceAsStream("/reportes/" + archivoJrxml)) {
                if (is == null) {
                    throw new IllegalStateException("No se encontró la plantilla JRXML: " + archivoJrxml);
                }
                jasperReport = JasperCompileManager.compileReport(is);
            }
        }
        return JasperFillManager.fillReport(jasperReport, params, conexion);
    }

    @Override
    public void mostrarVistaPrevia(Connection conexion, Map<String, Object> parametros) throws Exception {
        JasperPrint jasperPrint = compilarYLlenar(conexion, parametros);
        JasperViewer.viewReport(jasperPrint, false);
    }

    @Override
    public void exportarPdf(Connection conexion, Map<String, Object> parametros, String rutaSalida) throws Exception {
        JasperPrint jasperPrint = compilarYLlenar(conexion, parametros);
        File destino = new File(rutaSalida);
        if (destino.getParentFile() != null && !destino.getParentFile().exists()) {
            destino.getParentFile().mkdirs();
        }
        JasperExportManager.exportReportToPdfFile(jasperPrint, destino.getAbsolutePath());
        System.out.println("✅ Reporte PDF exportado en: " + destino.getAbsolutePath());
    }

    @Override
    public String toString() { return tituloReporte; }
}
