# Documento de Especificación de Requerimientos de Software (SRS) — Versión 2.0 Actualizada
## Sistema de Punto de Venta Inteligente — Mary's Desserts (`@marys.dssrts`)

**Integrantes del Equipo:** Dalila Meza Hernández · José Luis Cruz Perea  
**Fecha de Actualización:** 4 de diciembre de 2026  
**Referencia Normativa:** ISO/IEC/IEEE 29148:2018 (Ingeniería de Requisitos) e ISO/IEC 25010:2011 (Calidad del Producto de Software)  
**Proyectos:** `PuntoVentaMarysDesserts` (Java 21 · GitHub: `joseluiscruzperea/PuntoDeVentaMarysDesserts`) y `PuntoVentaMarysDesserts_Rust` (Versión nativa en Rust)  
**Tecnologías:** Java 21, JavaFX 21, FXML, Arquitectura MVC, JDBC (Microsoft Access / UCanAccess), JasperReports 6.21, Ollama LLM (`qwen2.5:3b` / `llama3.2:3b` / `deepseek-r1:1.5b`), Rust 2021 (`eframe`/`egui`), Git.

---

## Capítulo 1. Introducción

### 1.1 Propósito
El presente documento especifica la versión actualizada de los requisitos funcionales, no funcionales, arquitectura, diseño de experiencia de usuario (UX), modelado UML y evidencias de Inteligencia Artificial y migración a Rust del **Sistema de Punto de Venta Inteligente de Mary's Desserts**. Incorpora todas las mejoras finales aplicadas tras la validación con la propietaria y las pruebas de usabilidad: inicio de sesión con credenciales, fotografías reales por categoría, ajuste de precios realistas de mercado, menú desplegable de 24 ingredientes básicos en costeo de recetas, ticket PDF con desglose y **Total del Pedido**, optimización visual del encabezado y catálogo de postres, simplificación del menú principal (eliminación del módulo operativo de cancelaciones) y réplica nativa completa en Rust.

### 1.2 Alcance
El sistema `PuntoVentaMarysDesserts` es una aplicación de escritorio desarrollada en **Java 21 + JavaFX 21 + FXML** bajo arquitectura **MVC** y persistencia relacional en **Microsoft Access (`MarysDesserts.accdb`)** mediante las clases de conexión JDBC del curso (`ConexionBD`, `Conexion_Access`, `BaseDatos`), acompañada de su réplica nativa de escritorio en **Rust 2021 (`eframe`/`egui`)**. Permite administrar:
* **Acceso controlado mediante Inicio de Sesión (`Login.fxml` / `Clogin.java`):** validación de credenciales (`admin` / `1234`) antes de abrir la ventana principal maximizada.
* **Catálogo de 401 productos de repostería artesanal** organizados en **20 categorías** y **40 subcategorías**, con **fotografías reales por categoría** (7 capturas reales del Instagram de `@marys.dssrts` y 13 fotografías reales de repostería artesanal) y **precios calibrados a mercado mexicano** (por ejemplo, toppings entre \$15.00 y \$30.00 MXN máximo).
* **Punto de venta (POS)** con carrito, descuentos (%), IVA (16%), notas de entrega y generación de **Ticket PDF con JasperReports** que incluye folio, método de pago, subtotal, descuento, IVA y recuadro destacado con el **TOTAL DEL PEDIDO**.
* **Calculadora de Costeo de Recetas e Insumos** con **menú desplegable de 24 ingredientes básicos de repostería** precargados con precios y gramajes reales, permitiendo seleccionar cada ingrediente, indicar cuántos gramos/ml se usarán y calcular automáticamente el gasto total del postre y el precio sugerido de venta.
* **Calendario de Ventas y Gráfica Mensual interactiva** (acumulados diarios, semanales y mensuales con `BarChart`).
* **Control de inventario / insumos** (entradas, salidas, ajustes, stock mínimo, alertas visuales y bitácora Kardex).
* **14 reportes profesionales en JasperReports** (`.jrxml`, parámetros, conexión JDBC, logotipo, fecha/hora, vista previa y exportación PDF).
* **Inteligencia Artificial integrada con Ollama** (`qwen2.5:3b` / `llama3.2:3b` / `deepseek-r1:1.5b`) con contexto en vivo desde la base de datos y respaldo local.
* **Conversión completa a Rust (`PuntoVentaMarysDesserts_Rust`)** además del módulo `rust_modulo/`, demostrando equivalencia funcional y comparación técnica Java vs. Rust.

### 1.3 Definiciones
* **POS (Point of Sale):** Sistema informático para registrar ventas, calcular totales, emitir tickets y actualizar inventario.
* **Controlador pasivo FXML:** Clase Java (`Cvista.java`, `Clogin.java`) que contiene únicamente atributos `@FXML` y `getters`, delegando toda la lógica de negocio a `ControladorPrincipal.java` y `CMarysDesserts.java`.
* **Baja lógica:** Desactivación de un registro (`activo = 0`) sin eliminarlo físicamente de la base de datos para preservar la integridad histórica.
* **Kardex:** Historial cronológico de entradas, salidas y ajustes de inventario con saldo anterior y nuevo.
* **Costeo de receta:** Cálculo del gasto total real de elaboración de un postre sumando ingredientes proporcionales por gramo/ml más costos indirectos (gas, luz, empaque) y aplicando un porcentaje de ganancia para obtener el precio de venta sugerido.

### 1.4 Acrónimos
* **SRS:** Software Requirements Specification.
* **MVC:** Modelo – Vista – Controlador.
* **JDBC:** Java Database Connectivity.
* **FXML:** JavaFX Markup Language.
* **JRXML:** JasperReports XML Template.
* **UX:** User Experience (Experiencia de Usuario).
* **IA / LLM:** Inteligencia Artificial / Large Language Model (ejecutado localmente vía Ollama).
* **SKU:** Stock Keeping Unit (código identificador único de producto).

---

## Capítulo 2. Análisis del Negocio

### 2.1 Negocio Seleccionado
**Mary's Desserts** (`@marys.dssrts` en Instagram) es un emprendimiento mexicano de repostería artesanal especializado en postres recién horneados sobre pedido: roles de canela (clásicos y con topping de brownie y chocolate), muffins con chispas rellenos de Nutella, rebanadas de cheesecake con zarzamora y pay de queso, mini pays de nuez, chunky cookies empacadas individualmente, galletas glaseadas de corazón, besos de nuez con azúcar glass, pasteles enteros, bebidas y toppings extras.

### 2.2 Entrevista con la Propietaria y Evolución del Producto
Se realizó una entrevista presencial grabada en video (duración: **6 min 19 s**) y sesiones posteriores de refinamiento que definieron la versión final del sistema:

| Origen / Marca de Tiempo | Tema Evaluado | Hallazgo y Acción Implementada |
| :--- | :--- | :--- |
| Entrevista `00:13 – 00:45` | Forma de trabajo | Trabaja **sobre pedido** (hornea la cantidad solicitada); requiere registro ágil y precios realistas por porción y caja. |
| Entrevista `00:47 – 00:55` | Control de inventario | Se orientó el módulo a **Inventario / Insumos** con alertas de stock mínimo y Kardex. |
| Entrevista `00:56 – 01:33` + Refinamiento | Costeo de recetas | Se implementó la calculadora con costos extra, porciones y margen configurable, y se agregó un **menú desplegable con 24 ingredientes básicos** para elegir ingredientes y gramos usados al instante. |
| Entrevista `02:18 – 02:36` + Refinamiento | Ticket de venta | Se aprobó el ticket con logo `@marys.dssrts` y se enriqueció con banda de resumen que muestra **Método de pago, Subtotal, Descuento, IVA (16%) y TOTAL DEL PEDIDO**. |
| Entrevista `03:28 – 04:39` | Ventas y reportes | Se integró **Calendario de Ventas** (día, semana, mes) y **Gráfica Mensual** (`BarChart`). |
| Entrevista `04:08 – 04:15` + Refinamiento | Cancelaciones | Al trabajar alimentos sobre pedido sin devoluciones físicas en mostrador, **se eliminó el panel operativo de Cancelaciones** del menú lateral para simplificar la operación diaria. |
| Entrevista `04:42 – 05:46` | Inteligencia Artificial | Integración real con **Ollama local** para tendencias por temporada (ej. Navidad), recomendaciones y resumen ejecutivo. |
| Entrevista `05:50 – 06:10` + Refinamiento | Experiencia UX y Catálogo | Se aumentó tipografía (`14px+`), se diseñó menú lateral directo de 7 botones, se cargaron **fotografías reales por categoría**, se calibraron precios reales y se corrigió el espaciado del encabezado y de **Catálogo Postres** para evitar textos recortados o apelmazados. |
| Requisito de Seguridad | Control de acceso | Se agregó pantalla de **Inicio de Sesión (`admin` / `1234`)** previa al acceso al POS. |

### 2.3 Problemática Detectada
1. Registro manual de pedidos y ventas en mensajes de Instagram sin consolidación semanal ni mensual.
2. Dificultad para calcular rápidamente el costo real de cada receta sin escribir desde cero precios y gramajes de cada ingrediente básico.
3. Ausencia de tickets formales con identidad de marca y desglose claro del **Total del Pedido**.
4. Necesidad de restringir el acceso al punto de venta mediante credenciales de administrador y contar con precios e imágenes reales que reflejen el catálogo del emprendimiento.

### 2.4 Procesos Actuales vs. Propuestos
* **Antes:** Apertura de pedidos por DM → cálculo manual de ingredientes → cobro informal sin ticket → sin control de acceso ni historial gráfico mensual.
* **Con el sistema (v2.0):** Inicio de sesión seguro (`admin`/`1234`) → cobro rápido en POS con precios y fotos reales → emisión de Ticket PDF con logo y **TOTAL DEL PEDIDO** → costeo ágil eligiendo de 24 ingredientes básicos → consulta en Calendario/Gráfica Mensual, Ollama IA y 14 reportes JasperReports.

---

## Capítulo 3. Requisitos (ISO/IEC/IEEE 29148 e ISO/IEC 25010)

### 3.1 Requisitos Funcionales
| ID | Módulo | Descripción |
| :--- | :--- | :--- |
| **RF-01** | Autenticación | Mostrar una ventana de inicio de sesión (`Login.fxml` / `Clogin.java`) antes de abrir el POS, validando usuario (`admin`) y contraseña (`1234`) con soporte para tecla `Enter` y alerta visual en caso de error. |
| **RF-02** | Productos y Precios | Registrar, modificar, buscar y dar de baja lógica (`activo = 0`) a los 401 productos del catálogo con precios calibrados a mercado mexicano (ej. Toppings y Salsas Extras \$15–\$30 MXN máximo, Bebidas \$45–\$85, individuales \$35–\$95, cajas y pasteles enteros proporcionales). |
| **RF-03** | Categorías | Administrar al menos 20 categorías y mínimo 2 subcategorías por categoría (40+). |
| **RF-04** | Fotografías Reales | Asociar, previsualizar y actualizar **fotografías reales por categoría** para todos los productos (7 de productos reales de `@marys.dssrts` y 13 de repostería artesanal) mediante `FileChooser`. |
| **RF-05** | Inventario | Registrar entradas, salidas y ajustes con actualización automática de stock, alertas de inventario bajo y bitácora Kardex. |
| **RF-06** | POS | Seleccionar productos, gestionar carrito de compra, aplicar descuentos (%) y calcular subtotal, IVA (16%) y total a cobrar. |
| **RF-07** | Ticket PDF con Total | Registrar la venta en Access, descontar stock automáticamente y generar Ticket en PDF con JasperReports (`ticket_venta.jrxml`) mostrando folio, artículos, método de pago, subtotal, descuento, IVA (16%) y recuadro destacado con el **TOTAL DEL PEDIDO**. |
| **RF-08** | Costeo de Recetas con Menú Básico | Incluir un **menú desplegable con 24 ingredientes básicos** (con precio de compra y contenido en g/ml precargados) para que el usuario seleccione ingredientes, elija cuántos gramos/ml usará de cada uno, sume gas/empaque, porciones y % de ganancia, y obtenga el gasto total del postre y el precio aproximado de venta sugerido. |
| **RF-09** | Calendario y Gráfica | Consultar ventas acumuladas por día, semana y mes desde un `DatePicker` y graficar el comparativo mensual (`BarChart`). |
| **RF-10** | JasperReports | Compilar y ejecutar los 14 reportes oficiales (`.jrxml` + conexión JDBC) con vista previa y exportación PDF. |
| **RF-11** | IA (Ollama) | Integrar consultas a LLM local vía Ollama (`http://localhost:11434/api/generate`) con contexto real de la BD para tendencias por temporada, recomendaciones y resumen ejecutivo. |
| **RF-12** | Equivalencia Rust | Proveer una implementación nativa compilada en Rust (`PuntoVentaMarysDesserts_Rust`) con interfaz gráfica `egui` y persistencia local para demostración comparativa. |

### 3.2 Requisitos No Funcionales (ISO/IEC 25010)
| ID | Característica ISO 25010 | Especificación |
| :--- | :--- | :--- |
| **RNF-01** | Adecuación Funcional | Cumplimiento estricto de arquitectura MVC pasiva (`Cvista`, `Clogin`), Java 21, JavaFX 21, FXML, JDBC Access y JasperReports. |
| **RNF-02** | Usabilidad | Tipografía legible (`>= 14px`), menú lateral simplificado de **7 módulos directos**, barra superior sin textos recortados (`minWidth="-Infinity"` en KPIs) y Catálogo de Postres espaciado con etiquetas completas en la Ficha del Postre. |
| **RNF-03** | Eficiencia de Desempeño | Consultas a Ollama ejecutadas en hilos secundarios (`Thread` + `Platform.runLater`) evitando bloqueos de interfaz; binario Rust nativo de arranque instantáneo. |
| **RNF-04** | Fiabilidad | Respaldo automático local en el módulo de IA si Ollama no está activo; cierre seguro de conexiones JDBC (`cerrarConexion()`). |
| **RNF-05** | Mantenibilidad | Código limpio (Clean Code), clases base reutilizables (`EntidadBase`, `ReporteBase`, `ListCrud`, `ConexionBD`) y control de versiones Git. |
| **RNF-06** | Seguridad e Integridad | Control de acceso por credenciales al arranque, `PreparedStatement` parametrizado contra inyección SQL y baja lógica para preservar el historial contable. |

---

## Capítulo 4. Modelado UML

### 4.1 Diagrama de Casos de Uso
```mermaid
flowchart LR
    Owner(["Propietaria / Admin\n(Mary)"])
    Client(["Cliente\n(Mostrador / IG)"])
    Ollama(["Servidor Local\nOllama LLM"])

    subgraph POS["Sistema POS Mary's Desserts v2.0"]
        UC0(("Iniciar Sesión\n(admin / 1234)"))
        UC1(("Registrar Venta y\nGenerar Ticket con Total"))
        UC2(("Gestionar Catálogo\n401 Postres y Fotos Reales"))
        UC3(("Controlar Inventario\nInsumos y Alertas"))
        UC4(("Costear Recetas con\nMenú de 24 Ingredientes"))
        UC5(("Consultar Calendario\ny Gráfica Mensual"))
        UC6(("Generar 14 Reportes\nJasperReports PDF"))
        UC7(("Consultar Tendencias\ny Resumen con IA"))
    end

    Owner --> UC0
    UC0 --> UC1
    UC0 --> UC2
    UC0 --> UC3
    UC0 --> UC4
    UC0 --> UC5
    UC0 --> UC6
    UC0 --> UC7
    Client -.->|Realiza pedido| UC1
    UC7 --> Ollama
```

### 4.2 Diagrama de Clases (Herencia, Interfaces y MVC)
```mermaid
classDiagram
    class IRegistrable {
        <<interface>>
        +getId() int
        +getResumen() String
        +validarDatos() boolean
    }
    class IReporteable {
        <<interface>>
        +getTituloReporte() String
        +getArchivoJrxml() String
        +mostrarVistaPrevia(Connection, Map) void
        +exportarPdf(Connection, Map, String) void
    }
    class EntidadBase {
        <<abstract>>
        #int id
        #boolean activo
        +getId() int
        +isActivo() boolean
    }
    class ConexionBD {
        <<abstract>>
        -Connection conexion
        #construirURL(String, String)* String
        +getConexion() Connection
        +cerrarConexion() void
    }
    class Conexion_Access {
        #construirURL(String, String) String
    }
    class BaseDatos {
        -Connection conexion
        +consultar(String, String, String) ArrayList
        +consultarSQL(String) ArrayList
        +insertarYRetornarId(String, String, Object[]) int
        +ejecutarUpdate(String, Object...) boolean
    }
    class ListCrud~T~ {
        -ObservableList~T~ datos
        +agregar(T) boolean
        +buscar(T) T
        +obtenerTodos() ObservableList~T~
        +modificar(T) boolean
        +eliminar(T) boolean
    }
    class ReporteBase {
        <<abstract>>
        #String tituloReporte
        #String archivoJrxml
        +mostrarVistaPrevia(Connection, Map) void
        +exportarPdf(Connection, Map, String) void
    }
    class Producto {
        -String codigoSku
        -String nombreProducto
        -double precioUnitario
        -int stock
        -int stockMinimo
        +getEstadoStock() String
    }
    class IngredienteReceta {
        -String nombreIngrediente
        -double precioPaquete
        -double gramosPaquete
        -double gramosUsados
        +getCostoUsado() double
    }
    class Categoria
    class Subcategoria
    class MovimientoInventario
    class ReporteInventario
    class ReporteVentas
    class ReporteDevoluciones
    class ReporteEjecutivo
    class MotorInteligenciaReposteria {
        -String modeloOllama
        +consultarOllamaConContexto(String) String
        +generarTendenciasTemporada(String) String
        +recomendarCompra(Producto, List) List
    }
    class CMarysDesserts
    class Clogin
    class Cvista
    class ControladorPrincipal

    IRegistrable <|.. EntidadBase
    EntidadBase <|-- Producto
    EntidadBase <|-- IngredienteReceta
    EntidadBase <|-- Categoria
    EntidadBase <|-- Subcategoria
    EntidadBase <|-- MovimientoInventario

    ConexionBD <|-- Conexion_Access
    IReporteable <|.. ReporteBase
    ReporteBase <|-- ReporteInventario
    ReporteBase <|-- ReporteVentas
    ReporteBase <|-- ReporteDevoluciones
    ReporteBase <|-- ReporteEjecutivo

    CMarysDesserts --> Clogin
    CMarysDesserts --> ControladorPrincipal
    ControladorPrincipal --> Cvista
    ControladorPrincipal --> BaseDatos
    ControladorPrincipal --> Conexion_Access
    ControladorPrincipal --> ListCrud
    ControladorPrincipal --> MotorInteligenciaReposteria
    ControladorPrincipal --> ReporteBase
```

### 4.3 Diagrama de Actividades (Acceso + Venta POS + Ticket con Total)
```mermaid
flowchart TD
    A([Inicio]) --> L1[Mostrar Login.fxml]
    L1 --> L2{¿Credenciales admin / 1234 válidas?}
    L2 -- No --> L3[Mostrar mensaje de error en pantalla]
    L3 --> L1
    L2 -- Sí --> B[Abrir POS principal y buscar postre]
    B --> C[Seleccionar producto con foto real y cantidad]
    C --> D{¿Stock suficiente?}
    D -- No --> E[Mostrar alerta de stock insuficiente]
    E --> B
    D -- Sí --> F[Agregar al carrito y mostrar sugerencia IA]
    F --> G{¿Agregar más productos?}
    G -- Sí --> B
    G -- No --> H[Seleccionar cliente, método de pago y descuento]
    H --> I[Calcular Subtotal, Descuento, IVA 16% y Total]
    I --> J[Guardar pedido y detalle en Access JDBC]
    J --> K[Descontar existencias y registrar salida en Kardex]
    K --> L[Generar Ticket PDF con Subtotal, IVA y TOTAL DEL PEDIDO]
    L --> M([Fin])
```

### 4.4 Diagrama de Secuencia (Login + Venta + Ticket con Total + Consulta Ollama)
```mermaid
sequenceDiagram
    actor Mary as Propietaria
    participant Login as Login.fxml / Clogin
    participant App as CMarysDesserts
    participant Vista as Vista.fxml / Cvista
    participant Ctrl as ControladorPrincipal
    participant BD as Conexion_Access / BaseDatos
    participant JR as ReporteVentas (JasperReports)
    participant IA as MotorInteligenciaReposteria
    participant Ollama as Ollama API (localhost:11434)

    Mary->>Login: Ingresa admin / 1234 y presiona Enter
    Login->>App: validarCredenciales()
    App->>Vista: abrirVentanaPrincipal(stage)

    Mary->>Vista: Clic en "Cobrar y Generar Ticket"
    Vista->>Ctrl: cobrarYGenerarTicket()
    Ctrl->>BD: INSERT pedidos, detalle_pedido, UPDATE productos, INSERT movimientos
    BD-->>Ctrl: idPedido y confirmación
    Ctrl->>JR: exportarPdf(conexion, FOLIO_TICKET)
    JR-->>Mary: Ticket PDF con logo, desglose y TOTAL DEL PEDIDO

    Mary->>Vista: Escribe pregunta y clic en "Enviar a Ollama"
    Vista->>Ctrl: ejecutarConsultaOllamaAsync()
    Ctrl->>IA: consultarOllamaConContexto(pregunta)
    IA->>BD: Consulta KPIs reales y top productos
    IA->>Ollama: POST /api/generate (model: qwen2.5:3b)
    Ollama-->>IA: Respuesta JSON
    IA-->>Ctrl: Respuesta formateada
    Ctrl-->>Vista: Platform.runLater -> actualiza txtIaSalida
```

---

## Capítulo 5. Diseño de Interfaces y Análisis UX

### 5.1 Paleta de Colores e Identidad Visual
Basada directamente en el branding real de **Mary's Desserts (`@marys.dssrts`)**:
* **Rojo Vino / Burdeos (`#7B1818` / `#6B1217`):** Encabezado, menú lateral, recuadro de **TOTAL DEL PEDIDO** en el ticket, pantalla de login y botones de acción primaria.
* **Crema / Vainilla (`#FAF5F0` / `#FFF8F2`):** Fondo principal y tarjetas estadísticas para reducir fatiga visual y aumentar contraste.
* **Dorado Caramelo (`#C89B54`):** Borde de acento, líneas divisorias y botón activo en el menú lateral.
* **Café Chocolate (`#4E342E`):** Botones secundarios y texto de contraste.
* **Rojo Alerta (`#C62828` / `#D84315`):** Badges de bajo stock y acciones destructivas (vaciar carrito, baja lógica).

### 5.2 Análisis UX por Pantalla (Versión 2.0)
| Pantalla | Objetivo | Usuario Objetivo | Flujo de Navegación | Distribución de Controles | Retroalimentación Visual | Mejoras Aplicadas en v2.0 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **0. Inicio de Sesión** | Proteger el acceso al sistema POS | Propietaria / Admin | Pantalla inicial obligatoria al ejecutar `Ejecutor.java` | Tarjeta centrada con logo, campos usuario/contraseña y botón con `Enter` | Mensaje de error inmediato en rojo si fallan las credenciales | **Nueva pantalla** con controlador pasivo `Clogin.java` |
| **1. Punto de Venta (POS)** | Cobrar pedidos y emitir tickets con total | Propietaria / Cajera | Entrada principal tras autenticar | Split horizontal: catálogo + foto real + IA a la izquierda; carrito y cobro a la derecha | Totales en vivo, alerta de stock y Ticket PDF con **TOTAL DEL PEDIDO** | Fotos reales por categoría, precios calibrados y Ticket con banda `<summary>` |
| **2. Costeo de Recetas** | Calcular gasto total del postre y precio sugerido | Propietaria | Clic directo en `🥣 Costeo Recetas` | Menú desplegable de 24 ingredientes básicos + tabla a la izquierda; 4 tarjetas de costo/venta a la derecha | Autocompletado de precio y gramaje; foco automático en gramos usados | **Nuevo menú de 24 ingredientes básicos** precargados con precios reales |
| **3. Ventas y Gráficas** | Visualizar ingresos diarios, semanales y mensuales | Propietaria | Clic directo en `📅 Ventas y Gráficas` | Arriba: `DatePicker` y 3 tarjetas KPI; abajo: `BarChart` mensual | Gráfica de barras animada actualizada desde Access | Encabezado superior sin recortes (`minWidth="-Infinity"` en KPIs) |
| **4. Catálogo Postres** | Administrar 401 productos, 20 categorías y fotos reales | Administradora | Clic en `🧁 Catálogo Postres` | 3 columnas espaciadas (`0.18, 0.65`): categorías, tabla con buscador en 2 filas, ficha con foto | Todas las etiquetas de la ficha visibles y foto real de cada categoría | **Rediseño anti-apelmazamiento:** buscador separado y `minWidth="105"` en etiquetas |
| **5. Inventario / Insumos** | Controlar existencias, mermas y entradas | Propietaria | Clic en `📦 Inventario / Insumos` | Izquierda: stock y formulario de movimiento; derecha: Kardex | Botón rojo `⚠️ Alertas` y badge global legible en encabezado | Integrado directamente con stock mínimo y movimientos POS |
| **6. Reportes PDF** | Generar los 14 reportes JasperReports | Administradora | Clic en `📊 Reportes PDF` | Lista vertical de reportes a la izquierda; filtros y bitácora a la derecha | Log en vivo con ruta exacta del PDF exportado | Incluye el Ticket PDF actualizado con **TOTAL DEL PEDIDO** |
| **7. Asistente IA (Ollama)** | Consultar tendencias y estrategia con LLM local | Propietaria | Clic en `🤖 Asistente IA` | Selector de modelo Ollama arriba, 4 accesos rápidos y chat inferior | Estado `⏳ Pensando con Ollama...` / `🟢 Listo` sin congelar UI | Contexto en vivo con los nuevos precios calibrados |

*(Nota: El módulo operativo de Cancelaciones fue retirado del menú lateral en v2.0 para mantener una interfaz más limpia y fiel al flujo sobre pedido de la repostería).*

### 5.3 Pruebas de Usabilidad (3 Usuarios)
1. **Usuario 1 — Mary (Propietaria real de Mary's Desserts, entrevista grabada):** Detectó tipografía pequeña y pestañas ocultas; solicitó calculadora de costeo de recetas, gráfica mensual y tendencias navideñas con IA. Todas sus observaciones se reflejaron en la v1 y se perfeccionaron en v2.
2. **Usuario 2 — Compañera de equipo (evaluación funcional):** Validó la pantalla de Login (`admin`/`1234`), confirmó que los precios (toppings \$15–\$30) y las fotos reales coinciden con un negocio real y verificó el cálculo en Costeo de Recetas con el menú de 24 ingredientes.
3. **Usuario 3 — Evaluador externo (prueba de caja negra):** Validó que el encabezado superior ya no recorta los KPIs, que la Ficha del Postre en Catálogo muestra todas las etiquetas legibles y que el Ticket PDF imprime claramente el **TOTAL DEL PEDIDO**.

---

## Capítulo 6. Arquitectura del Sistema

### 6.1 Arquitectura MVC (Estándar del Curso)
* **Modelo (`Modelo/`):** Clases de acceso a datos del profesor (`ConexionBD`, `Conexion_Access`, `BaseDatos`), jerarquía de entidades POO (`IRegistrable` → `EntidadBase` → `Producto`, `Categoria`, `Subcategoria`, `Proveedor`, `Cliente`, `Pedido`, `DetallePedido`, `MovimientoInventario`, `Devolucion`, `IngredienteReceta`) y jerarquía de reportes (`IReporteable` → `ReporteBase` → `ReporteInventario`, `ReporteVentas`, `ReporteDevoluciones`, `ReporteEjecutivo`).
* **Vista (`Vista/`):** `Login.fxml`, `Vista.fxml`, `estilos.css`, `logo_marys_desserts.png` y 14 plantillas `.jrxml` en `reportes/`.
* **Controlador (`Controlador/`):** Separación estricta entre controladores pasivos (`Clogin.java` y `Cvista.java`, exclusivamente `@FXML` y `getters`) y el controlador activo (`ControladorPrincipal.java`), más el lanzador `CMarysDesserts.java`.

### 6.2 Modelo de Base de Datos (`MarysDesserts.accdb`)
```mermaid
erDiagram
    CATEGORIAS ||--o{ SUBCATEGORIAS : contiene
    CATEGORIAS ||--o{ PRODUCTOS : clasifica
    SUBCATEGORIAS ||--o{ PRODUCTOS : agrupa
    PROVEEDORES ||--o{ PRODUCTOS : surte
    CLIENTES ||--o{ PEDIDOS : realiza
    PEDIDOS ||--o{ DETALLE_PEDIDO : incluye
    PRODUCTOS ||--o{ DETALLE_PEDIDO : vendido_en
    PRODUCTOS ||--o{ MOVIMIENTOS_INVENTARIO : registra
    PEDIDOS ||--o{ DEVOLUCIONES : genera
    DEVOLUCIONES ||--o{ DETALLE_DEVOLUCION : detalla
    PRODUCTOS ||--o{ DETALLE_DEVOLUCION : devuelto_en
```

### 6.3 Estructura de Proyectos (Java y Rust)
```text
PuntoVentaMarysDesserts/                      # Proyecto principal Java 21 + JavaFX 21
├── MarysDesserts.accdb                       # BD Access (20 cat, 40 subcat, 401 postres, precios reales)
├── pom.xml                                   # Maven (Java 21, JavaFX 21, UCanAccess, JasperReports)
├── imagenes/                                 # 401 PNG con 20 fotografías reales por categoría
├── reportes/                                 # 14 plantillas .jrxml (incluye ticket_venta.jrxml con Total)
├── rust_modulo/                              # Módulo de inventario en Rust (CLI)
├── documentacion/                            # SRS ISO v1/v2, Manual de Usuario, Guion, Guía y Video MP4
└── src/main/java/
    ├── module-info.java
    └── Principal/PuntoVentaMarysDesserts/
        ├── Ejecutor.java
        ├── CMarysDesserts.java               # Arranque con Login -> Ventana Principal
        ├── Controlador/ (Clogin.java, Cvista.java, ControladorPrincipal.java)
        ├── Librerias/ (ListCrud.java, GeneradorBaseDatosAccess.java, MotorInteligenciaReposteria.java)
        ├── Modelo/ (ConexionBD, Conexion_Access, BaseDatos, Entidades POO, Reportes)
        └── Vista/ (Login.fxml, Vista.fxml, estilos.css, logo_marys_desserts.png)

PuntoVentaMarysDesserts_Rust/                 # Réplica completa nativa en Rust 2021
├── Cargo.toml                                # eframe/egui 0.29, serde_json, ureq, chrono
├── MarysDesserts_db.json                     # Persistencia local equivalente (20 cat, 400 productos)
├── Ejecutar_POS_Rust.bat                     # Lanzador directo del ejecutable compilado
└── src/ (main.rs, models.rs, db.rs, reports.rs, ai.rs)
```

---

## Capítulo 7. Evidencia de Inteligencia Artificial

### 7.1 Prompts Utilizados durante el Desarrollo y Refinamiento
1. *"Quiero empezar un nuevo proyecto con la estructura de mi profesor (Eclipse, Maven, JavaFX, MVC, Access) cumpliendo la rúbrica del Proyecto Integrador Final."*
2. *"Cambia el tema completo al emprendimiento Mary's Desserts (@marys.dssrts), recrea su logotipo y arma la maqueta funcional para la entrevista."*
3. *"Analiza el video de la entrevista con la dueña y aplica sus mejoras: tipografía grande, menú lateral, calculadora de costeo de recetas, calendario con gráfica mensual e IA local con Ollama."*
4. *"Agrega fotografías reales por categoría, inicio de sesión con admin/1234, elimina cancelaciones, haz que el ticket muestre el total del pedido, ajusta los precios (toppings \$20–\$30 máximo), agrega un menú de ingredientes básicos en costeo de recetas y mejora el espaciado del catálogo y encabezado."*
5. *"Arma también el proyecto completo equivalente en Rust en una carpeta aparte respetando la original."*

### 7.2 Código Generado y Correcciones Técnicas Documentadas
Durante la integración y pruebas reales en Eclipse (Java 21) y Cargo (Rust 1.100.1) se detectaron y resolvieron incidencias clave:
* **Corrección 1 — Escape de expresiones FXML (`Vista.fxml`):** `text="$0.00"` provocaba `javafx.fxml.LoadException: Invalid path`; se corrigió escapando como `text="\$0.00"`. Asimismo, `text="@marys.dssrts..."` era interpretado por `FXMLLoader` como ruta de recurso (`file:/C:/...`), resolviéndose al anteponer texto (`Instagram: @marys.dssrts · Repostería Artesanal`).
* **Corrección 2 — Permiso JPMS para Ollama (`module-info.java`):** Se agregó `requires java.net.http;` para habilitar `HttpClient` hacia `localhost:11434`.
* **Corrección 3 — Compatibilidad JPMS de JasperReports (`pom.xml`):** Se excluyó `xml-apis` de `jasperreports` para evitar conflictos de paquetes divididos en Java 21.
* **Corrección 4 — Orden XSD en `ticket_venta.jrxml`:** Al añadir la banda `<summary>` para imprimir el **TOTAL DEL PEDIDO**, JasperReports arrojó `SAXParseException (cvc-complex-type.2.4.a)` por colocarla antes de `<pageFooter>`. Se reubicó `<summary>` después de `</pageFooter>` conforme al esquema oficial `jasperreport.xsd`.
* **Corrección 5 — Enlazador nativo de Rust en Windows:** Al no contar con `link.exe` de Visual Studio MSVC, se configuró el toolchain `stable-x86_64-pc-windows-gnu` junto con WinLibs MinGW-w64 y persistencia pura en Rust (`serde_json`), compilando limpiamente a un binario nativo de `13.94 MB`.

### 7.3 Análisis de los Resultados
La combinación de IA generativa, validación humana con la propietaria real y pruebas directas en Eclipse y Windows permitió iterar rápidamente desde la maqueta inicial hasta una versión 2.0 pulida, con precios realistas, fotografías reales, login funcional, ticket completo con total y doble implementación (Java + Rust).

---

## Capítulo 8. Evidencia de Conversión de Java a Rust

### 8.1 Alcance de la Conversión
Además del módulo de inventario en consola (`rust_modulo/src/main.rs`), se construyó la **aplicación completa de escritorio en Rust** (`PuntoVentaMarysDesserts_Rust`, ejecutable `punto_venta_marys_desserts.exe` de `13.94 MB`) usando `eframe`/`egui 0.29`, persistencia JSON (`MarysDesserts_db.json`), generación de 14 reportes PDF y cliente Ollama HTTP (`ureq`).

### 8.2 Extracto Comparativo (Java vs. Rust — Movimiento de Inventario)
**Java (`ControladorPrincipal.java`):**
```java
int stockAnt = sel.getStock();
int stockNuevo = "ENTRADA".equals(tipo) ? stockAnt + cant
        : ("SALIDA".equals(tipo) ? Math.max(0, stockAnt - cant) : cant);
```

**Rust (`rust_modulo/src/main.rs`):**
```rust
let stock_nuevo = match tipo {
    TipoMovimiento::Entrada => stock_anterior + cantidad,
    TipoMovimiento::Salida => {
        if cantidad > stock_anterior {
            return Err(format!("Stock insuficiente para {}. Disponible: {}", sku, stock_anterior));
        }
        stock_anterior - cantidad
    }
    TipoMovimiento::Ajuste => cantidad,
};
```

### 8.3 Comparación Técnica y Reflexión
| Criterio | Java 21 (POS Mary's Desserts) | Rust 2021 (`PuntoVentaMarysDesserts_Rust`) |
| :--- | :--- | :--- |
| Interfaz gráfica | JavaFX 21 + FXML + CSS | `eframe` / `egui` 0.29 (modo inmediato nativo) |
| Persistencia | Microsoft Access (`.accdb`) vía UCanAccess JDBC | JSON local (`serde` / `serde_json`) |
| Gestión de memoria | Garbage Collector (JVM) | Ownership & Borrowing en compilación (sin GC) |
| Manejo de errores | Excepciones (`try/catch`) | `Result<T, E>` obligatorio |
| Nulidad | Referencias `null` permitidas | `Option<T>` elimina `NullPointerException` |
| Distribución | Requiere JRE 21 + dependencias Maven | Un solo ejecutable nativo `.exe` (`13.94 MB`) |

**Reflexión:** Java 21 con JavaFX, Access JDBC y JasperReports ofrece gran productividad para sistemas empresariales con reportes formales y arquitectura MVC; Rust destaca por su seguridad de memoria en tiempo de compilación, ausencia de máquina virtual y distribución en un único binario nativo ultrarrápido.

---

## Capítulo 9. Conclusiones
La versión 2.0 del **Sistema de Punto de Venta Inteligente para Mary's Desserts** consolida un producto de software completo, realista y listo para operar: protege el acceso mediante inicio de sesión (`admin`/`1234`), muestra fotografías reales y precios acordes al mercado mexicano, agiliza el costeo de postres mediante un menú de 24 ingredientes básicos, emite tickets PDF formales con el **TOTAL DEL PEDIDO**, ofrece gráficas mensuales e Inteligencia Artificial local con Ollama, y se respalda con una réplica nativa compilada en Rust bajo estándares ISO/IEC/IEEE 29148 e ISO/IEC 25010.
