package Principal.PuntoVentaMarysDesserts;

import java.io.File;
import java.util.ArrayList;

import Principal.PuntoVentaMarysDesserts.Controlador.Clogin;
import Principal.PuntoVentaMarysDesserts.Controlador.ControladorPrincipal;
import Principal.PuntoVentaMarysDesserts.Controlador.Cvista;
import Principal.PuntoVentaMarysDesserts.Librerias.ListCrud;
import Principal.PuntoVentaMarysDesserts.Modelo.BaseDatos;
import Principal.PuntoVentaMarysDesserts.Modelo.Categoria;
import Principal.PuntoVentaMarysDesserts.Modelo.Cliente;
import Principal.PuntoVentaMarysDesserts.Modelo.Conexion_Access;
import Principal.PuntoVentaMarysDesserts.Modelo.Proveedor;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class CMarysDesserts extends Application {

    private static final String USUARIO_VALIDO = "admin";
    private static final String PASSWORD_VALIDA = "1234";

    static ListCrud<Categoria> listaCategorias;
    static ListCrud<Proveedor> listaProveedores;
    static ListCrud<Cliente> listaClientes;

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("Vista/Login.fxml"));
        Parent loginRoot = loginLoader.load();
        Clogin loginVista = loginLoader.getController();

        File logo = new File("src/main/java/Principal/PuntoVentaMarysDesserts/Vista/logo_marys_desserts.png");
        if (logo.exists()) {
            loginVista.getImgLogoLogin().setImage(new Image(logo.toURI().toString()));
        }

        loginVista.getBtnIniciarSesion().setOnAction(e -> {
            String usuario = loginVista.getTxtUsuario().getText().trim();
            String password = loginVista.getTxtPassword().getText();

            if (USUARIO_VALIDO.equals(usuario) && PASSWORD_VALIDA.equals(password)) {
                try {
                    abrirVentanaPrincipal(stage);
                } catch (Exception ex) {
                    loginVista.getLblErrorLogin().setText("❌ Error al abrir el sistema: " + ex.getMessage());
                    ex.printStackTrace();
                }
            } else {
                loginVista.getLblErrorLogin().setText("❌ Usuario o contraseña incorrectos.");
                loginVista.getTxtPassword().clear();
                loginVista.getTxtPassword().requestFocus();
            }
        });

        stage.setTitle("Iniciar Sesión · Mary's Desserts");
        stage.setScene(new Scene(loginRoot));
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    private void abrirVentanaPrincipal(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Vista/Vista.fxml"));
        Parent root = loader.load();

        Cvista vista = loader.getController();
        new ControladorPrincipal(vista, listaCategorias, listaProveedores, listaClientes);

        stage.setTitle("Mary's Desserts (@marys.dssrts) · Punto de Venta Inteligente");
        stage.setResizable(true);
        stage.setScene(new Scene(root));
        stage.setMaximized(true);
        stage.show();
    }

    public static void cargadedatos() {
        Conexion_Access conexion = new Conexion_Access("", ControladorPrincipal.RUTA_BD, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());

        listaCategorias = new ListCrud<>();
        listaProveedores = new ListCrud<>();
        listaClientes = new ListCrud<>();

        ArrayList<String[]> datosCat = bd.consultar("categorias", "id_categoria, nombre_categoria, descripcion", "1=1 ORDER BY id_categoria");
        ArrayList<String[]> datosProv = bd.consultar("proveedores", "id_proveedor, nombre_empresa, nombre_contacto, telefono, correo, ciudad", "1=1 ORDER BY id_proveedor");
        ArrayList<String[]> datosCli = bd.consultar("clientes", "id_cliente, nombre, apellido, correo, telefono, ciudad, fecha_registro", "1=1 ORDER BY id_cliente");

        try {
            for (String[] d : datosCat) listaCategorias.agregar(new Categoria(Integer.parseInt(d[0]), d[1], d[2]));
            for (String[] d : datosProv) listaProveedores.agregar(new Proveedor(Integer.parseInt(d[0]), d[1], d[2], d[3], d[4], d[5]));
            for (String[] d : datosCli) listaClientes.agregar(new Cliente(Integer.parseInt(d[0]), d[1], d[2], d[3], d[4], d[5], d[6]));
        } catch (Exception e) {
            e.printStackTrace();
        }
        conexion.cerrarConexion();
    }

    public static void main(String[] args) {
        cargadedatos();
        launch(args);
    }
}
