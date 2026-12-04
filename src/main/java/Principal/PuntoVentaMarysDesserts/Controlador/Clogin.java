package Principal.PuntoVentaMarysDesserts.Controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;

/**
 * Controlador pasivo de la vista de Inicio de Sesión (Estándar MVC del profesor).
 */
public class Clogin {

    @FXML private ImageView imgLogoLogin;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblErrorLogin;
    @FXML private Button btnIniciarSesion;

    public ImageView getImgLogoLogin() { return imgLogoLogin; }
    public TextField getTxtUsuario() { return txtUsuario; }
    public PasswordField getTxtPassword() { return txtPassword; }
    public Label getLblErrorLogin() { return lblErrorLogin; }
    public Button getBtnIniciarSesion() { return btnIniciarSesion; }
}
