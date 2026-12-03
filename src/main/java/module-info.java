module Principal.PuntoVentaMarysDesserts {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires java.net.http;
    requires jasperreports;

    exports Principal.PuntoVentaMarysDesserts;
    opens Principal.PuntoVentaMarysDesserts to javafx.fxml;
    opens Principal.PuntoVentaMarysDesserts.Controlador to javafx.fxml;
    opens Principal.PuntoVentaMarysDesserts.Modelo to javafx.base;
    opens Principal.PuntoVentaMarysDesserts.Librerias to javafx.base;
}