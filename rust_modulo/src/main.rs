//! Módulo de Gestión de Inventario y Horneado convertido de Java a Rust
//! Proyecto Integrador: Mary's Desserts (@marys.dssrts)

use std::fmt;

#[derive(Debug, Clone)]
pub enum TipoMovimiento {
    Entrada,
    Salida,
    Ajuste,
}

impl fmt::Display for TipoMovimiento {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            TipoMovimiento::Entrada => write!(f, "ENTRADA"),
            TipoMovimiento::Salida => write!(f, "SALIDA"),
            TipoMovimiento::Ajuste => write!(f, "AJUSTE"),
        }
    }
}

#[derive(Debug, Clone)]
pub struct PostreInventario {
    pub codigo_sku: String,
    pub nombre_producto: String,
    pub precio_unitario: f64,
    pub stock: u32,
    pub stock_minimo: u32,
    pub activo: bool,
}

impl PostreInventario {
    pub fn estado_stock(&self) -> &'static str {
        if self.stock == 0 {
            "AGOTADO"
        } else if self.stock <= self.stock_minimo {
            "BAJO STOCK"
        } else {
            "DISPONIBLE"
        }
    }

    pub fn valor_inventario(&self) -> f64 {
        self.precio_unitario * (self.stock as f64)
    }

    pub fn cantidad_horneado_sugerida(&self) -> u32 {
        if self.stock <= self.stock_minimo {
            (self.stock_minimo * 2).saturating_sub(self.stock)
        } else {
            0
        }
    }
}

#[derive(Debug)]
pub struct Movimiento {
    pub sku: String,
    pub tipo: TipoMovimiento,
    pub cantidad: u32,
    pub stock_anterior: u32,
    pub stock_nuevo: u32,
    pub motivo: String,
}

pub struct GestorInventario {
    pub productos: Vec<PostreInventario>,
    pub kardex: Vec<Movimiento>,
}

impl GestorInventario {
    pub fn new() -> Self {
        Self { productos: Vec::new(), kardex: Vec::new() }
    }

    pub fn agregar_producto(&mut self, postre: PostreInventario) {
        self.productos.push(postre);
    }

    pub fn aplicar_movimiento(
        &mut self,
        sku: &str,
        tipo: TipoMovimiento,
        cantidad: u32,
        motivo: &str,
    ) -> Result<(), String> {
        let prod = self
            .productos
            .iter_mut()
            .find(|p| p.codigo_sku == sku && p.activo)
            .ok_or_else(|| format!("Postre con SKU '{}' no encontrado o inactivo.", sku))?;

        let stock_anterior = prod.stock;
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

        prod.stock = stock_nuevo;
        self.kardex.push(Movimiento {
            sku: sku.to_string(),
            tipo,
            cantidad,
            stock_anterior,
            stock_nuevo,
            motivo: motivo.to_string(),
        });
        Ok(())
    }

    pub fn obtener_alertas_bajo_stock(&self) -> Vec<&PostreInventario> {
        self.productos.iter().filter(|p| p.activo && p.stock <= p.stock_minimo).collect()
    }

    pub fn valor_total_inventario(&self) -> f64 {
        self.productos.iter().filter(|p| p.activo).map(|p| p.valor_inventario()).sum()
    }
}

fn main() {
    let mut gestor = GestorInventario::new();
    gestor.agregar_producto(PostreInventario {
        codigo_sku: "ROL-001".to_string(),
        nombre_producto: "Rol de Canela con Brownie y Chocolate".to_string(),
        precio_unitario: 85.0,
        stock: 14,
        stock_minimo: 6,
        activo: true,
    });
    gestor.agregar_producto(PostreInventario {
        codigo_sku: "PAS-001".to_string(),
        nombre_producto: "Cheesecake Entero Tortuga Chocolate y Nuez".to_string(),
        precio_unitario: 680.0,
        stock: 4,
        stock_minimo: 5,
        activo: true,
    });

    if let Err(e) = gestor.aplicar_movimiento("ROL-001", TipoMovimiento::Salida, 10, "Pedidos Instagram") {
        eprintln!("Error: {}", e);
    }

    println!("=== INVENTARIO MARY'S DESSERTS (MÓDULO RUST) ===");
    println!("Valor total del inventario: ${:.2} MXN", gestor.valor_total_inventario());
    println!("\nAlertas de bajo stock / horneado sugerido:");
    for a in gestor.obtener_alertas_bajo_stock() {
        println!(
            "  • {} - {} | Stock: {} (Mín: {}) [{}] -> Hornear: {} pzas",
            a.codigo_sku, a.nombre_producto, a.stock, a.stock_minimo, a.estado_stock(), a.cantidad_horneado_sugerida()
        );
    }
}
