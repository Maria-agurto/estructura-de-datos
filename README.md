# LogiMarket — Sistema de Gestion Logistica

Aplicacion de escritorio en Java (Maven, Swing y FlatLaf) orientada a la gestion de inventarios, priorizacion de pedidos, despacho con calculo de rutas optimas y rastreo en tiempo real usando estructuras de datos implementadas desde cero en memoria RAM.

## Estructuras de datos implementadas

- **Tabla Hash con encadenamiento:** Autenticacion por roles y rastreo de pedidos en O(1) promedio.
- **Arbol Rojo-Negro y QuickSort:** Gestion del catalogo de productos (CRUD) y listado ordenado.
- **Cola de Prioridad (Max-Heap) y Pila (LIFO):** Triaje de pedidos Express/Estandar y funcion Deshacer.
- **Grafo Dirigido Ponderado y Dijkstra (con Min-Heap):** Calculo de la hoja de ruta de menor tiempo desde el Almacen Central.

## Requisitos

- JDK configurado segun `<maven.compiler.release>` en `pom.xml`.
- Apache Maven 3.8 o superior.

## Ejecucion

1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/Maria-agurto/estructura-de-datos.git](https://github.com/Maria-agurto/estructura-de-datos.git)
   cd estructura-de-datos
