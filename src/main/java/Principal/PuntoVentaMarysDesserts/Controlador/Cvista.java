package Principal.PuntoVentaMarysDesserts.Controlador;

import Principal.PuntoVentaMarysDesserts.Modelo.Categoria;
import Principal.PuntoVentaMarysDesserts.Modelo.Cliente;
import Principal.PuntoVentaMarysDesserts.Modelo.DetallePedido;
import Principal.PuntoVentaMarysDesserts.Modelo.Devolucion;
import Principal.PuntoVentaMarysDesserts.Modelo.IngredienteReceta;
import Principal.PuntoVentaMarysDesserts.Modelo.ItemCarrito;
import Principal.PuntoVentaMarysDesserts.Modelo.MovimientoInventario;
import Principal.PuntoVentaMarysDesserts.Modelo.Pedido;
import Principal.PuntoVentaMarysDesserts.Modelo.Producto;
import Principal.PuntoVentaMarysDesserts.Modelo.Proveedor;
import Principal.PuntoVentaMarysDesserts.Modelo.ReporteBase;
import Principal.PuntoVentaMarysDesserts.Modelo.Subcategoria;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

/**
 * Controlador pasivo del FXML (Estándar del profesor: EXCLUSIVAMENTE atributos @FXML y getters).
 */
public class Cvista {

    // Encabezado
    @FXML private ImageView imgLogo;
    @FXML private Label lblKpiProductos;
    @FXML private Label lblKpiBajoStock;
    @FXML private Label lblKpiVentasHoy;

    // Menú lateral y paneles principales
    @FXML private Button btnNavPos;
    @FXML private Button btnNavRecetas;
    @FXML private Button btnNavCalendario;
    @FXML private Button btnNavProductos;
    @FXML private Button btnNavInventario;
    @FXML private Button btnNavDevoluciones;
    @FXML private Button btnNavReportes;
    @FXML private Button btnNavIA;

    @FXML private SplitPane panePos;
    @FXML private SplitPane paneRecetas;
    @FXML private VBox paneCalendario;
    @FXML private SplitPane paneProductos;
    @FXML private SplitPane paneInventario;
    @FXML private SplitPane paneDevoluciones;
    @FXML private SplitPane paneReportes;
    @FXML private VBox paneIA;

    // Panel 1: POS
    @FXML private TextField txtPosBuscar;
    @FXML private ComboBox<Categoria> CposCategorias;
    @FXML private TableView<Producto> TposProductos;
    @FXML private TableColumn<Producto, String> colPosSku;
    @FXML private TableColumn<Producto, String> colPosNombre;
    @FXML private TableColumn<Producto, String> colPosCategoria;
    @FXML private TableColumn<Producto, String> colPosPrecio;
    @FXML private TableColumn<Producto, Integer> colPosStock;
    @FXML private ImageView imgPosProducto;
    @FXML private TextField txtPosCantidad;
    @FXML private Button btnAgregarCarrito;
    @FXML private Label lblPosRecomendacionIA;

    @FXML private ComboBox<Cliente> CposClientes;
    @FXML private ComboBox<String> CposMetodoPago;
    @FXML private TextField txtPosNotas;
    @FXML private TableView<ItemCarrito> Tcarrito;
    @FXML private TableColumn<ItemCarrito, String> colCarSku;
    @FXML private TableColumn<ItemCarrito, String> colCarNombre;
    @FXML private TableColumn<ItemCarrito, Integer> colCarCant;
    @FXML private TableColumn<ItemCarrito, String> colCarPrecio;
    @FXML private TableColumn<ItemCarrito, String> colCarSubtotal;
    @FXML private Button btnQuitarCarrito;
    @FXML private Button btnVaciarCarrito;
    @FXML private TextField txtPosDescuento;
    @FXML private Label lblPosSubtotal;
    @FXML private Label lblPosDescuento;
    @FXML private Label lblPosImpuesto;
    @FXML private Label lblPosTotal;
    @FXML private Button btnCobrarVenta;
    @FXML private Button btnImprimirUltimoTicket;

    // Panel 2: Costeo de Recetas
    @FXML private Button btnRecetaEjemplo;
    @FXML private TextField txtRecetaNombre;
    @FXML private TextField txtRecetaPorciones;
    @FXML private TextField txtRecetaExtras;
    @FXML private TextField txtRecetaMargen;
    @FXML private TextField txtIngNombre;
    @FXML private TextField txtIngPrecioPaq;
    @FXML private TextField txtIngGramosPaq;
    @FXML private TextField txtIngGramosUso;
    @FXML private Button btnAgregarIngrediente;
    @FXML private TableView<IngredienteReceta> TingredienteReceta;
    @FXML private TableColumn<IngredienteReceta, String> colIngNombre;
    @FXML private TableColumn<IngredienteReceta, String> colIngPrecioPaq;
    @FXML private TableColumn<IngredienteReceta, String> colIngGramosPaq;
    @FXML private TableColumn<IngredienteReceta, String> colIngGramosUso;
    @FXML private TableColumn<IngredienteReceta, String> colIngCostoUso;
    @FXML private Button btnQuitarIngrediente;
    @FXML private Button btnLimpiarReceta;
    @FXML private Label lblRecCostoIngredientes;
    @FXML private Label lblRecCostoTotal;
    @FXML private Label lblRecCostoPorcion;
    @FXML private Label lblRecPrecioSugerido;
    @FXML private Label lblRecGananciaLote;

    // Panel 3: Calendario y Gráfica Mensual
    @FXML private DatePicker dpCalendarioVenta;
    @FXML private Button btnActualizarGrafica;
    @FXML private Label lblCalVentasDia;
    @FXML private Label lblCalPedidosDia;
    @FXML private Label lblCalVentasSemana;
    @FXML private Label lblCalPedidosSemana;
    @FXML private Label lblCalVentasMes;
    @FXML private Label lblCalPedidosMes;
    @FXML private BarChart<String, Number> graficaMensual;

    // Panel 4: Productos y Categorías
    @FXML private ComboBox<Categoria> Ccategorias;
    @FXML private TextField txtNuevaCategoria;
    @FXML private Button btnAgregarCategoria;
    @FXML private ListView<Subcategoria> Lsubcategorias;
    @FXML private TextField txtNuevaSubcategoria;
    @FXML private Button btnAgregarSubcategoria;
    @FXML private TextField txtProdBuscar;
    @FXML private CheckBox chkSoloBajoStock;
    @FXML private Button btnMostrarTodosProd;
    @FXML private TableView<Producto> Tproductos;
    @FXML private TableColumn<Producto, String> colProdSku;
    @FXML private TableColumn<Producto, String> colProdNombre;
    @FXML private TableColumn<Producto, String> colProdPresentacion;
    @FXML private TableColumn<Producto, String> colProdPrecio;
    @FXML private TableColumn<Producto, Integer> colProdStock;
    @FXML private TableColumn<Producto, String> colProdEstado;
    @FXML private ImageView imgProdVista;
    @FXML private TextField txtProdSku;
    @FXML private TextField txtProdNombre;
    @FXML private ComboBox<String> CprodPresentacion;
    @FXML private TextField txtProdPrecio;
    @FXML private TextField txtProdStock;
    @FXML private TextField txtProdStockMin;
    @FXML private ComboBox<Proveedor> CprodProveedor;
    @FXML private TextField txtProdImagen;
    @FXML private Button btnSeleccionarImagen;
    @FXML private TextArea txtProdDescripcion;
    @FXML private Button btnRegistrarProd;
    @FXML private Button btnModificarProd;
    @FXML private Button btnBajaLogicaProd;
    @FXML private Button btnLimpiarProd;

    // Panel 5: Inventario
    @FXML private Button btnFiltrarAlertasInv;
    @FXML private Button btnVerTodoInv;
    @FXML private TableView<Producto> Tinventario;
    @FXML private TableColumn<Producto, String> colInvSku;
    @FXML private TableColumn<Producto, String> colInvNombre;
    @FXML private TableColumn<Producto, Integer> colInvStock;
    @FXML private TableColumn<Producto, Integer> colInvMin;
    @FXML private TableColumn<Producto, String> colInvEstado;
    @FXML private ComboBox<String> CinvTipoMovimiento;
    @FXML private TextField txtInvCantidad;
    @FXML private TextField txtInvMotivo;
    @FXML private Button btnAplicarMovimiento;
    @FXML private TableView<MovimientoInventario> Tmovimientos;
    @FXML private TableColumn<MovimientoInventario, String> colMovFecha;
    @FXML private TableColumn<MovimientoInventario, String> colMovSku;
    @FXML private TableColumn<MovimientoInventario, String> colMovTipo;
    @FXML private TableColumn<MovimientoInventario, Integer> colMovCant;
    @FXML private TableColumn<MovimientoInventario, Integer> colMovAnt;
    @FXML private TableColumn<MovimientoInventario, Integer> colMovNuevo;
    @FXML private TableColumn<MovimientoInventario, String> colMovMotivo;

    // Panel 6: Devoluciones / Cancelaciones
    @FXML private TableView<Pedido> TventasDevolucion;
    @FXML private TableColumn<Pedido, String> colVenFolio;
    @FXML private TableColumn<Pedido, String> colVenFecha;
    @FXML private TableColumn<Pedido, String> colVenCliente;
    @FXML private TableColumn<Pedido, String> colVenEstado;
    @FXML private TableColumn<Pedido, String> colVenTotal;
    @FXML private TableView<DetallePedido> TdetalleVentaDev;
    @FXML private TableColumn<DetallePedido, String> colDetSku;
    @FXML private TableColumn<DetallePedido, String> colDetNombre;
    @FXML private TableColumn<DetallePedido, Integer> colDetCant;
    @FXML private TableColumn<DetallePedido, String> colDetSub;
    @FXML private ComboBox<String> CdevTipo;
    @FXML private TextField txtDevCantidad;
    @FXML private TextField txtDevMotivo;
    @FXML private Button btnProcesarDevolucion;
    @FXML private TableView<Devolucion> Tdevoluciones;
    @FXML private TableColumn<Devolucion, String> colDevFolio;
    @FXML private TableColumn<Devolucion, String> colDevPedido;
    @FXML private TableColumn<Devolucion, String> colDevFecha;
    @FXML private TableColumn<Devolucion, String> colDevTipo;
    @FXML private TableColumn<Devolucion, String> colDevMonto;

    // Panel 7: Reportes
    @FXML private ListView<ReporteBase> Lreportes;
    @FXML private Label lblRepDescripcion;
    @FXML private TextField txtRepFechaInicio;
    @FXML private TextField txtRepFechaFin;
    @FXML private TextField txtRepFiltro;
    @FXML private Button btnVistaPreviaReporte;
    @FXML private Button btnExportarPdfReporte;
    @FXML private TextArea txtRepLog;

    // Panel 8: IA (Ollama)
    @FXML private ComboBox<String> CiaModeloOllama;
    @FXML private Label lblIaEstadoOllama;
    @FXML private Button btnIaTendencias;
    @FXML private Button btnIaResumen;
    @FXML private Button btnIaReabastecimiento;
    @FXML private Button btnIaTopVentas;
    @FXML private TextArea txtIaSalida;
    @FXML private TextField txtIaPregunta;
    @FXML private Button btnIaPreguntar;

    // Getters públicos
    public ImageView getImgLogo() { return imgLogo; }
    public Label getLblKpiProductos() { return lblKpiProductos; }
    public Label getLblKpiBajoStock() { return lblKpiBajoStock; }
    public Label getLblKpiVentasHoy() { return lblKpiVentasHoy; }

    public Button getBtnNavPos() { return btnNavPos; }
    public Button getBtnNavRecetas() { return btnNavRecetas; }
    public Button getBtnNavCalendario() { return btnNavCalendario; }
    public Button getBtnNavProductos() { return btnNavProductos; }
    public Button getBtnNavInventario() { return btnNavInventario; }
    public Button getBtnNavDevoluciones() { return btnNavDevoluciones; }
    public Button getBtnNavReportes() { return btnNavReportes; }
    public Button getBtnNavIA() { return btnNavIA; }

    public Node getPanePos() { return panePos; }
    public Node getPaneRecetas() { return paneRecetas; }
    public Node getPaneCalendario() { return paneCalendario; }
    public Node getPaneProductos() { return paneProductos; }
    public Node getPaneInventario() { return paneInventario; }
    public Node getPaneDevoluciones() { return paneDevoluciones; }
    public Node getPaneReportes() { return paneReportes; }
    public Node getPaneIA() { return paneIA; }

    public TextField getTxtPosBuscar() { return txtPosBuscar; }
    public ComboBox<Categoria> getCposCategorias() { return CposCategorias; }
    public TableView<Producto> getTposProductos() { return TposProductos; }
    public TableColumn<Producto, String> getColPosSku() { return colPosSku; }
    public TableColumn<Producto, String> getColPosNombre() { return colPosNombre; }
    public TableColumn<Producto, String> getColPosCategoria() { return colPosCategoria; }
    public TableColumn<Producto, String> getColPosPrecio() { return colPosPrecio; }
    public TableColumn<Producto, Integer> getColPosStock() { return colPosStock; }
    public ImageView getImgPosProducto() { return imgPosProducto; }
    public TextField getTxtPosCantidad() { return txtPosCantidad; }
    public Button getBtnAgregarCarrito() { return btnAgregarCarrito; }
    public Label getLblPosRecomendacionIA() { return lblPosRecomendacionIA; }

    public ComboBox<Cliente> getCposClientes() { return CposClientes; }
    public ComboBox<String> getCposMetodoPago() { return CposMetodoPago; }
    public TextField getTxtPosNotas() { return txtPosNotas; }
    public TableView<ItemCarrito> getTcarrito() { return Tcarrito; }
    public TableColumn<ItemCarrito, String> getColCarSku() { return colCarSku; }
    public TableColumn<ItemCarrito, String> getColCarNombre() { return colCarNombre; }
    public TableColumn<ItemCarrito, Integer> getColCarCant() { return colCarCant; }
    public TableColumn<ItemCarrito, String> getColCarPrecio() { return colCarPrecio; }
    public TableColumn<ItemCarrito, String> getColCarSubtotal() { return colCarSubtotal; }
    public Button getBtnQuitarCarrito() { return btnQuitarCarrito; }
    public Button getBtnVaciarCarrito() { return btnVaciarCarrito; }
    public TextField getTxtPosDescuento() { return txtPosDescuento; }
    public Label getLblPosSubtotal() { return lblPosSubtotal; }
    public Label getLblPosDescuento() { return lblPosDescuento; }
    public Label getLblPosImpuesto() { return lblPosImpuesto; }
    public Label getLblPosTotal() { return lblPosTotal; }
    public Button getBtnCobrarVenta() { return btnCobrarVenta; }
    public Button getBtnImprimirUltimoTicket() { return btnImprimirUltimoTicket; }

    public Button getBtnRecetaEjemplo() { return btnRecetaEjemplo; }
    public TextField getTxtRecetaNombre() { return txtRecetaNombre; }
    public TextField getTxtRecetaPorciones() { return txtRecetaPorciones; }
    public TextField getTxtRecetaExtras() { return txtRecetaExtras; }
    public TextField getTxtRecetaMargen() { return txtRecetaMargen; }
    public TextField getTxtIngNombre() { return txtIngNombre; }
    public TextField getTxtIngPrecioPaq() { return txtIngPrecioPaq; }
    public TextField getTxtIngGramosPaq() { return txtIngGramosPaq; }
    public TextField getTxtIngGramosUso() { return txtIngGramosUso; }
    public Button getBtnAgregarIngrediente() { return btnAgregarIngrediente; }
    public TableView<IngredienteReceta> getTingredienteReceta() { return TingredienteReceta; }
    public TableColumn<IngredienteReceta, String> getColIngNombre() { return colIngNombre; }
    public TableColumn<IngredienteReceta, String> getColIngPrecioPaq() { return colIngPrecioPaq; }
    public TableColumn<IngredienteReceta, String> getColIngGramosPaq() { return colIngGramosPaq; }
    public TableColumn<IngredienteReceta, String> getColIngGramosUso() { return colIngGramosUso; }
    public TableColumn<IngredienteReceta, String> getColIngCostoUso() { return colIngCostoUso; }
    public Button getBtnQuitarIngrediente() { return btnQuitarIngrediente; }
    public Button getBtnLimpiarReceta() { return btnLimpiarReceta; }
    public Label getLblRecCostoIngredientes() { return lblRecCostoIngredientes; }
    public Label getLblRecCostoTotal() { return lblRecCostoTotal; }
    public Label getLblRecCostoPorcion() { return lblRecCostoPorcion; }
    public Label getLblRecPrecioSugerido() { return lblRecPrecioSugerido; }
    public Label getLblRecGananciaLote() { return lblRecGananciaLote; }

    public DatePicker getDpCalendarioVenta() { return dpCalendarioVenta; }
    public Button getBtnActualizarGrafica() { return btnActualizarGrafica; }
    public Label getLblCalVentasDia() { return lblCalVentasDia; }
    public Label getLblCalPedidosDia() { return lblCalPedidosDia; }
    public Label getLblCalVentasSemana() { return lblCalVentasSemana; }
    public Label getLblCalPedidosSemana() { return lblCalPedidosSemana; }
    public Label getLblCalVentasMes() { return lblCalVentasMes; }
    public Label getLblCalPedidosMes() { return lblCalPedidosMes; }
    public BarChart<String, Number> getGraficaMensual() { return graficaMensual; }

    public ComboBox<Categoria> getCcategorias() { return Ccategorias; }
    public TextField getTxtNuevaCategoria() { return txtNuevaCategoria; }
    public Button getBtnAgregarCategoria() { return btnAgregarCategoria; }
    public ListView<Subcategoria> getLsubcategorias() { return Lsubcategorias; }
    public TextField getTxtNuevaSubcategoria() { return txtNuevaSubcategoria; }
    public Button getBtnAgregarSubcategoria() { return btnAgregarSubcategoria; }
    public TextField getTxtProdBuscar() { return txtProdBuscar; }
    public CheckBox getChkSoloBajoStock() { return chkSoloBajoStock; }
    public Button getBtnMostrarTodosProd() { return btnMostrarTodosProd; }
    public TableView<Producto> getTproductos() { return Tproductos; }
    public TableColumn<Producto, String> getColProdSku() { return colProdSku; }
    public TableColumn<Producto, String> getColProdNombre() { return colProdNombre; }
    public TableColumn<Producto, String> getColProdPresentacion() { return colProdPresentacion; }
    public TableColumn<Producto, String> getColProdPrecio() { return colProdPrecio; }
    public TableColumn<Producto, Integer> getColProdStock() { return colProdStock; }
    public TableColumn<Producto, String> getColProdEstado() { return colProdEstado; }
    public ImageView getImgProdVista() { return imgProdVista; }
    public TextField getTxtProdSku() { return txtProdSku; }
    public TextField getTxtProdNombre() { return txtProdNombre; }
    public ComboBox<String> getCprodPresentacion() { return CprodPresentacion; }
    public TextField getTxtProdPrecio() { return txtProdPrecio; }
    public TextField getTxtProdStock() { return txtProdStock; }
    public TextField getTxtProdStockMin() { return txtProdStockMin; }
    public ComboBox<Proveedor> getCprodProveedor() { return CprodProveedor; }
    public TextField getTxtProdImagen() { return txtProdImagen; }
    public Button getBtnSeleccionarImagen() { return btnSeleccionarImagen; }
    public TextArea getTxtProdDescripcion() { return txtProdDescripcion; }
    public Button getBtnRegistrarProd() { return btnRegistrarProd; }
    public Button getBtnModificarProd() { return btnModificarProd; }
    public Button getBtnBajaLogicaProd() { return btnBajaLogicaProd; }
    public Button getBtnLimpiarProd() { return btnLimpiarProd; }

    public Button getBtnFiltrarAlertasInv() { return btnFiltrarAlertasInv; }
    public Button getBtnVerTodoInv() { return btnVerTodoInv; }
    public TableView<Producto> getTinventario() { return Tinventario; }
    public TableColumn<Producto, String> getColInvSku() { return colInvSku; }
    public TableColumn<Producto, String> getColInvNombre() { return colInvNombre; }
    public TableColumn<Producto, Integer> getColInvStock() { return colInvStock; }
    public TableColumn<Producto, Integer> getColInvMin() { return colInvMin; }
    public TableColumn<Producto, String> getColInvEstado() { return colInvEstado; }
    public ComboBox<String> getCinvTipoMovimiento() { return CinvTipoMovimiento; }
    public TextField getTxtInvCantidad() { return txtInvCantidad; }
    public TextField getTxtInvMotivo() { return txtInvMotivo; }
    public Button getBtnAplicarMovimiento() { return btnAplicarMovimiento; }
    public TableView<MovimientoInventario> getTmovimientos() { return Tmovimientos; }
    public TableColumn<MovimientoInventario, String> getColMovFecha() { return colMovFecha; }
    public TableColumn<MovimientoInventario, String> getColMovSku() { return colMovSku; }
    public TableColumn<MovimientoInventario, String> getColMovTipo() { return colMovTipo; }
    public TableColumn<MovimientoInventario, Integer> getColMovCant() { return colMovCant; }
    public TableColumn<MovimientoInventario, Integer> getColMovAnt() { return colMovAnt; }
    public TableColumn<MovimientoInventario, Integer> getColMovNuevo() { return colMovNuevo; }
    public TableColumn<MovimientoInventario, String> getColMovMotivo() { return colMovMotivo; }

    public TableView<Pedido> getTventasDevolucion() { return TventasDevolucion; }
    public TableColumn<Pedido, String> getColVenFolio() { return colVenFolio; }
    public TableColumn<Pedido, String> getColVenFecha() { return colVenFecha; }
    public TableColumn<Pedido, String> getColVenCliente() { return colVenCliente; }
    public TableColumn<Pedido, String> getColVenEstado() { return colVenEstado; }
    public TableColumn<Pedido, String> getColVenTotal() { return colVenTotal; }
    public TableView<DetallePedido> getTdetalleVentaDev() { return TdetalleVentaDev; }
    public TableColumn<DetallePedido, String> getColDetSku() { return colDetSku; }
    public TableColumn<DetallePedido, String> getColDetNombre() { return colDetNombre; }
    public TableColumn<DetallePedido, Integer> getColDetCant() { return colDetCant; }
    public TableColumn<DetallePedido, String> getColDetSub() { return colDetSub; }
    public ComboBox<String> getCdevTipo() { return CdevTipo; }
    public TextField getTxtDevCantidad() { return txtDevCantidad; }
    public TextField getTxtDevMotivo() { return txtDevMotivo; }
    public Button getBtnProcesarDevolucion() { return btnProcesarDevolucion; }
    public TableView<Devolucion> getTdevoluciones() { return Tdevoluciones; }
    public TableColumn<Devolucion, String> getColDevFolio() { return colDevFolio; }
    public TableColumn<Devolucion, String> getColDevPedido() { return colDevPedido; }
    public TableColumn<Devolucion, String> getColDevFecha() { return colDevFecha; }
    public TableColumn<Devolucion, String> getColDevTipo() { return colDevTipo; }
    public TableColumn<Devolucion, String> getColDevMonto() { return colDevMonto; }

    public ListView<ReporteBase> getLreportes() { return Lreportes; }
    public Label getLblRepDescripcion() { return lblRepDescripcion; }
    public TextField getTxtRepFechaInicio() { return txtRepFechaInicio; }
    public TextField getTxtRepFechaFin() { return txtRepFechaFin; }
    public TextField getTxtRepFiltro() { return txtRepFiltro; }
    public Button getBtnVistaPreviaReporte() { return btnVistaPreviaReporte; }
    public Button getBtnExportarPdfReporte() { return btnExportarPdfReporte; }
    public TextArea getTxtRepLog() { return txtRepLog; }

    public ComboBox<String> getCiaModeloOllama() { return CiaModeloOllama; }
    public Label getLblIaEstadoOllama() { return lblIaEstadoOllama; }
    public Button getBtnIaTendencias() { return btnIaTendencias; }
    public Button getBtnIaResumen() { return btnIaResumen; }
    public Button getBtnIaReabastecimiento() { return btnIaReabastecimiento; }
    public Button getBtnIaTopVentas() { return btnIaTopVentas; }
    public TextArea getTxtIaSalida() { return txtIaSalida; }
    public TextField getTxtIaPregunta() { return txtIaPregunta; }
    public Button getBtnIaPreguntar() { return btnIaPreguntar; }
}
