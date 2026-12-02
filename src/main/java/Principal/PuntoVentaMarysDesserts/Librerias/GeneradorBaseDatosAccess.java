package Principal.PuntoVentaMarysDesserts.Librerias;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Generador de la base de datos Access (MarysDesserts.accdb), logotipo oficial recreado
 * de Mary's Desserts (@marys.dssrts) y 400 imágenes de catálogo de repostería artesanal.
 */
public class GeneradorBaseDatosAccess {

    private static final String RUTA_BD = "MarysDesserts.accdb";
    private static final String DIR_IMAGENES = "imagenes";
    private static final String RUTA_LOGO = "src/main/java/Principal/PuntoVentaMarysDesserts/Vista/logo_marys_desserts.png";

    private static final String[][] CATEGORIAS = {
        {"Roles de Canela", "Roles esponjosos recién horneados con glaseado de queso crema y toppings", "ROL", "#7B1818", "#FBE9E7"},
        {"Muffins Rellenos", "Muffins caseros con chispas de chocolate y rellenos cremosos de Nutella", "MUF", "#5D4037", "#EFEBE9"},
        {"Cheesecakes en Rebanada", "Rebanadas individuales en domo triangular con coberturas artesanales", "CHE", "#6A1B4D", "#FCE4EC"},
        {"Pays y Tartaletas", "Mini pays de nuez y pays horneados con base crujiente de mantequilla", "PAY", "#8D4E1F", "#FFF3E0"},
        {"Chunky Cookies", "Galletas gruesas estilo NY empacadas individualmente con sello Mary's", "COO", "#4E342E", "#EFEBE9"},
        {"Galletas Glaseadas", "Galletas de mantequilla decoradas a mano con royal icing", "GAL", "#C2185B", "#FCE4EC"},
        {"Besos de Nuez y Polvorones", "Clásicos bocados de nuez espolvoreados con azúcar glass", "BES", "#795548", "#F5F0EB"},
        {"Pasteles Enteros", "Pasteles y cheesecakes completos sobre pedido para celebraciones", "PAS", "#7B1818", "#FFEBEE"},
        {"Brownies y Blondies", "Cuadros húmedos de chocolate semiamargo con toppings gourmet", "BRO", "#3E2723", "#D7CCC8"},
        {"Cupcakes Artesanales", "Cupcakes esponjosos con betún de mantequilla y relleno", "CUP", "#AD1457", "#FCE4EC"},
        {"Flan y Postres Fríos", "Flan napolitano, carlotas, tiramisú y postres refrigerados", "FLA", "#BF6900", "#FFF8E1"},
        {"Cajas de Regalo y Mixtos", "Cajas degustación con selección de los postres favoritos de Mary's", "CAJ", "#880E4F", "#F8BBD0"},
        {"Mesas de Postres", "Paquetes de mini postres para eventos, bodas y cumpleaños", "MES", "#6D4C41", "#EFEBE9"},
        {"Panqués y Panadería", "Panqués caseros de plátano, nuez, limón y marmoleado", "PNQ", "#A15C28", "#FFF3E0"},
        {"Postres de Temporada", "Ediciones especiales de San Valentín, Día de las Madres y Navidad", "TEM", "#9E1B32", "#FFEBEE"},
        {"Línea Sin Azúcar y Fit", "Postres horneados con endulzante natural y harinas integrales", "FIT", "#2E7D32", "#E8F5E9"},
        {"Donas y Bollería", "Donas glaseadas, berlinesas rellenas y trenzas dulces", "DON", "#B7410E", "#FBE9E7"},
        {"Bebidas y Café", "Café frío, chocolate caliente, matcha y malteadas artesanales", "BEB", "#4E342E", "#EFEBE9"},
        {"Toppings y Salsas Extras", "Porciones extra de Nutella, cajeta, zarzamora y crema batida", "TOP", "#7B1818", "#FCE4EC"},
        {"Empaques y Tarjetas", "Cajas decoradas con sticker Mary's, domos, listones y dedicatorias", "EMP", "#546E7A", "#ECEFF1"}
    };

    private static final String[][] SUBCATEGORIAS = {
        {"Roles Clásicos Glaseados", "Roles Especiales con Brownie y Toppings"},
        {"Muffins de Nutella y Chocolate", "Muffins Frutales y Vainilla"},
        {"Cheesecakes Frutos Rojos", "Cheesecakes Chocolate y Caramelo"},
        {"Mini Pays de Nuez", "Pays de Queso y Limón"},
        {"Chunky Cookies Clásicas", "Chunky Cookies Rellenas Gourmet"},
        {"Corazones y Edición Amor", "Diseños de Temporada y Eventos"},
        {"Besos de Nuez Tradicionales", "Polvorones y Sabores Especiales"},
        {"Cheesecakes Enteros", "Pasteles de Chocolate y Red Velvet"},
        {"Brownie Fudge Clásico", "Brownies Especiales con Toppings"},
        {"Cupcakes Clásicos", "Cupcakes Rellenos Gourmet"},
        {"Flan y Pays Fríos", "Vasos Tiramisú y Carlota"},
        {"Cajas Degustación 4-6 pzas", "Cajas Fiesta 12 pzas"},
        {"Mini Postres Eventos", "Paquetes Cumpleaños"},
        {"Panqué de Plátano y Nuez", "Panqué Limón y Mármol"},
        {"Colección San Valentín y Madres", "Colección Otoño y Navidad"},
        {"Galletas y Muffins Fit", "Pays Bajos en Azúcar"},
        {"Donas Glaseadas", "Berlinesas y Trenzas"},
        {"Café y Bebidas Frías", "Chocolate Caliente y Malteadas"},
        {"Salsas y Untables", "Frutos Secos y Coberturas"},
        {"Cajas y Domos con Sticker", "Velas y Tarjetas de Regalo"}
    };

    private static final String[] VARIANTES = {
        "Clásico", "Especial Mary's", "Nutella", "Chocolate Belga", "Zarzamora",
        "Nuez Caramelizada", "Cajeta", "Red Velvet", "Vainilla Bourbon", "Lotus Biscoff"
    };

    private static final String[] PRESENTACIONES = {"Individual", "Rebanada", "Paquete 3", "Caja 6 pzas", "Entero"};

    public static void main(String[] args) throws Exception {
        String baseDir = args.length > 0 ? args[0] : ".";
        File bdFile = new File(baseDir, RUTA_BD);
        if (bdFile.exists()) {
            bdFile.delete();
        }
        File imgDir = new File(baseDir, DIR_IMAGENES);
        if (!imgDir.exists()) {
            imgDir.mkdirs();
        }
        File logoFile = new File(baseDir, RUTA_LOGO);
        if (logoFile.getParentFile() != null && !logoFile.getParentFile().exists()) {
            logoFile.getParentFile().mkdirs();
        }

        generarLogoMarys(logoFile);
        System.out.println("✅ Logotipo Mary's Desserts generado en: " + logoFile.getAbsolutePath());

        String url = "jdbc:ucanaccess://" + bdFile.getAbsolutePath() + ";newDatabaseVersion=V2010";
        try (Connection conn = DriverManager.getConnection(url)) {
            crearTablas(conn);
            poblarDatos(conn, imgDir);
            System.out.println("✅ Base de datos MarysDesserts.accdb creada y poblada exitosamente.");
        }
    }

    private static void crearTablas(Connection conn) throws Exception {
        try (Statement st = conn.createStatement()) {
            st.execute("""
                CREATE TABLE categorias (
                    id_categoria COUNTER PRIMARY KEY,
                    nombre_categoria VARCHAR(80) NOT NULL,
                    descripcion VARCHAR(220)
                )
            """);
            st.execute("""
                CREATE TABLE subcategorias (
                    id_subcategoria COUNTER PRIMARY KEY,
                    id_categoria INTEGER NOT NULL,
                    nombre_subcategoria VARCHAR(80) NOT NULL,
                    descripcion VARCHAR(220)
                )
            """);
            st.execute("""
                CREATE TABLE proveedores (
                    id_proveedor COUNTER PRIMARY KEY,
                    nombre_empresa VARCHAR(100) NOT NULL,
                    nombre_contacto VARCHAR(80) NOT NULL,
                    telefono VARCHAR(20) NOT NULL,
                    correo VARCHAR(100) NOT NULL,
                    ciudad VARCHAR(60) NOT NULL
                )
            """);
            st.execute("""
                CREATE TABLE productos (
                    id_producto COUNTER PRIMARY KEY,
                    codigo_sku VARCHAR(25) NOT NULL,
                    nombre_producto VARCHAR(120) NOT NULL,
                    presentacion VARCHAR(35) NOT NULL,
                    precio_unitario DOUBLE NOT NULL,
                    stock INTEGER NOT NULL,
                    stock_minimo INTEGER NOT NULL,
                    id_categoria INTEGER NOT NULL,
                    id_subcategoria INTEGER NOT NULL,
                    id_proveedor INTEGER NOT NULL,
                    ruta_imagen VARCHAR(255) NOT NULL,
                    activo INTEGER NOT NULL,
                    descripcion VARCHAR(255)
                )
            """);
            st.execute("""
                CREATE TABLE clientes (
                    id_cliente COUNTER PRIMARY KEY,
                    nombre VARCHAR(50) NOT NULL,
                    apellido VARCHAR(50) NOT NULL,
                    correo VARCHAR(100) NOT NULL,
                    telefono VARCHAR(20),
                    ciudad VARCHAR(60) NOT NULL,
                    fecha_registro VARCHAR(20) NOT NULL
                )
            """);
            st.execute("""
                CREATE TABLE pedidos (
                    id_pedido COUNTER PRIMARY KEY,
                    folio_ticket VARCHAR(30) NOT NULL,
                    id_cliente INTEGER NOT NULL,
                    fecha_pedido VARCHAR(20) NOT NULL,
                    fecha_entrega VARCHAR(20) NOT NULL,
                    estado VARCHAR(25) NOT NULL,
                    metodo_pago VARCHAR(30) NOT NULL,
                    notas_pedido VARCHAR(220),
                    subtotal DOUBLE NOT NULL,
                    descuento DOUBLE NOT NULL,
                    impuesto DOUBLE NOT NULL,
                    total DOUBLE NOT NULL
                )
            """);
            st.execute("""
                CREATE TABLE detalle_pedido (
                    id_detalle COUNTER PRIMARY KEY,
                    id_pedido INTEGER NOT NULL,
                    id_producto INTEGER NOT NULL,
                    cantidad INTEGER NOT NULL,
                    precio_venta DOUBLE NOT NULL
                )
            """);
            st.execute("""
                CREATE TABLE movimientos_inventario (
                    id_movimiento COUNTER PRIMARY KEY,
                    id_producto INTEGER NOT NULL,
                    tipo_movimiento VARCHAR(20) NOT NULL,
                    cantidad INTEGER NOT NULL,
                    stock_anterior INTEGER NOT NULL,
                    stock_nuevo INTEGER NOT NULL,
                    motivo VARCHAR(200) NOT NULL,
                    fecha_movimiento VARCHAR(25) NOT NULL
                )
            """);
            st.execute("""
                CREATE TABLE devoluciones (
                    id_devolucion COUNTER PRIMARY KEY,
                    folio_comprobante VARCHAR(30) NOT NULL,
                    id_pedido INTEGER NOT NULL,
                    fecha_devolucion VARCHAR(20) NOT NULL,
                    tipo_devolucion VARCHAR(20) NOT NULL,
                    motivo VARCHAR(220) NOT NULL,
                    monto_reembolsado DOUBLE NOT NULL
                )
            """);
            st.execute("""
                CREATE TABLE detalle_devolucion (
                    id_detalle_dev COUNTER PRIMARY KEY,
                    id_devolucion INTEGER NOT NULL,
                    id_producto INTEGER NOT NULL,
                    cantidad INTEGER NOT NULL,
                    precio_unitario DOUBLE NOT NULL
                )
            """);
        }
    }

    private static void poblarDatos(Connection conn, File imgDir) throws Exception {
        // 1. Categorías (20) y Subcategorías (40)
        try (PreparedStatement psCat = conn.prepareStatement("INSERT INTO categorias (nombre_categoria, descripcion) VALUES (?, ?)");
             PreparedStatement psSub = conn.prepareStatement("INSERT INTO subcategorias (id_categoria, nombre_subcategoria, descripcion) VALUES (?, ?, ?)")) {
            for (int i = 0; i < CATEGORIAS.length; i++) {
                psCat.setString(1, CATEGORIAS[i][0]);
                psCat.setString(2, CATEGORIAS[i][1]);
                psCat.executeUpdate();
                int idCat = i + 1;
                for (int s = 0; s < 2; s++) {
                    psSub.setInt(1, idCat);
                    psSub.setString(2, SUBCATEGORIAS[i][s]);
                    psSub.setString(3, "Línea artesanal de " + SUBCATEGORIAS[i][s] + " en Mary's Desserts");
                    psSub.executeUpdate();
                }
            }
        }

        // 2. Proveedores de insumos de repostería (6)
        String[][] proveedores = {
            {"Distribuidora de Repostería La Alpina", "Carlos Méndez", "5512345678", "ventas@reposterialaalpina.mx", "Ciudad de México"},
            {"Lácteos y Quesos Crema del Bajío", "Patricia Morales", "4429876543", "pedidos@lacteosbajio.mx", "Querétaro"},
            {"Chocolates y Coberturas Turín/Ferrero MX", "Luis Ramírez", "3314567890", "contacto@chocolatesmx.com", "Guadalajara"},
            {"Frutos Secos y Nuez de Chihuahua", "Ana Sofía Ruiz", "6142345678", "ventas@nueceschihuahua.mx", "Chihuahua"},
            {"Empaques y Domos Cristalinos", "Jorge Herrera", "8118765432", "pedidos@empaquesreposteria.mx", "Monterrey"},
            {"Harinas y Mantequillas Selectas", "Elena Torres", "2223456789", "ventas@harinasselectas.mx", "Puebla"}
        };
        try (PreparedStatement psProv = conn.prepareStatement(
                "INSERT INTO proveedores (nombre_empresa, nombre_contacto, telefono, correo, ciudad) VALUES (?, ?, ?, ?, ?)")) {
            for (String[] p : proveedores) {
                for (int k = 0; k < 5; k++) psProv.setString(k + 1, p[k]);
                psProv.executeUpdate();
            }
        }

        // 3. Productos (400 exactos, encabezados por los productos reales de @marys.dssrts)
        List<Object[]> productos = new ArrayList<>();
        productos.add(new Object[]{"ROL-001", "Rol de Canela con Brownie y Chocolate", "Individual", 85.00, 14, 6, 1, 2, 1, "Rol esponjoso con glaseado de queso crema, trozos de brownie y chocolate"});
        productos.add(new Object[]{"ROL-002", "Rol de Canela Clásico Glaseado", "Individual", 68.00, 18, 6, 1, 1, 1, "Rol tradicional horneado al día con glaseado cremoso de vainilla"});
        productos.add(new Object[]{"MUF-001", "Muffin Chispas de Chocolate Relleno de Nutella", "Individual", 58.00, 20, 8, 2, 3, 3, "Muffin casero con chispas semiamargas y corazón cremoso de Nutella"});
        productos.add(new Object[]{"CHE-001", "Rebanada Cheesecake de Zarzamora y Crema", "Rebanada", 85.00, 10, 6, 3, 5, 2, "Cheesecake cremoso en domo individual con mermelada artesanal de zarzamora"});
        productos.add(new Object[]{"PAY-001", "Mini Pays de Nuez (Charola 6 pzas)", "Caja 6 pzas", 240.00, 8, 5, 4, 7, 4, "Charola con 6 tartaletas individuales de nuez caramelizada"});
        productos.add(new Object[]{"PAY-002", "Rebanada Pay de Queso Horneado", "Rebanada", 75.00, 12, 6, 4, 8, 2, "Rebanada de pay de queso horneado en domo triangular"});
        productos.add(new Object[]{"COO-001", "Chunky Cookie Chispas de Chocolate", "Individual", 48.00, 26, 10, 5, 9, 3, "Galleta estilo NY empacada individualmente con sello Mary's Desserts"});
        productos.add(new Object[]{"GAL-001", "Galletas Glaseadas de Corazón (Paq. 3)", "Paquete 3", 95.00, 15, 6, 6, 11, 6, "Galletas de mantequilla decoradas con glaseado rosa fresa"});
        productos.add(new Object[]{"BES-001", "Besos de Nuez con Azúcar Glass (12 pzas)", "Caja 12 pzas", 165.00, 9, 6, 7, 13, 4, "Charola de besos de nuez artesanales espolvoreados con azúcar glass"});
        productos.add(new Object[]{"PAS-001", "Cheesecake Entero Tortuga Chocolate y Nuez", "Entero", 680.00, 4, 5, 8, 15, 3, "Cheesecake completo decorado con caramelo, chocolate y trozos de brownie"});

        int[] conteoPorCat = new int[20];
        conteoPorCat[0] = 2; // ROL
        conteoPorCat[1] = 1; // MUF
        conteoPorCat[2] = 1; // CHE
        conteoPorCat[3] = 2; // PAY
        conteoPorCat[4] = 1; // COO
        conteoPorCat[5] = 1; // GAL
        conteoPorCat[6] = 1; // BES
        conteoPorCat[7] = 1; // PAS

        for (int c = 0; c < 20; c++) {
            int idCat = c + 1;
            String prefijo = CATEGORIAS[c][2];
            int inicio = conteoPorCat[c] + 1;
            for (int n = inicio; n <= 20; n++) {
                String sku = String.format("%s-%03d", prefijo, n);
                int subIdx = (n <= 10) ? 0 : 1;
                int idSub = (c * 2) + subIdx + 1;
                String subNombre = SUBCATEGORIAS[c][subIdx];
                String variante = VARIANTES[(n - 1) % VARIANTES.length];
                String pres = (c == 7) ? "Entero" : PRESENTACIONES[(n + c) % 4];
                String nombre = subNombre + " " + variante + " #" + n;

                double precioBase;
                if (c == 7) precioBase = 480.0 + ((n % 6) * 55.0);
                else if (c == 11 || c == 12) precioBase = 210.0 + ((n % 5) * 45.0);
                else if (c == 18 || c == 19) precioBase = 20.0 + ((n % 5) * 10.0);
                else precioBase = 45.0 + ((c % 5) * 12.0) + ((n % 6) * 15.0);
                if ("Caja 6 pzas".equals(pres)) precioBase *= 2.4;
                if ("Paquete 3".equals(pres)) precioBase *= 1.6;
                double precio = Math.round(precioBase / 5.0) * 5.0;

                int stockMin = 6 + (n % 4);
                int stock = ((n % 15 == 0) || (c % 5 == 0 && n == 19)) ? Math.max(1, stockMin - 3) : (stockMin + 4 + ((n * 3 + c) % 20));
                int idProv = ((c + n) % proveedores.length) + 1;
                String desc = "Postre artesanal de " + CATEGORIAS[c][0] + " (" + subNombre + "), presentación " + pres + ".";

                productos.add(new Object[]{sku, nombre, pres, precio, stock, stockMin, idCat, idSub, idProv, desc});
            }
        }

        try (PreparedStatement psProd = conn.prepareStatement(
                "INSERT INTO productos (codigo_sku, nombre_producto, presentacion, precio_unitario, stock, stock_minimo, id_categoria, id_subcategoria, id_proveedor, ruta_imagen, activo, descripcion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, ?)")) {
            for (Object[] prod : productos) {
                String sku = (String) prod[0];
                String nombre = (String) prod[1];
                int idCat = (Integer) prod[6];
                String rutaRel = DIR_IMAGENES + "/" + sku + ".png";
                generarImagenPostre(new File(imgDir, sku + ".png"), sku, nombre, CATEGORIAS[idCat - 1][0],
                        Color.decode(CATEGORIAS[idCat - 1][3]), Color.decode(CATEGORIAS[idCat - 1][4]));

                psProd.setString(1, sku);
                psProd.setString(2, nombre);
                psProd.setString(3, (String) prod[2]);
                psProd.setDouble(4, (Double) prod[3]);
                psProd.setInt(5, (Integer) prod[4]);
                psProd.setInt(6, (Integer) prod[5]);
                psProd.setInt(7, idCat);
                psProd.setInt(8, (Integer) prod[7]);
                psProd.setInt(9, (Integer) prod[8]);
                psProd.setString(10, rutaRel);
                psProd.setString(11, (String) prod[9]);
                psProd.executeUpdate();
            }
        }
        System.out.println("✅ Insertados " + productos.size() + " productos y generadas sus 400 imágenes.");

        // 4. Clientes (10)
        String[][] clientes = {
            {"Público", "General (Instagram/Mostrador)", "clientes@marysdesserts.mx", "5500000000", "Local", "2026-01-01"},
            {"Mariana", "Castillo Pérez", "mariana.castillo@correo.com", "5512345678", "Local", "2026-02-14"},
            {"Diego", "Morales Luna", "diego.morales@correo.com", "3398765432", "Local", "2026-03-10"},
            {"Valeria", "Rojas Méndez", "valeria.rojas@correo.com", "8111223344", "Local", "2026-04-05"},
            {"Fernando", "Silva Ortiz", "fernando.silva@correo.com", "5544332211", "Local", "2026-05-19"},
            {"Camila", "Navarro Cruz", "camila.navarro@correo.com", "3322114455", "Local", "2026-06-22"},
            {"Andrés", "Herrera Gómez", "andres.herrera@correo.com", "5577889900", "Local", "2026-07-15"},
            {"Sofía", "Delgado Ríos", "sofia.delgado@correo.com", "4428877665", "Local", "2026-08-18"},
            {"Ricardo", "Vargas León", "ricardo.vargas@correo.com", "8123456789", "Local", "2026-09-20"},
            {"Paola", "Jiménez Soto", "paola.jimenez@correo.com", "5566778899", "Local", "2026-10-12"}
        };
        try (PreparedStatement psCli = conn.prepareStatement(
                "INSERT INTO clientes (nombre, apellido, correo, telefono, ciudad, fecha_registro) VALUES (?, ?, ?, ?, ?, ?)")) {
            for (String[] cli : clientes) {
                for (int k = 0; k < 6; k++) psCli.setString(k + 1, cli[k]);
                psCli.executeUpdate();
            }
        }

        // 5. Pedidos históricos + del día actual (2026-12-02)
        Object[][] pedidosData = {
            {"MD-2026-0001", 2, "2026-10-05", "2026-10-05", "Entregado", "Transferencia", "Pedido por DM Instagram - caja roles", 340.00, 0.00, 54.40, 394.40},
            {"MD-2026-0002", 3, "2026-10-14", "2026-10-15", "Entregado", "Efectivo", "Cheesecake Tortuga cumpleaños", 680.00, 34.00, 103.36, 749.36},
            {"MD-2026-0003", 4, "2026-10-22", "2026-10-22", "Entregado", "Transferencia", "Muffins Nutella + Chunky Cookies", 318.00, 0.00, 50.88, 368.88},
            {"MD-2026-0004", 5, "2026-11-03", "2026-11-04", "Entregado", "Tarjeta", "Charola Mini Pays de Nuez + Besos", 405.00, 0.00, 64.80, 469.80},
            {"MD-2026-0005", 6, "2026-11-11", "2026-11-11", "Entregado", "Efectivo", "Rebanadas cheesecake zarzamora", 255.00, 0.00, 40.80, 295.80},
            {"MD-2026-0006", 7, "2026-11-15", "2026-11-16", "Cancelado", "Transferencia", "Cancelado antes de horneado", 240.00, 0.00, 38.40, 278.40},
            {"MD-2026-0007", 8, "2026-11-21", "2026-11-21", "Entregado", "Transferencia", "Galletas corazón + roles de canela", 446.00, 22.30, 67.79, 491.49},
            {"MD-2026-0008", 9, "2026-11-28", "2026-11-29", "Entregado", "Efectivo", "Cheesecake entero + 4 muffins Nutella", 912.00, 45.60, 138.62, 1005.02},
            {"MD-2026-0009", 1, "2026-12-01", "2026-12-01", "Entregado", "Efectivo", "Venta mostrador tarde", 289.00, 0.00, 46.24, 335.24},
            {"MD-2026-0010", 10, "2026-12-02", "2026-12-02", "Entregado", "Transferencia", "Roles brownie + Cheesecake zarzamora", 340.00, 0.00, 54.40, 394.40},
            {"MD-2026-0011", 2, "2026-12-02", "2026-12-02", "Entregado", "Efectivo", "6 Chunky Cookies + 2 Muffins Nutella", 404.00, 20.20, 61.41, 445.21}
        };
        try (PreparedStatement psPed = conn.prepareStatement(
                "INSERT INTO pedidos (folio_ticket, id_cliente, fecha_pedido, fecha_entrega, estado, metodo_pago, notas_pedido, subtotal, descuento, impuesto, total) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            for (Object[] p : pedidosData) {
                psPed.setString(1, (String) p[0]);
                psPed.setInt(2, (Integer) p[1]);
                psPed.setString(3, (String) p[2]);
                psPed.setString(4, (String) p[3]);
                psPed.setString(5, (String) p[4]);
                psPed.setString(6, (String) p[5]);
                psPed.setString(7, (String) p[6]);
                psPed.setDouble(8, (Double) p[7]);
                psPed.setDouble(9, (Double) p[8]);
                psPed.setDouble(10, (Double) p[9]);
                psPed.setDouble(11, (Double) p[10]);
                psPed.executeUpdate();
            }
        }

        Object[][] detallesData = {
            {1, 1, 2, 85.00}, {1, 2, 2, 68.00}, {1, 7, 1, 34.00},
            {2, 10, 1, 680.00},
            {3, 3, 3, 58.00}, {3, 7, 3, 48.00},
            {4, 5, 1, 240.00}, {4, 9, 1, 165.00},
            {5, 4, 3, 85.00},
            {6, 5, 1, 240.00},
            {7, 8, 2, 95.00}, {7, 1, 2, 85.00}, {7, 2, 1, 86.00},
            {8, 10, 1, 680.00}, {8, 3, 4, 58.00},
            {9, 1, 2, 85.00}, {9, 3, 2, 59.50},
            {10, 1, 2, 85.00}, {10, 4, 2, 85.00},
            {11, 7, 6, 48.00}, {11, 3, 2, 58.00}
        };
        try (PreparedStatement psDet = conn.prepareStatement(
                "INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio_venta) VALUES (?, ?, ?, ?)")) {
            for (Object[] d : detallesData) {
                psDet.setInt(1, (Integer) d[0]);
                psDet.setInt(2, (Integer) d[1]);
                psDet.setInt(3, (Integer) d[2]);
                psDet.setDouble(4, (Double) d[3]);
                psDet.executeUpdate();
            }
        }

        // 6. Movimientos iniciales de inventario
        Object[][] movs = {
            {1, "ENTRADA", 24, 0, 24, "Horneado matutino Roles de Canela con Brownie", "2026-12-01 08:30"},
            {1, "SALIDA", 10, 24, 14, "Ventas por Instagram y mostrador", "2026-12-01 18:00"},
            {3, "ENTRADA", 30, 0, 30, "Horneado lote Muffins Nutella", "2026-12-01 09:00"},
            {4, "AJUSTE", 10, 12, 10, "Merma de 2 rebanadas por frescura", "2026-12-01 20:00"},
            {7, "ENTRADA", 36, 0, 36, "Lote Chunky Cookies empacadas", "2026-12-02 09:15"}
        };
        try (PreparedStatement psMov = conn.prepareStatement(
                "INSERT INTO movimientos_inventario (id_producto, tipo_movimiento, cantidad, stock_anterior, stock_nuevo, motivo, fecha_movimiento) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            for (Object[] m : movs) {
                psMov.setInt(1, (Integer) m[0]);
                psMov.setString(2, (String) m[1]);
                psMov.setInt(3, (Integer) m[2]);
                psMov.setInt(4, (Integer) m[3]);
                psMov.setInt(5, (Integer) m[4]);
                psMov.setString(6, (String) m[5]);
                psMov.setString(7, (String) m[6]);
                psMov.executeUpdate();
            }
        }

        // 7. Devoluciones de ejemplo
        try (PreparedStatement psDev = conn.prepareStatement(
                "INSERT INTO devoluciones (folio_comprobante, id_pedido, fecha_devolucion, tipo_devolucion, motivo, monto_reembolsado) VALUES (?, ?, ?, ?, ?, ?)");
             PreparedStatement psDetDev = conn.prepareStatement(
                "INSERT INTO detalle_devolucion (id_devolucion, id_producto, cantidad, precio_unitario) VALUES (?, ?, ?, ?)")) {
            psDev.setString(1, "DEV-MD-0001");
            psDev.setInt(2, 6);
            psDev.setString(3, "2026-11-16");
            psDev.setString(4, "TOTAL");
            psDev.setString(5, "Cancelación solicitada con 24h de anticipación");
            psDev.setDouble(6, 278.40);
            psDev.executeUpdate();

            psDetDev.setInt(1, 1);
            psDetDev.setInt(2, 5);
            psDetDev.setInt(3, 1);
            psDetDev.setDouble(4, 240.00);
            psDetDev.executeUpdate();

            psDev.setString(1, "DEV-MD-0002");
            psDev.setInt(2, 3);
            psDev.setString(3, "2026-11-22");
            psDev.setString(4, "PARCIAL");
            psDev.setString(5, "Cambio de sabor en 1 Chunky Cookie");
            psDev.setDouble(6, 48.00);
            psDev.executeUpdate();

            psDetDev.setInt(1, 2);
            psDetDev.setInt(2, 7);
            psDetDev.setInt(3, 1);
            psDetDev.setDouble(4, 48.00);
            psDetDev.executeUpdate();
        }
    }

    /**
     * Recrea fielmente el logotipo circular rojo vino de Mary's Desserts (@marys.dssrts)
     * con el rodillo de repostería y tipografía cursiva blanca.
     */
    private static void generarLogoMarys(File destino) throws Exception {
        int size = 220;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Círculo rojo vino profundo (#7B1818)
        g.setPaint(new GradientPaint(0, 0, new Color(139, 30, 36), size, size, new Color(102, 16, 20)));
        g.fillOval(6, 6, size - 12, size - 12);

        // Aro interior crema delicado
        g.setColor(new Color(255, 243, 224, 150));
        g.setStroke(new BasicStroke(2f));
        g.drawOval(14, 14, size - 28, size - 28);

        // Rodillo de amasar estilizado arriba
        g.setColor(new Color(255, 248, 240));
        g.setStroke(new BasicStroke(2.2f));
        g.drawRoundRect(82, 44, 56, 14, 6, 6);
        g.drawRoundRect(68, 48, 14, 6, 4, 4);
        g.drawRoundRect(138, 48, 14, 6, 4, 4);

        // "Mary's" en tipografía cursiva Serif blanca
        g.setColor(Color.WHITE);
        g.setFont(new Font("Serif", Font.BOLD | Font.ITALIC, 48));
        FontMetrics fm = g.getFontMetrics();
        String marys = "Mary's";
        g.drawString(marys, (size - fm.stringWidth(marys)) / 2, 118);

        // Líneas y "DESSERTS"
        g.setColor(new Color(255, 236, 209));
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        fm = g.getFontMetrics();
        String sub = "DESSERTS";
        int sx = (size - fm.stringWidth(sub)) / 2;
        g.drawString(sub, sx, 145);
        g.setStroke(new BasicStroke(1.4f));
        g.drawLine(32, 140, sx - 8, 140);
        g.drawLine(sx + fm.stringWidth(sub) + 8, 140, size - 32, 140);

        // Firma inferior
        g.setFont(new Font("Serif", Font.ITALIC, 11));
        fm = g.getFontMetrics();
        String ig = "@marys.dssrts";
        g.drawString(ig, (size - fm.stringWidth(ig)) / 2, 172);

        g.dispose();
        ImageIO.write(img, "png", destino);
    }

    private static void generarImagenPostre(File destino, String sku, String nombre, String categoria, Color primario, Color secundario) throws Exception {
        int w = 260, h = 200;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setPaint(new GradientPaint(0, 0, secundario, 0, h, new Color(255, 252, 247)));
        g.fillRect(0, 0, w, h);

        // Barra superior vino/categoría
        g.setColor(primario);
        g.fillRect(0, 0, w, 34);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString(sku, 12, 22);
        g.setFont(new Font("Serif", Font.ITALIC, 12));
        g.drawString("Mary's Desserts", 155, 22);

        // Ilustración minimalista de cupcake/postre en el centro
        int cx = w / 2, cy = 100;
        g.setColor(new Color(215, 204, 200));
        g.fillOval(cx - 46, cy + 28, 92, 16); // plato
        g.setColor(new Color(141, 110, 99));
        int[] xs = {cx - 28, cx + 28, cx + 20, cx - 20};
        int[] ys = {cy + 4, cy + 4, cy + 34, cy + 34};
        g.fillPolygon(xs, ys, 4); // capacillo/base
        g.setColor(primario);
        g.fillOval(cx - 32, cy - 22, 64, 34); // domo/betún
        g.fillOval(cx - 20, cy - 34, 40, 24);
        g.setColor(new Color(255, 248, 225));
        g.fillOval(cx - 8, cy - 38, 16, 12); // crema/glaseado
        g.setColor(new Color(183, 28, 28));
        g.fillOval(cx - 5, cy - 44, 10, 10); // cereza

        // Nombre del postre
        g.setColor(new Color(62, 39, 35));
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        String titulo = nombre.length() > 34 ? nombre.substring(0, 31) + "..." : nombre;
        FontMetrics fm = g.getFontMetrics();
        g.drawString(titulo, Math.max(8, (w - fm.stringWidth(titulo)) / 2), 173);

        g.setColor(new Color(121, 85, 72));
        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        String cat = categoria.length() > 36 ? categoria.substring(0, 33) + "..." : categoria;
        fm = g.getFontMetrics();
        g.drawString(cat, Math.max(8, (w - fm.stringWidth(cat)) / 2), 189);

        g.dispose();
        ImageIO.write(img, "png", destino);
    }
}
