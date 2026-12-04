package Principal.PuntoVentaMarysDesserts.Controlador;

import java.io.File;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import Principal.PuntoVentaMarysDesserts.Librerias.ListCrud;
import Principal.PuntoVentaMarysDesserts.Librerias.MotorInteligenciaReposteria;
import Principal.PuntoVentaMarysDesserts.Modelo.BaseDatos;
import Principal.PuntoVentaMarysDesserts.Modelo.Categoria;
import Principal.PuntoVentaMarysDesserts.Modelo.Cliente;
import Principal.PuntoVentaMarysDesserts.Modelo.Conexion_Access;
import Principal.PuntoVentaMarysDesserts.Modelo.IngredienteReceta;
import Principal.PuntoVentaMarysDesserts.Modelo.ItemCarrito;
import Principal.PuntoVentaMarysDesserts.Modelo.MovimientoInventario;
import Principal.PuntoVentaMarysDesserts.Modelo.Producto;
import Principal.PuntoVentaMarysDesserts.Modelo.Proveedor;
import Principal.PuntoVentaMarysDesserts.Modelo.ReporteBase;
import Principal.PuntoVentaMarysDesserts.Modelo.ReporteDevoluciones;
import Principal.PuntoVentaMarysDesserts.Modelo.ReporteEjecutivo;
import Principal.PuntoVentaMarysDesserts.Modelo.ReporteInventario;
import Principal.PuntoVentaMarysDesserts.Modelo.ReporteVentas;
import Principal.PuntoVentaMarysDesserts.Modelo.Subcategoria;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;

/**
 * Controlador principal activo (Estándar MVC del profesor).
 * Incluye navegación simplificada, costeo de recetas, calendario + gráfica mensual,
 * POS completo, inventario, devoluciones, JasperReports e IA de repostería.
 */
public class ControladorPrincipal {

    public static final String RUTA_BD = "MarysDesserts.accdb";
    private static final double TASA_IVA = 0.16;

    private final Cvista vista;
    private final MotorInteligenciaReposteria motorIA;

    private final ListCrud<Categoria> listaCategorias;
    private final ListCrud<Subcategoria> listaSubcategorias;
    private final ListCrud<Proveedor> listaProveedores;
    private final ListCrud<Cliente> listaClientes;
    private final ListCrud<Producto> listaProductos;
    private final ListCrud<Producto> listaTodosProductos;
    private final ListCrud<Producto> listaProductosPos;
    private final ListCrud<Producto> listaInventario;
    private final ListCrud<ItemCarrito> listaCarrito;
    private final ListCrud<IngredienteReceta> listaIngredientesReceta;
    private final ListCrud<MovimientoInventario> listaMovimientos;
    private final ListCrud<ReporteBase> listaReportes;

    private String ultimoFolioTicket = "MD-2026-0010";
    private int contadorIngredientes = 1;
    private final Map<String, double[]> catalogoIngredientesBasicos = new java.util.LinkedHashMap<>();

    public ControladorPrincipal(Cvista vista,
                                ListCrud<Categoria> listaCategorias,
                                ListCrud<Proveedor> listaProveedores,
                                ListCrud<Cliente> listaClientes) {
        this.vista = vista;
        this.motorIA = new MotorInteligenciaReposteria(RUTA_BD);
        this.listaCategorias = listaCategorias;
        this.listaProveedores = listaProveedores;
        this.listaClientes = listaClientes;

        this.listaSubcategorias = new ListCrud<>();
        this.listaProductos = new ListCrud<>();
        this.listaTodosProductos = new ListCrud<>();
        this.listaProductosPos = new ListCrud<>();
        this.listaInventario = new ListCrud<>();
        this.listaCarrito = new ListCrud<>();
        this.listaIngredientesReceta = new ListCrud<>();
        this.listaMovimientos = new ListCrud<>();
        this.listaReportes = new ListCrud<>();

        cargarCatalogoReportes();
        cargarLogoEncabezado();

        // 1. Carga inicial de datos en ComboBox y ListView
        this.vista.getCcategorias().setItems(this.listaCategorias.obtenerTodos());
        javafx.collections.ObservableList<Categoria> catsPos = FXCollections.observableArrayList();
        catsPos.add(new Categoria(0, "Todas las categorías", "Mostrar todo el catálogo"));
        catsPos.addAll(this.listaCategorias.obtenerTodos());
        this.vista.getCposCategorias().setItems(catsPos);
        this.vista.getCposCategorias().getSelectionModel().selectFirst();
        this.vista.getCprodProveedor().setItems(this.listaProveedores.obtenerTodos());
        this.vista.getCposClientes().setItems(this.listaClientes.obtenerTodos());
        this.vista.getLsubcategorias().setItems(this.listaSubcategorias.obtenerTodos());
        this.vista.getLreportes().setItems(this.listaReportes.obtenerTodos());

        this.vista.getCposMetodoPago().setItems(FXCollections.observableArrayList("Efectivo", "Transferencia", "Tarjeta"));
        this.vista.getCprodPresentacion().setItems(FXCollections.observableArrayList("Individual", "Rebanada", "Paquete 3", "Caja 6 pzas", "Caja 12 pzas", "Entero"));
        this.vista.getCinvTipoMovimiento().setItems(FXCollections.observableArrayList("ENTRADA", "SALIDA", "AJUSTE"));
        this.vista.getCiaModeloOllama().setItems(FXCollections.observableArrayList("qwen2.5:3b", "llama3.2:3b", "deepseek-r1:1.5b"));
        inicializarCatalogoIngredientesBasicos();

        // 2. Configuración de Columnas
        configurarColumnasTablas();

        // 3. Enlace de listas con sus respectivas Tablas
        this.vista.getTposProductos().setItems(this.listaProductosPos.obtenerTodos());
        this.vista.getTcarrito().setItems(this.listaCarrito.obtenerTodos());
        this.vista.getTingredienteReceta().setItems(this.listaIngredientesReceta.obtenerTodos());
        this.vista.getTproductos().setItems(this.listaProductos.obtenerTodos());
        this.vista.getTinventario().setItems(this.listaInventario.obtenerTodos());
        this.vista.getTmovimientos().setItems(this.listaMovimientos.obtenerTodos());

        // 4. Configuración de Listeners (Navegación lateral, eventos y botones)
        configurarNavegacionSidebar();
        configurarListeners();

        // 5. Selección inicial por defecto al arrancar la aplicación
        if (this.listaCategorias.cantidad() > 0) this.vista.getCcategorias().getSelectionModel().selectFirst();
        if (this.listaClientes.cantidad() > 0) this.vista.getCposClientes().getSelectionModel().selectFirst();
        if (this.listaProveedores.cantidad() > 0) this.vista.getCprodProveedor().getSelectionModel().selectFirst();
        this.vista.getCposMetodoPago().getSelectionModel().selectFirst();
        this.vista.getCprodPresentacion().getSelectionModel().select("Individual");
        this.vista.getCinvTipoMovimiento().getSelectionModel().selectFirst();
        this.vista.getCiaModeloOllama().getSelectionModel().selectFirst();
        if (this.listaReportes.cantidad() > 0) this.vista.getLreportes().getSelectionModel().selectFirst();
        this.vista.getDpCalendarioVenta().setValue(LocalDate.now());

        cargarRecetaEjemploRoles();
        recargarTodosLosDatos();
        this.vista.getTxtIaSalida().setText("🤖 Asistente IA con Ollama listo (" + motorIA.getModeloOllama()
                + ").\nElige un botón rápido arriba o escribe tu pregunta abajo y presiona 'Enviar a Ollama'.");
    }

    private void configurarNavegacionSidebar() {
        Button[] botones = {
            vista.getBtnNavPos(), vista.getBtnNavRecetas(), vista.getBtnNavCalendario(),
            vista.getBtnNavProductos(), vista.getBtnNavInventario(),
            vista.getBtnNavReportes(), vista.getBtnNavIA()
        };
        Node[] paneles = {
            vista.getPanePos(), vista.getPaneRecetas(), vista.getPaneCalendario(),
            vista.getPaneProductos(), vista.getPaneInventario(),
            vista.getPaneReportes(), vista.getPaneIA()
        };

        for (int i = 0; i < botones.length; i++) {
            final int idx = i;
            botones[i].setOnAction(e -> {
                for (int j = 0; j < paneles.length; j++) {
                    paneles[j].setVisible(j == idx);
                    botones[j].getStyleClass().removeAll("nav-btn", "nav-btn-active");
                    botones[j].getStyleClass().add(j == idx ? "nav-btn-active" : "nav-btn");
                }
                if (idx == 2) {
                    actualizarCalendarioYGrafica();
                }
            });
        }
    }

    private void cargarLogoEncabezado() {
        File logo = new File("src/main/java/Principal/PuntoVentaMarysDesserts/Vista/logo_marys_desserts.png");
        if (logo.exists()) {
            vista.getImgLogo().setImage(new Image(logo.toURI().toString()));
        }
    }

    private void cargarCatalogoReportes() {
        for (ReporteInventario.Tipo t : ReporteInventario.Tipo.values()) listaReportes.agregar(new ReporteInventario(t));
        for (ReporteVentas.Tipo t : ReporteVentas.Tipo.values()) listaReportes.agregar(new ReporteVentas(t));
        for (ReporteDevoluciones.Tipo t : ReporteDevoluciones.Tipo.values()) listaReportes.agregar(new ReporteDevoluciones(t));
        for (ReporteEjecutivo.Tipo t : ReporteEjecutivo.Tipo.values()) listaReportes.agregar(new ReporteEjecutivo(t));
    }

    private void configurarColumnasTablas() {
        vista.getColPosSku().setCellValueFactory(new PropertyValueFactory<>("codigoSku"));
        vista.getColPosNombre().setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        vista.getColPosCategoria().setCellValueFactory(new PropertyValueFactory<>("nombreCategoria"));
        vista.getColPosPrecio().setCellValueFactory(new PropertyValueFactory<>("precioFormateado"));
        vista.getColPosStock().setCellValueFactory(new PropertyValueFactory<>("stock"));

        vista.getColCarSku().setCellValueFactory(new PropertyValueFactory<>("codigoSku"));
        vista.getColCarNombre().setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        vista.getColCarCant().setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        vista.getColCarPrecio().setCellValueFactory(new PropertyValueFactory<>("precioFormateado"));
        vista.getColCarSubtotal().setCellValueFactory(new PropertyValueFactory<>("subtotalFormateado"));

        vista.getColIngNombre().setCellValueFactory(new PropertyValueFactory<>("nombreIngrediente"));
        vista.getColIngPrecioPaq().setCellValueFactory(new PropertyValueFactory<>("precioPaqueteFormateado"));
        vista.getColIngGramosPaq().setCellValueFactory(new PropertyValueFactory<>("gramosPaqueteFormateado"));
        vista.getColIngGramosUso().setCellValueFactory(new PropertyValueFactory<>("gramosUsadosFormateado"));
        vista.getColIngCostoUso().setCellValueFactory(new PropertyValueFactory<>("costoUsadoFormateado"));

        vista.getColProdSku().setCellValueFactory(new PropertyValueFactory<>("codigoSku"));
        vista.getColProdNombre().setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        vista.getColProdPresentacion().setCellValueFactory(new PropertyValueFactory<>("presentacion"));
        vista.getColProdPrecio().setCellValueFactory(new PropertyValueFactory<>("precioFormateado"));
        vista.getColProdStock().setCellValueFactory(new PropertyValueFactory<>("stock"));
        vista.getColProdEstado().setCellValueFactory(new PropertyValueFactory<>("estadoStock"));

        vista.getColInvSku().setCellValueFactory(new PropertyValueFactory<>("codigoSku"));
        vista.getColInvNombre().setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        vista.getColInvStock().setCellValueFactory(new PropertyValueFactory<>("stock"));
        vista.getColInvMin().setCellValueFactory(new PropertyValueFactory<>("stockMinimo"));
        vista.getColInvEstado().setCellValueFactory(new PropertyValueFactory<>("estadoStock"));

        vista.getColMovFecha().setCellValueFactory(new PropertyValueFactory<>("fechaMovimiento"));
        vista.getColMovSku().setCellValueFactory(new PropertyValueFactory<>("codigoSku"));
        vista.getColMovTipo().setCellValueFactory(new PropertyValueFactory<>("tipoMovimiento"));
        vista.getColMovCant().setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        vista.getColMovAnt().setCellValueFactory(new PropertyValueFactory<>("stockAnterior"));
        vista.getColMovNuevo().setCellValueFactory(new PropertyValueFactory<>("stockNuevo"));
        vista.getColMovMotivo().setCellValueFactory(new PropertyValueFactory<>("motivo"));
    }

    private void configurarListeners() {
        // POS
        vista.getTxtPosBuscar().textProperty().addListener((obs, o, n) -> filtrarProductosPos());
        vista.getCposCategorias().getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> filtrarProductosPos());
        vista.getTposProductos().getSelectionModel().selectedItemProperty().addListener((obs, o, prod) -> {
            if (prod != null) {
                mostrarImagen(prod.getRutaImagen(), vista.getImgPosProducto());
                List<String> recs = motorIA.recomendarCompra(prod, listaProductos.obtenerTodos());
                vista.getLblPosRecomendacionIA().setText(String.join("\n", recs));
            }
        });
        vista.getBtnAgregarCarrito().setOnAction(e -> agregarProductoAlCarrito());
        vista.getBtnQuitarCarrito().setOnAction(e -> quitarItemCarrito());
        vista.getBtnVaciarCarrito().setOnAction(e -> {
            listaCarrito.obtenerTodos().clear();
            recalcularTotalesCarrito();
        });
        vista.getTxtPosDescuento().textProperty().addListener((obs, o, n) -> recalcularTotalesCarrito());
        vista.getBtnCobrarVenta().setOnAction(e -> cobrarYGenerarTicket());
        vista.getBtnImprimirUltimoTicket().setOnAction(e -> exportarTicketPdf(ultimoFolioTicket));

        // Costeo de Recetas
        vista.getBtnRecetaEjemplo().setOnAction(e -> cargarRecetaEjemploRoles());
        vista.getBtnAgregarIngrediente().setOnAction(e -> agregarIngredienteReceta());
        vista.getBtnQuitarIngrediente().setOnAction(e -> {
            IngredienteReceta sel = vista.getTingredienteReceta().getSelectionModel().getSelectedItem();
            if (sel != null) {
                listaIngredientesReceta.eliminar(sel);
                recalcularCosteoReceta();
            }
        });
        vista.getBtnLimpiarReceta().setOnAction(e -> {
            listaIngredientesReceta.obtenerTodos().clear();
            recalcularCosteoReceta();
        });
        vista.getCingredienteBasico().getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null && catalogoIngredientesBasicos.containsKey(sel)) {
                double[] d = catalogoIngredientesBasicos.get(sel);
                String nombreLimpio = sel.contains(" (") ? sel.substring(0, sel.indexOf(" (")) : sel;
                vista.getTxtIngNombre().setText(nombreLimpio);
                vista.getTxtIngPrecioPaq().setText(String.format(java.util.Locale.US, "%.2f", d[0]));
                vista.getTxtIngGramosPaq().setText(String.format(java.util.Locale.US, "%.0f", d[1]));
                vista.getTxtIngGramosUso().setText(String.format(java.util.Locale.US, "%.0f", d[2]));
                vista.getTxtIngGramosUso().requestFocus();
                vista.getTxtIngGramosUso().selectAll();
            }
        });
        vista.getTxtRecetaPorciones().textProperty().addListener((obs, o, n) -> recalcularCosteoReceta());
        vista.getTxtRecetaExtras().textProperty().addListener((obs, o, n) -> recalcularCosteoReceta());
        vista.getTxtRecetaMargen().textProperty().addListener((obs, o, n) -> recalcularCosteoReceta());

        // Calendario y Gráfica Mensual
        vista.getDpCalendarioVenta().valueProperty().addListener((obs, o, n) -> actualizarCalendarioYGrafica());
        vista.getBtnActualizarGrafica().setOnAction(e -> actualizarCalendarioYGrafica());

        // Productos
        vista.getCcategorias().getSelectionModel().selectedItemProperty().addListener((obs, o, cat) -> {
            if (cat != null) {
                cargarSubcategoriasPorCategoria(cat.getId());
                cargarProductos(cat.getId(), 0, vista.getTxtProdBuscar().getText(), vista.getChkSoloBajoStock().isSelected());
            }
        });
        vista.getLsubcategorias().getSelectionModel().selectedItemProperty().addListener((obs, o, sub) -> {
            if (sub != null) {
                cargarProductos(sub.getIdCategoria(), sub.getId(), vista.getTxtProdBuscar().getText(), vista.getChkSoloBajoStock().isSelected());
            }
        });
        vista.getTxtProdBuscar().textProperty().addListener((obs, o, n) ->
                cargarProductos(0, 0, n, vista.getChkSoloBajoStock().isSelected()));
        vista.getChkSoloBajoStock().selectedProperty().addListener((obs, o, n) ->
                cargarProductos(0, 0, vista.getTxtProdBuscar().getText(), n));
        vista.getBtnMostrarTodosProd().setOnAction(e -> {
            vista.getTxtProdBuscar().clear();
            vista.getChkSoloBajoStock().setSelected(false);
            cargarProductos(0, 0, "", false);
        });
        vista.getTproductos().getSelectionModel().selectedItemProperty().addListener((obs, o, prod) -> {
            if (prod != null) llenarFormularioProducto(prod);
        });
        vista.getBtnAgregarCategoria().setOnAction(e -> agregarCategoria());
        vista.getBtnAgregarSubcategoria().setOnAction(e -> agregarSubcategoria());
        vista.getBtnSeleccionarImagen().setOnAction(e -> seleccionarImagenProducto());
        vista.getBtnRegistrarProd().setOnAction(e -> registrarProducto());
        vista.getBtnModificarProd().setOnAction(e -> modificarProducto());
        vista.getBtnBajaLogicaProd().setOnAction(e -> bajaLogicaProducto());
        vista.getBtnLimpiarProd().setOnAction(e -> limpiarFormularioProducto());

        // Inventario
        vista.getBtnFiltrarAlertasInv().setOnAction(e -> cargarInventario(true));
        vista.getBtnVerTodoInv().setOnAction(e -> cargarInventario(false));
        vista.getBtnAplicarMovimiento().setOnAction(e -> aplicarMovimientoInventario());

        // Reportes
        vista.getLreportes().getSelectionModel().selectedItemProperty().addListener((obs, o, rep) -> {
            if (rep != null) {
                vista.getLblRepDescripcion().setText(rep.getTituloReporte() + " (" + rep.getArchivoJrxml() + "): " + rep.getDescripcion());
            }
        });
        vista.getBtnVistaPreviaReporte().setOnAction(e -> ejecutarReporte(false));
        vista.getBtnExportarPdfReporte().setOnAction(e -> ejecutarReporte(true));

        // IA con Ollama (ejecución en segundo plano para no congelar la interfaz JavaFX)
        vista.getCiaModeloOllama().getSelectionModel().selectedItemProperty().addListener((obs, o, mod) -> {
            if (mod != null) motorIA.setModeloOllama(mod);
        });
        vista.getBtnIaTendencias().setOnAction(e -> ejecutarConsultaOllamaAsync(
                () -> motorIA.generarTendenciasTemporada("Navidad y temporada de invierno")));
        vista.getBtnIaResumen().setOnAction(e -> ejecutarConsultaOllamaAsync(
                () -> motorIA.generarResumenEjecutivoAutomatico()));
        vista.getBtnIaReabastecimiento().setOnAction(e -> vista.getTxtIaSalida().setText(motorIA.generarPlanReabastecimiento()));
        vista.getBtnIaTopVentas().setOnAction(e -> ejecutarConsultaOllamaAsync(
                () -> motorIA.consultarOllamaConContexto("Analiza los top postres más vendidos de Mary's Desserts y sugiere cómo impulsar los que menos se venden.")));
        vista.getBtnIaPreguntar().setOnAction(e -> {
            String preg = vista.getTxtIaPregunta().getText();
            ejecutarConsultaOllamaAsync(() -> motorIA.consultarOllamaConContexto(preg));
        });
    }

    private void ejecutarConsultaOllamaAsync(java.util.function.Supplier<String> tarea) {
        vista.getLblIaEstadoOllama().setText("⏳ Pensando con Ollama (" + motorIA.getModeloOllama() + ")...");
        vista.getBtnIaPreguntar().setDisable(true);
        vista.getTxtIaSalida().setText("⏳ Consultando al modelo local " + motorIA.getModeloOllama() + " en Ollama...\nPor favor espera unos segundos.");
        Thread hilo = new Thread(() -> {
            String respuesta = tarea.get();
            Platform.runLater(() -> {
                vista.getTxtIaSalida().setText(respuesta);
                vista.getLblIaEstadoOllama().setText("🟢 Listo (" + motorIA.getModeloOllama() + ")");
                vista.getBtnIaPreguntar().setDisable(false);
            });
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    // ==================== COSTEO DE RECETAS ====================

    private void cargarRecetaEjemploRoles() {
        listaIngredientesReceta.obtenerTodos().clear();
        vista.getTxtRecetaNombre().setText("Roles de Canela Mary's (Lote 20 pzas)");
        vista.getTxtRecetaPorciones().setText("20");
        vista.getTxtRecetaExtras().setText("65.00");
        vista.getTxtRecetaMargen().setText("30");

        listaIngredientesReceta.agregar(new IngredienteReceta(contadorIngredientes++, "Harina de trigo", 32.00, 1000, 1000));
        listaIngredientesReceta.agregar(new IngredienteReceta(contadorIngredientes++, "Mantequilla sin sal", 195.00, 1000, 250));
        listaIngredientesReceta.agregar(new IngredienteReceta(contadorIngredientes++, "Queso crema", 160.00, 1000, 380));
        listaIngredientesReceta.agregar(new IngredienteReceta(contadorIngredientes++, "Azúcar mascabado y glass", 48.00, 1000, 450));
        listaIngredientesReceta.agregar(new IngredienteReceta(contadorIngredientes++, "Canela molida y levadura", 85.00, 200, 45));
        listaIngredientesReceta.agregar(new IngredienteReceta(contadorIngredientes++, "Leche y huevo", 55.00, 1000, 400));
        recalcularCosteoReceta();
    }

    private void agregarIngredienteReceta() {
        try {
            String nombre = vista.getTxtIngNombre().getText().trim();
            double precioPaq = Double.parseDouble(vista.getTxtIngPrecioPaq().getText().trim());
            double gramosPaq = Double.parseDouble(vista.getTxtIngGramosPaq().getText().trim());
            double gramosUso = Double.parseDouble(vista.getTxtIngGramosUso().getText().trim());
            if (nombre.isEmpty() || precioPaq <= 0 || gramosPaq <= 0 || gramosUso <= 0) {
                throw new IllegalArgumentException();
            }
            listaIngredientesReceta.agregar(new IngredienteReceta(contadorIngredientes++, nombre, precioPaq, gramosPaq, gramosUso));
            vista.getTxtIngNombre().clear();
            vista.getTxtIngPrecioPaq().clear();
            vista.getTxtIngGramosPaq().clear();
            vista.getTxtIngGramosUso().clear();
            recalcularCosteoReceta();
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Ingrediente inválido", "Verifica nombre, precio y gramos mayores a 0.");
        }
    }

    private void inicializarCatalogoIngredientesBasicos() {
        catalogoIngredientesBasicos.clear();
        catalogoIngredientesBasicos.put("Harina de Trigo (1,000 g — $28.00)", new double[]{28.0, 1000.0, 500.0});
        catalogoIngredientesBasicos.put("Azúcar Estándar / Refinada (1,000 g — $34.00)", new double[]{34.0, 1000.0, 250.0});
        catalogoIngredientesBasicos.put("Azúcar Glass (500 g — $36.00)", new double[]{36.0, 500.0, 150.0});
        catalogoIngredientesBasicos.put("Azúcar Mascabado (500 g — $42.00)", new double[]{42.0, 500.0, 150.0});
        catalogoIngredientesBasicos.put("Mantequilla sin Sal (1,000 g — $185.00)", new double[]{185.0, 1000.0, 200.0});
        catalogoIngredientesBasicos.put("Huevo (18 pzas / 900 g — $58.00)", new double[]{58.0, 900.0, 150.0});
        catalogoIngredientesBasicos.put("Leche Entera (1,000 ml — $29.00)", new double[]{29.0, 1000.0, 250.0});
        catalogoIngredientesBasicos.put("Queso Crema Philadelphia (190 g — $46.00)", new double[]{46.0, 190.0, 190.0});
        catalogoIngredientesBasicos.put("Crema para Batir Lyncott (1,000 ml — $98.00)", new double[]{98.0, 1000.0, 250.0});
        catalogoIngredientesBasicos.put("Leche Condensada La Lechera (387 g — $32.00)", new double[]{32.0, 387.0, 200.0});
        catalogoIngredientesBasicos.put("Leche Evaporada Carnation (360 g — $24.00)", new double[]{24.0, 360.0, 180.0});
        catalogoIngredientesBasicos.put("Chispas de Chocolate Semiamargo (500 g — $110.00)", new double[]{110.0, 500.0, 150.0});
        catalogoIngredientesBasicos.put("Cocoa en Polvo sin Azúcar (250 g — $68.00)", new double[]{68.0, 250.0, 60.0});
        catalogoIngredientesBasicos.put("Nutella / Crema de Avellana (350 g — $98.00)", new double[]{98.0, 350.0, 100.0});
        catalogoIngredientesBasicos.put("Cajeta Quemada (370 g — $58.00)", new double[]{58.0, 370.0, 100.0});
        catalogoIngredientesBasicos.put("Mermelada de Zarzamora / Fresa (270 g — $42.00)", new double[]{42.0, 270.0, 100.0});
        catalogoIngredientesBasicos.put("Nuez Picada (250 g — $95.00)", new double[]{95.0, 250.0, 80.0});
        catalogoIngredientesBasicos.put("Canela Molida (100 g — $40.00)", new double[]{40.0, 100.0, 25.0});
        catalogoIngredientesBasicos.put("Esencia de Vainilla (250 ml — $48.00)", new double[]{48.0, 250.0, 15.0});
        catalogoIngredientesBasicos.put("Polvo para Hornear Royal (250 g — $32.00)", new double[]{32.0, 250.0, 15.0});
        catalogoIngredientesBasicos.put("Levadura Seca (100 g — $45.00)", new double[]{45.0, 100.0, 15.0});
        catalogoIngredientesBasicos.put("Galleta Oreo / María para Base (170 g — $28.00)", new double[]{28.0, 170.0, 170.0});
        catalogoIngredientesBasicos.put("Crema Biscoff / Lotus (400 g — $125.00)", new double[]{125.0, 400.0, 80.0});
        catalogoIngredientesBasicos.put("Fresas / Frutos Rojos Frescos (450 g — $75.00)", new double[]{75.0, 450.0, 150.0});
        vista.getCingredienteBasico().setItems(FXCollections.observableArrayList(catalogoIngredientesBasicos.keySet()));
    }

    private void recalcularCosteoReceta() {
        double costoIng = 0;
        for (IngredienteReceta ing : listaIngredientesReceta.obtenerTodos()) {
            costoIng += ing.getCostoUsado();
        }
        double extras = 0;
        int porciones = 1;
        double margenPct = 30;
        try { extras = Math.max(0, Double.parseDouble(vista.getTxtRecetaExtras().getText().trim())); } catch (Exception ignored) {}
        try { porciones = Math.max(1, Integer.parseInt(vista.getTxtRecetaPorciones().getText().trim())); } catch (Exception ignored) {}
        try { margenPct = Math.max(0, Double.parseDouble(vista.getTxtRecetaMargen().getText().trim())); } catch (Exception ignored) {}

        double costoTotal = costoIng + extras;
        double costoPorcion = costoTotal / porciones;
        double precioSugerido = costoPorcion * (1.0 + (margenPct / 100.0));
        double gananciaLote = (precioSugerido * porciones) - costoTotal;

        vista.getLblRecCostoIngredientes().setText(String.format("$%,.2f", costoIng));
        vista.getLblRecCostoTotal().setText(String.format("$%,.2f", costoTotal));
        vista.getLblRecCostoPorcion().setText(String.format("$%,.2f", costoPorcion));
        vista.getLblRecPrecioSugerido().setText(String.format("$%,.2f", precioSugerido));
        vista.getLblRecGananciaLote().setText(String.format("Ganancia neta estimada por lote (%d pzas): $%,.2f MXN", porciones, gananciaLote));
    }

    // ==================== CALENDARIO Y GRÁFICA MENSUAL ====================

    private void actualizarCalendarioYGrafica() {
        LocalDate fecha = vista.getDpCalendarioVenta().getValue();
        if (fecha == null) fecha = LocalDate.now();

        String diaStr = fecha.toString();
        LocalDate inicioSem = fecha.with(DayOfWeek.MONDAY);
        LocalDate finSem = inicioSem.plusDays(6);
        String mesPrefijo = diaStr.substring(0, 7);

        Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());

        ArrayList<String[]> rDia = bd.consultarSQL(
                "SELECT COUNT(id_pedido), COALESCE(SUM(total), 0) FROM pedidos WHERE estado <> 'Cancelado' AND fecha_pedido = '" + diaStr + "'");
        ArrayList<String[]> rSem = bd.consultarSQL(
                "SELECT COUNT(id_pedido), COALESCE(SUM(total), 0) FROM pedidos WHERE estado <> 'Cancelado' AND fecha_pedido >= '" + inicioSem + "' AND fecha_pedido <= '" + finSem + "'");
        ArrayList<String[]> rMes = bd.consultarSQL(
                "SELECT COUNT(id_pedido), COALESCE(SUM(total), 0) FROM pedidos WHERE estado <> 'Cancelado' AND LEFT(fecha_pedido, 7) = '" + mesPrefijo + "'");
        ArrayList<String[]> rGraf = bd.consultarSQL(
                "SELECT LEFT(fecha_pedido, 7) AS mes, COALESCE(SUM(total), 0) AS ingresos FROM pedidos WHERE estado <> 'Cancelado' GROUP BY LEFT(fecha_pedido, 7) ORDER BY mes ASC");
        conexion.cerrarConexion();

        vista.getLblCalPedidosDia().setText((rDia.isEmpty() ? "0" : rDia.get(0)[0]) + " pedidos el " + diaStr);
        vista.getLblCalVentasDia().setText(String.format("$%,.2f", rDia.isEmpty() ? 0 : Double.parseDouble(rDia.get(0)[1])));

        vista.getLblCalPedidosSemana().setText((rSem.isEmpty() ? "0" : rSem.get(0)[0]) + " pedidos (" + inicioSem + " a " + finSem + ")");
        vista.getLblCalVentasSemana().setText(String.format("$%,.2f", rSem.isEmpty() ? 0 : Double.parseDouble(rSem.get(0)[1])));

        vista.getLblCalPedidosMes().setText((rMes.isEmpty() ? "0" : rMes.get(0)[0]) + " pedidos en " + mesPrefijo);
        vista.getLblCalVentasMes().setText(String.format("$%,.2f", rMes.isEmpty() ? 0 : Double.parseDouble(rMes.get(0)[1])));

        vista.getGraficaMensual().getData().clear();
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Ingresos Mensuales (MXN)");
        for (String[] fila : rGraf) {
            serie.getData().add(new XYChart.Data<>(fila[0], Double.parseDouble(fila[1])));
        }
        vista.getGraficaMensual().getData().add(serie);
    }

    // ==================== CARGAS DE BASE DE DATOS ====================

    private void recargarTodosLosDatos() {
        cargarProductos(0, 0, "", false);
        cargarInventario(false);
        cargarMovimientos();
        actualizarKpisEncabezado();
        actualizarCalendarioYGrafica();
    }

    private void cargarSubcategoriasPorCategoria(int idCategoria) {
        listaSubcategorias.obtenerTodos().clear();
        Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        for (String[] f : bd.consultar("subcategorias", "id_subcategoria, id_categoria, nombre_subcategoria, descripcion",
                "id_categoria = " + idCategoria + " ORDER BY nombre_subcategoria")) {
            listaSubcategorias.agregar(new Subcategoria(Integer.parseInt(f[0]), Integer.parseInt(f[1]), f[2], f[3]));
        }
        conexion.cerrarConexion();
    }

    private void cargarProductos(int idCat, int idSub, String busqueda, boolean soloBajoStock) {
        listaProductos.obtenerTodos().clear();
        Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        StringBuilder sql = new StringBuilder(
                "SELECT p.id_producto, p.codigo_sku, p.nombre_producto, p.presentacion, p.precio_unitario, p.stock, p.stock_minimo, "
                + "p.id_categoria, p.id_subcategoria, p.id_proveedor, c.nombre_categoria, s.nombre_subcategoria, "
                + "p.ruta_imagen, p.activo, p.descripcion "
                + "FROM productos p INNER JOIN categorias c ON p.id_categoria = c.id_categoria "
                + "INNER JOIN subcategorias s ON p.id_subcategoria = s.id_subcategoria WHERE p.activo = 1");
        if (idCat > 0) sql.append(" AND p.id_categoria = ").append(idCat);
        if (idSub > 0) sql.append(" AND p.id_subcategoria = ").append(idSub);
        if (soloBajoStock) sql.append(" AND p.stock <= p.stock_minimo");
        if (busqueda != null && !busqueda.trim().isEmpty()) {
            String q = busqueda.trim().replace("'", "''");
            sql.append(" AND (UPPER(p.nombre_producto) LIKE UPPER('%").append(q)
               .append("%') OR UPPER(p.codigo_sku) LIKE UPPER('%").append(q).append("%'))");
        }
        sql.append(" ORDER BY p.id_producto ASC");
        for (String[] f : bd.consultarSQL(sql.toString())) listaProductos.agregar(mapearProducto(f));
        conexion.cerrarConexion();
        if (idCat == 0 && idSub == 0 && !soloBajoStock && (busqueda == null || busqueda.trim().isEmpty())) {
            listaTodosProductos.obtenerTodos().clear();
            listaTodosProductos.obtenerTodos().addAll(listaProductos.obtenerTodos());
            filtrarProductosPos();
        }
    }

    private void filtrarProductosPos() {
        listaProductosPos.obtenerTodos().clear();
        String texto = vista.getTxtPosBuscar().getText() == null ? "" : vista.getTxtPosBuscar().getText().trim().toLowerCase();
        Categoria cat = vista.getCposCategorias().getSelectionModel().getSelectedItem();
        for (Producto p : listaTodosProductos.obtenerTodos()) {
            boolean okTxt = texto.isEmpty() || p.getNombreProducto().toLowerCase().contains(texto) || p.getCodigoSku().toLowerCase().contains(texto);
            boolean okCat = (cat == null) || (cat.getId() == 0) || (p.getIdCategoria() == cat.getId());
            if (okTxt && okCat && p.getStock() > 0) listaProductosPos.agregar(p);
        }
    }

    private void cargarInventario(boolean soloAlertas) {
        listaInventario.obtenerTodos().clear();
        Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        String sql = "SELECT p.id_producto, p.codigo_sku, p.nombre_producto, p.presentacion, p.precio_unitario, p.stock, p.stock_minimo, "
                + "p.id_categoria, p.id_subcategoria, p.id_proveedor, c.nombre_categoria, s.nombre_subcategoria, "
                + "p.ruta_imagen, p.activo, p.descripcion "
                + "FROM productos p INNER JOIN categorias c ON p.id_categoria = c.id_categoria "
                + "INNER JOIN subcategorias s ON p.id_subcategoria = s.id_subcategoria WHERE p.activo = 1"
                + (soloAlertas ? " AND p.stock <= p.stock_minimo" : "") + " ORDER BY p.stock ASC";
        for (String[] f : bd.consultarSQL(sql)) listaInventario.agregar(mapearProducto(f));
        conexion.cerrarConexion();
    }

    private void cargarMovimientos() {
        listaMovimientos.obtenerTodos().clear();
        Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        String sql = "SELECT m.id_movimiento, m.id_producto, p.codigo_sku, p.nombre_producto, m.tipo_movimiento, "
                + "m.cantidad, m.stock_anterior, m.stock_nuevo, m.motivo, m.fecha_movimiento "
                + "FROM movimientos_inventario m INNER JOIN productos p ON m.id_producto = p.id_producto ORDER BY m.id_movimiento DESC";
        for (String[] f : bd.consultarSQL(sql)) {
            listaMovimientos.agregar(new MovimientoInventario(
                    Integer.parseInt(f[0]), Integer.parseInt(f[1]), f[2], f[3], f[4],
                    Integer.parseInt(f[5]), Integer.parseInt(f[6]), Integer.parseInt(f[7]), f[8], f[9]));
        }
        conexion.cerrarConexion();
    }

    private void actualizarKpisEncabezado() {
        Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        ArrayList<String[]> totProd = bd.consultarSQL("SELECT COUNT(id_producto) FROM productos WHERE activo = 1");
        ArrayList<String[]> lowStock = bd.consultarSQL("SELECT COUNT(id_producto) FROM productos WHERE activo = 1 AND stock <= stock_minimo");
        String hoy = LocalDate.now().toString();
        ArrayList<String[]> ventasHoy = bd.consultarSQL(
                "SELECT COALESCE(SUM(total), 0) FROM pedidos WHERE estado <> 'Cancelado' AND fecha_pedido = '" + hoy + "'");
        conexion.cerrarConexion();

        vista.getLblKpiProductos().setText("Catálogo: " + (totProd.isEmpty() ? "0" : totProd.get(0)[0]) + " postres");
        vista.getLblKpiBajoStock().setText("⚠️ Bajo Stock: " + (lowStock.isEmpty() ? "0" : lowStock.get(0)[0]));
        double montoHoy = ventasHoy.isEmpty() ? 0 : Double.parseDouble(ventasHoy.get(0)[0]);
        vista.getLblKpiVentasHoy().setText(String.format("Ventas Hoy: $%,.2f", montoHoy));
    }

    // ==================== POS ====================

    private void agregarProductoAlCarrito() {
        Producto prod = vista.getTposProductos().getSelectionModel().getSelectedItem();
        if (prod == null) { mostrarAlerta(Alert.AlertType.WARNING, "POS", "Seleccione un postre."); return; }
        int cant;
        try {
            cant = Integer.parseInt(vista.getTxtPosCantidad().getText().trim());
            if (cant <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida", "Ingrese una cantidad mayor a 0.");
            return;
        }
        ItemCarrito existente = listaCarrito.buscar(new ItemCarrito(prod, 1));
        int nuevaCant = (existente != null ? existente.getCantidad() : 0) + cant;
        if (nuevaCant > prod.getStock()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente", "Solo hay " + prod.getStock() + " unidades disponibles.");
            return;
        }
        if (existente != null) {
            existente.setCantidad(nuevaCant);
            vista.getTcarrito().refresh();
        } else {
            listaCarrito.agregar(new ItemCarrito(prod, cant));
        }
        recalcularTotalesCarrito();
    }

    private void quitarItemCarrito() {
        ItemCarrito sel = vista.getTcarrito().getSelectionModel().getSelectedItem();
        if (sel != null) { listaCarrito.eliminar(sel); recalcularTotalesCarrito(); }
    }

    private void recalcularTotalesCarrito() {
        double subtotal = 0;
        for (ItemCarrito item : listaCarrito.obtenerTodos()) subtotal += item.getSubtotal();
        double descPct = 0;
        try { descPct = Math.max(0, Math.min(50, Double.parseDouble(vista.getTxtPosDescuento().getText().trim()))); } catch (Exception ignored) {}
        double descuento = subtotal * (descPct / 100.0);
        double impuesto = (subtotal - descuento) * TASA_IVA;
        double total = (subtotal - descuento) + impuesto;

        vista.getLblPosSubtotal().setText(String.format("$%,.2f", subtotal));
        vista.getLblPosDescuento().setText(String.format("-$%,.2f", descuento));
        vista.getLblPosImpuesto().setText(String.format("$%,.2f", impuesto));
        vista.getLblPosTotal().setText(String.format("$%,.2f", total));
    }

    private void cobrarYGenerarTicket() {
        if (listaCarrito.cantidad() == 0) { mostrarAlerta(Alert.AlertType.WARNING, "Carrito vacío", "Agrega al menos un postre."); return; }
        Cliente cli = vista.getCposClientes().getSelectionModel().getSelectedItem();
        if (cli == null) return;

        double subtotal = 0;
        for (ItemCarrito item : listaCarrito.obtenerTodos()) subtotal += item.getSubtotal();
        double descPct = 0;
        try { descPct = Math.max(0, Math.min(50, Double.parseDouble(vista.getTxtPosDescuento().getText().trim()))); } catch (Exception ignored) {}
        double descuento = subtotal * (descPct / 100.0);
        double impuesto = (subtotal - descuento) * TASA_IVA;
        double total = (subtotal - descuento) + impuesto;

        String hoy = LocalDate.now().toString();
        String ahora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String folio = "MD-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String metodo = vista.getCposMetodoPago().getSelectionModel().getSelectedItem();
        String notas = vista.getTxtPosNotas().getText();

        Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        int idPedido = bd.insertarYRetornarId("pedidos",
                "folio_ticket, id_cliente, fecha_pedido, fecha_entrega, estado, metodo_pago, notas_pedido, subtotal, descuento, impuesto, total",
                new Object[]{folio, cli.getId(), hoy, hoy, "Entregado", metodo, notas, subtotal, descuento, impuesto, total});

        if (idPedido > 0) {
            for (ItemCarrito item : listaCarrito.obtenerTodos()) {
                bd.insertarYRetornarId("detalle_pedido", "id_pedido, id_producto, cantidad, precio_venta",
                        new Object[]{idPedido, item.getProducto().getId(), item.getCantidad(), item.getPrecioUnitario()});
                int stockAnt = item.getProducto().getStock();
                int stockNuevo = Math.max(0, stockAnt - item.getCantidad());
                bd.ejecutarUpdate("UPDATE productos SET stock = ? WHERE id_producto = ?", stockNuevo, item.getProducto().getId());
                bd.insertarYRetornarId("movimientos_inventario",
                        "id_producto, tipo_movimiento, cantidad, stock_anterior, stock_nuevo, motivo, fecha_movimiento",
                        new Object[]{item.getProducto().getId(), "SALIDA", item.getCantidad(), stockAnt, stockNuevo, "Venta POS " + folio, ahora});
            }
        }
        conexion.cerrarConexion();

        ultimoFolioTicket = folio;
        listaCarrito.obtenerTodos().clear();
        vista.getTxtPosNotas().clear();
        recalcularTotalesCarrito();
        recargarTodosLosDatos();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Venta Registrada · Mary's Desserts",
                "Ticket generado:\nFolio: " + folio + "\nTotal cobrado: " + String.format("$%,.2f MXN", total));
    }

    private void exportarTicketPdf(String folio) {
        try {
            Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
            ReporteVentas rep = new ReporteVentas(ReporteVentas.Tipo.TICKET);
            Map<String, Object> params = new HashMap<>();
            params.put("FOLIO_TICKET", folio);
            rep.exportarPdf(conexion.getConexion(), params, "reportes_pdf/Ticket_" + folio + ".pdf");
            rep.mostrarVistaPrevia(conexion.getConexion(), params);
            conexion.cerrarConexion();
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error Ticket", ex.getMessage());
        }
    }

    // ==================== CRUD PRODUCTOS ====================

    private void llenarFormularioProducto(Producto p) {
        vista.getTxtProdSku().setText(p.getCodigoSku());
        vista.getTxtProdNombre().setText(p.getNombreProducto());
        vista.getCprodPresentacion().setValue(p.getPresentacion());
        vista.getTxtProdPrecio().setText(String.valueOf(p.getPrecioUnitario()));
        vista.getTxtProdStock().setText(String.valueOf(p.getStock()));
        vista.getTxtProdStockMin().setText(String.valueOf(p.getStockMinimo()));
        vista.getTxtProdImagen().setText(p.getRutaImagen());
        vista.getTxtProdDescripcion().setText(p.getDescripcion());
        mostrarImagen(p.getRutaImagen(), vista.getImgProdVista());
    }

    private void limpiarFormularioProducto() {
        vista.getTxtProdSku().clear();
        vista.getTxtProdNombre().clear();
        vista.getTxtProdPrecio().clear();
        vista.getTxtProdStock().clear();
        vista.getTxtProdStockMin().setText("6");
        vista.getTxtProdImagen().clear();
        vista.getTxtProdDescripcion().clear();
        vista.getImgProdVista().setImage(null);
    }

    private void seleccionarImagenProducto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleccionar Imagen del Postre");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(vista.getTproductos().getScene().getWindow());
        if (f != null) {
            vista.getTxtProdImagen().setText(f.getAbsolutePath());
            mostrarImagen(f.getAbsolutePath(), vista.getImgProdVista());
        }
    }

    private void agregarCategoria() {
        String nombre = vista.getTxtNuevaCategoria().getText().trim();
        if (nombre.isEmpty()) return;
        Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        int id = bd.insertarYRetornarId("categorias", "nombre_categoria, descripcion",
                new Object[]{nombre, "Categoría de Mary's Desserts"});
        conexion.cerrarConexion();
        if (id > 0) {
            listaCategorias.agregar(new Categoria(id, nombre, "Categoría de Mary's Desserts"));
            vista.getTxtNuevaCategoria().clear();
        }
    }

    private void agregarSubcategoria() {
        Categoria cat = vista.getCcategorias().getSelectionModel().getSelectedItem();
        String nombre = vista.getTxtNuevaSubcategoria().getText().trim();
        if (cat == null || nombre.isEmpty()) return;
        Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        int id = bd.insertarYRetornarId("subcategorias", "id_categoria, nombre_subcategoria, descripcion",
                new Object[]{cat.getId(), nombre, "Subcategoría de " + cat.getNombreCategoria()});
        conexion.cerrarConexion();
        if (id > 0) {
            listaSubcategorias.agregar(new Subcategoria(id, cat.getId(), nombre, "Subcategoría de " + cat.getNombreCategoria()));
            vista.getTxtNuevaSubcategoria().clear();
        }
    }

    private void registrarProducto() {
        try {
            String sku = vista.getTxtProdSku().getText().trim();
            String nombre = vista.getTxtProdNombre().getText().trim();
            String pres = vista.getCprodPresentacion().getValue();
            double precio = Double.parseDouble(vista.getTxtProdPrecio().getText().trim());
            int stock = Integer.parseInt(vista.getTxtProdStock().getText().trim());
            int stockMin = Integer.parseInt(vista.getTxtProdStockMin().getText().trim());
            Categoria cat = vista.getCcategorias().getSelectionModel().getSelectedItem();
            Subcategoria sub = vista.getLsubcategorias().getSelectionModel().getSelectedItem();
            Proveedor prov = vista.getCprodProveedor().getSelectionModel().getSelectedItem();
            String img = vista.getTxtProdImagen().getText().trim().isEmpty() ? "imagenes/ROL-001.png" : vista.getTxtProdImagen().getText().trim();
            String desc = vista.getTxtProdDescripcion().getText().trim();
            if (sku.isEmpty() || nombre.isEmpty() || cat == null || prov == null) return;
            int idSub = sub != null ? sub.getId() : (listaSubcategorias.cantidad() > 0 ? listaSubcategorias.obtenerTodos().get(0).getId() : 1);

            Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
            BaseDatos bd = new BaseDatos(conexion.getConexion());
            bd.insertarYRetornarId("productos",
                    "codigo_sku, nombre_producto, presentacion, precio_unitario, stock, stock_minimo, id_categoria, id_subcategoria, id_proveedor, ruta_imagen, activo, descripcion",
                    new Object[]{sku, nombre, pres, precio, stock, stockMin, cat.getId(), idSub, prov.getId(), img, 1, desc});
            conexion.cerrarConexion();
            recargarTodosLosDatos();
            limpiarFormularioProducto();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Guardado", "Postre " + sku + " registrado.");
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", ex.getMessage());
        }
    }

    private void modificarProducto() {
        Producto sel = vista.getTproductos().getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
            BaseDatos bd = new BaseDatos(conexion.getConexion());
            bd.ejecutarUpdate(
                    "UPDATE productos SET nombre_producto = ?, presentacion = ?, precio_unitario = ?, stock = ?, stock_minimo = ?, ruta_imagen = ?, descripcion = ? WHERE id_producto = ?",
                    vista.getTxtProdNombre().getText().trim(), vista.getCprodPresentacion().getValue(),
                    Double.parseDouble(vista.getTxtProdPrecio().getText().trim()),
                    Integer.parseInt(vista.getTxtProdStock().getText().trim()),
                    Integer.parseInt(vista.getTxtProdStockMin().getText().trim()),
                    vista.getTxtProdImagen().getText().trim(), vista.getTxtProdDescripcion().getText().trim(), sel.getId());
            conexion.cerrarConexion();
            recargarTodosLosDatos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Modificado", "Postre actualizado.");
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", ex.getMessage());
        }
    }

    private void bajaLogicaProducto() {
        Producto sel = vista.getTproductos().getSelectionModel().getSelectedItem();
        if (sel == null) return;
        Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        bd.ejecutarUpdate("UPDATE productos SET activo = 0 WHERE id_producto = ?", sel.getId());
        conexion.cerrarConexion();
        recargarTodosLosDatos();
        limpiarFormularioProducto();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Baja lógica", "Postre " + sel.getCodigoSku() + " desactivado.");
    }

    // ==================== INVENTARIO Y DEVOLUCIONES ====================

    private void aplicarMovimientoInventario() {
        Producto sel = vista.getTinventario().getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            String tipo = vista.getCinvTipoMovimiento().getValue();
            int cant = Integer.parseInt(vista.getTxtInvCantidad().getText().trim());
            if (cant <= 0) throw new NumberFormatException();
            String motivo = vista.getTxtInvMotivo().getText().trim().isEmpty() ? "Movimiento manual POS" : vista.getTxtInvMotivo().getText().trim();
            int stockAnt = sel.getStock();
            int stockNuevo = "ENTRADA".equals(tipo) ? stockAnt + cant : ("SALIDA".equals(tipo) ? Math.max(0, stockAnt - cant) : cant);
            String ahora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

            Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
            BaseDatos bd = new BaseDatos(conexion.getConexion());
            bd.ejecutarUpdate("UPDATE productos SET stock = ? WHERE id_producto = ?", stockNuevo, sel.getId());
            bd.insertarYRetornarId("movimientos_inventario",
                    "id_producto, tipo_movimiento, cantidad, stock_anterior, stock_nuevo, motivo, fecha_movimiento",
                    new Object[]{sel.getId(), tipo, cant, stockAnt, stockNuevo, motivo, ahora});
            conexion.cerrarConexion();
            vista.getTxtInvCantidad().clear();
            vista.getTxtInvMotivo().clear();
            recargarTodosLosDatos();
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", ex.getMessage());
        }
    }

    private void ejecutarReporte(boolean exportarPdf) {
        ReporteBase rep = vista.getLreportes().getSelectionModel().getSelectedItem();
        if (rep == null) return;
        Map<String, Object> params = new HashMap<>();
        params.put("FECHA_INICIO", vista.getTxtRepFechaInicio().getText().trim());
        params.put("FECHA_FIN", vista.getTxtRepFechaFin().getText().trim());
        String filtro = vista.getTxtRepFiltro().getText().trim();
        params.put("FILTRO_TEXTO", filtro.isEmpty() ? "%" : "%" + filtro + "%");
        params.put("FOLIO_TICKET", filtro.isEmpty() ? ultimoFolioTicket : filtro);

        Conexion_Access conexion = new Conexion_Access("", RUTA_BD, "", "");
        try {
            if (exportarPdf) {
                String ruta = "reportes_pdf/" + rep.getArchivoJrxml().replace(".jrxml", "") + "_"
                        + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".pdf";
                rep.exportarPdf(conexion.getConexion(), params, ruta);
                vista.getTxtRepLog().appendText("✅ PDF exportado: " + new File(ruta).getAbsolutePath() + "\n");
                mostrarAlerta(Alert.AlertType.INFORMATION, "PDF Exportado", "Guardado en:\n" + new File(ruta).getAbsolutePath());
            } else {
                rep.mostrarVistaPrevia(conexion.getConexion(), params);
                vista.getTxtRepLog().appendText("👁️ Vista previa abierta: " + rep.getTituloReporte() + "\n");
            }
        } catch (Exception ex) {
            vista.getTxtRepLog().appendText("❌ Error: " + ex.getMessage() + "\n");
            mostrarAlerta(Alert.AlertType.ERROR, "Error JasperReports", ex.getMessage());
        } finally {
            conexion.cerrarConexion();
        }
    }

    private Producto mapearProducto(String[] f) {
        return new Producto(
                Integer.parseInt(f[0]), f[1], f[2], f[3], Double.parseDouble(f[4]),
                Integer.parseInt(f[5]), Integer.parseInt(f[6]), Integer.parseInt(f[7]),
                Integer.parseInt(f[8]), Integer.parseInt(f[9]), f[10], f[11],
                f[12], "1".equals(f[13]), f[14]);
    }

    private void mostrarImagen(String ruta, javafx.scene.image.ImageView target) {
        if (ruta == null || ruta.isEmpty()) { target.setImage(null); return; }
        File f = new File(ruta);
        target.setImage(f.exists() ? new Image(f.toURI().toString()) : null);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
