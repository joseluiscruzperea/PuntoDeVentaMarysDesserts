# Conversión de Módulo de Java a Rust (Mary's Desserts)

## Módulo Seleccionado
**Gestión de Inventario, Kardex de Horneado y Alertas de Bajo Stock**
* Código original Java: `Producto.java`, `MovimientoInventario.java`, `ControladorPrincipal.java` (`aplicarMovimientoInventario`) y `MotorInteligenciaReposteria.java`.
* Código convertido Rust: [`rust_modulo/src/main.rs`](./src/main.rs).

## Comparación Técnica Java 21 vs. Rust 2021

| Aspecto | Java 21 (POS Mary's Desserts) | Rust 2021 (Módulo Convertido) |
| :--- | :--- | :--- |
| **Memoria** | Garbage Collector (JVM) | Ownership y Borrowing sin GC |
| **Errores** | Excepciones (`try/catch`) | `Result<T, E>` verificado en compilación |
| **Nulidad** | `null` posible en referencias | `Option<T>` elimina `NullPointerException` |
| **Modelado** | Herencia (`EntidadBase` -> `Producto`) e interfaces | `struct`, `enum` y `impl` (composición) |
| **Integridad de stock** | `int` con signo (validación manual) | `u32` sin signo + `saturating_sub` |

## Reflexión
Java 21 con JavaFX y JasperReports ofrece gran velocidad de desarrollo para interfaces visuales, reportes PDF y conectividad JDBC a Access; Rust destaca por la seguridad estricta en compilación (evitando stocks negativos o nulos) y el rendimiento nativo sin máquina virtual.
