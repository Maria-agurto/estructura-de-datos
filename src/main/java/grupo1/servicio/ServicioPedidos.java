package grupo1.servicio;

import grupo1.estructuras.hash.TablaHash;
import grupo1.estructuras.arbol.ArbolRojoNegro;
import grupo1.estructuras.cola.MaxHeap;
import grupo1.estructuras.cola.Pila;
import grupo1.estructuras.grafo.Grafo;
import grupo1.modelo.Accion;
import grupo1.modelo.EstadoPedido;
import grupo1.modelo.ItemPedido;
import grupo1.modelo.MapaCiudad;
import grupo1.modelo.Pedido;
import grupo1.modelo.Producto;
import grupo1.modelo.TipoAccion;
import grupo1.modelo.TipoEnvio;

import java.util.ArrayList;

/**
 * Logica de negocio de pedidos (sin Scanner ni System.out), reutilizable desde Swing.
 * Todas las estructuras se reciben por el constructor: son las MISMAS instancias que usa
 * el resto de la aplicacion (nunca se crean copias aqui).
 *
 * Errores: los datos invalidos lanzan IllegalArgumentException; las operaciones que no se
 * pueden realizar por el estado del sistema (por ejemplo RN-07) lanzan IllegalStateException.
 * En ambos casos el mensaje esta listo para mostrarse al usuario.
 */
public class ServicioPedidos {
    public static final int PUNTAJE_EXPRESS = 50;
    public static final int PUNTAJE_ESTANDAR = 10;

    private final ArbolRojoNegro arbol;
    private final TablaHash<String, Pedido> tablaPedidos;
    private final MaxHeap heap;
    private final Pila pila;
    private final Grafo grafo;
    private long siguienteSecuencia;

    /**
     * @param siguienteSecuencia valor devuelto por ArchivoPedidos.getSiguienteSecuencia()
     *                           (1 si no hay pedidos previos).
     */
    public ServicioPedidos(ArbolRojoNegro arbol, TablaHash<String, Pedido> tablaPedidos,
                           MaxHeap heap, Pila pila, Grafo grafo, long siguienteSecuencia) {
        if (arbol == null || tablaPedidos == null || heap == null || pila == null || grafo == null) {
            throw new IllegalArgumentException("Las estructuras compartidas no pueden ser nulas");
        }
        if (siguienteSecuencia < 1) {
            throw new IllegalArgumentException("La secuencia inicial debe ser al menos 1");
        }
        this.arbol = arbol;
        this.tablaPedidos = tablaPedidos;
        this.heap = heap;
        this.pila = pila;
        this.grafo = grafo;
        this.siguienteSecuencia = siguienteSecuencia;
    }

    // ------------------------------------------------------------------
    // Registrar pedido
    // ------------------------------------------------------------------

    /**
     * Registra un pedido nuevo EN_COLA. Orden de operaciones (diccionario, seccion 7):
     * validar todo -> descontar stock -> TablaHash.insertar -> MaxHeap.insertar -> Pila.push.
     * Si algo falla antes de descontar, no se modifica nada (RN-04).
     *
     * @return el pedido creado (la misma referencia que quedo en hash y heap)
     */
    public Pedido registrarPedido(String cliente, int idNodoDestino, TipoEnvio tipoEnvio,
                                  ArrayList<ItemPedido> items, String vendedor) {
        // 1. validaciones de datos
        if (cliente == null || cliente.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        if (cliente.indexOf('|') >= 0 || cliente.indexOf('\n') >= 0 || cliente.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("El nombre del cliente no puede contener '|' ni saltos de línea.");
        }
        if (tipoEnvio == null) {
            throw new IllegalArgumentException("Debe elegir el tipo de envío.");
        }
        if (vendedor == null || vendedor.trim().isEmpty()) {
            throw new IllegalArgumentException("No hay un vendedor identificado para registrar el pedido.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un producto.");
        }
        if (!grafo.existeNodo(idNodoDestino)) {
            throw new IllegalArgumentException("El destino " + idNodoDestino + " no existe en el mapa.");
        }
        if (idNodoDestino == MapaCiudad.ALMACEN) {
            throw new IllegalArgumentException("El destino debe ser un punto de entrega (el nodo "
                    + MapaCiudad.ALMACEN + " es el almacén).");
        }

        // 2. juntar lineas repetidas del mismo producto y comprobar stock de TODOS los items
        ArrayList<ItemPedido> consolidados = consolidar(items);
        for (ItemPedido item : consolidados) {
            Producto p = arbol.buscar(item.getIdProducto());
            if (p == null) {
                throw new IllegalArgumentException("No existe un producto con el id " + item.getIdProducto() + ".");
            }
            if (p.getStock() < item.getCantidad()) {
                throw new IllegalArgumentException("Stock insuficiente para \"" + p.getNombre()
                        + "\": disponible " + p.getStock() + ", solicitado " + item.getCantidad() + ".");
            }
        }

        // 3. crear el pedido ANTES de tocar el stock: su constructor valida los datos
        int puntaje = (tipoEnvio == TipoEnvio.EXPRESS) ? PUNTAJE_EXPRESS : PUNTAJE_ESTANDAR;
        long secuencia = siguienteSecuencia;
        String codigo = String.format("PED-%04d", secuencia);
        if (tablaPedidos.buscar(codigo) != null) {
            throw new IllegalStateException("El código " + codigo + " ya existe; revise la secuencia inicial.");
        }
        Pedido pedido = new Pedido(codigo, cliente, idNodoDestino, tipoEnvio, puntaje,
                secuencia, copiarItems(consolidados), vendedor);

        // 4. descontar stock (ya validado; el rollback es solo una red de seguridad)
        descontarConRollback(consolidados);

        // 5. hash -> heap -> pila
        tablaPedidos.insertar(codigo, pedido);
        heap.insertar(pedido);
        pila.push(new Accion(TipoAccion.REGISTRO_PEDIDO, codigo, copiarItems(consolidados)));
        siguienteSecuencia++;
        return pedido;
    }

    // ------------------------------------------------------------------
    // Deshacer
    // ------------------------------------------------------------------

    /**
     * Deshace el ultimo registro de pedido (RN-07: solo si el pedido sigue EN_COLA).
     * Si no se puede, lanza IllegalStateException SIN hacer pop().
     *
     * @return el pedido anulado
     */
    public Pedido deshacerUltimaAccion() {
        Accion accion = pila.peek();
        if (accion == null) {
            throw new IllegalStateException("No hay acciones para deshacer.");
        }
        Pedido pedido = tablaPedidos.buscar(accion.getCodigoPedido());
        if (pedido == null) {
            throw new IllegalStateException("No se encontró el pedido " + accion.getCodigoPedido() + ".");
        }
        // RN-07
        if (pedido.getEstado() != EstadoPedido.EN_COLA) {
            throw new IllegalStateException("No se puede deshacer: el pedido " + pedido.getCodigo()
                    + " ya está " + pedido.getEstado() + ".");
        }
        if (!heap.eliminar(pedido.getCodigo())) {
            throw new IllegalStateException("No se encontró el pedido " + pedido.getCodigo()
                    + " en la cola de despacho.");
        }
        // el stock se repone una sola vez, con los items guardados en la accion
        for (ItemPedido item : accion.getItems()) {
            arbol.reponerStock(item.getIdProducto(), item.getCantidad());
        }
        pedido.setEstado(EstadoPedido.ANULADO);
        pila.pop();
        return pedido;
    }

    // ------------------------------------------------------------------
    // Consultas (alimentan las tablas de la interfaz)
    // ------------------------------------------------------------------

    /** Pedidos EN_COLA en orden de despacho: mayor puntaje primero, luego menor secuencia (RN-06). */
    public ArrayList<Pedido> listarPendientes() {
        ArrayList<Pedido> lista = new ArrayList<>();
        for (Pedido p : tablaPedidos.obtenerValores()) {
            if (p.getEstado() == EstadoPedido.EN_COLA) {
                lista.add(p);
            }
        }
        ordenar(lista, true);
        return lista;
    }

    /** Todos los pedidos (cualquier estado), el mas reciente primero. */
    public ArrayList<Pedido> listarHistorial() {
        ArrayList<Pedido> lista = tablaPedidos.obtenerValores();
        ordenar(lista, false);
        return lista;
    }

    /** Busqueda por codigo en O(1); null si no existe. */
    public Pedido buscarPedido(String codigo) {
        if (codigo == null) {
            return null;
        }
        return tablaPedidos.buscar(codigo.trim());
    }

    /** Pedido que saldria primero en el despacho, sin extraerlo; null si la cola esta vacia. */
    public Pedido verPedidoMasUrgente() {
        return heap.verMax();
    }

    public int getCantidadEnCola() {
        return heap.getTamano();
    }

    /** Ultima accion deshacible (sin quitarla); null si la pila esta vacia. */
    public Accion verUltimaAccion() {
        return pila.peek();
    }

    public boolean hayAccionesParaDeshacer() {
        return !pila.estaVacia();
    }

    /** true si algun pedido EN_COLA o ASIGNADO contiene el producto (impide eliminarlo del inventario). */
    public boolean tienePedidoActivo(int idProducto) {
        for (Pedido p : tablaPedidos.obtenerValores()) {
            if (p.getEstado() != EstadoPedido.EN_COLA && p.getEstado() != EstadoPedido.ASIGNADO) {
                continue;
            }
            for (ItemPedido item : p.getItems()) {
                if (item.getIdProducto() == idProducto) {
                    return true;
                }
            }
        }
        return false;
    }

    public long getSiguienteSecuencia() {
        return siguienteSecuencia;
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    private ArrayList<ItemPedido> consolidar(ArrayList<ItemPedido> items) {
        ArrayList<ItemPedido> resultado = new ArrayList<>();
        for (ItemPedido item : items) {
            if (item == null) {
                throw new IllegalArgumentException("El pedido contiene una línea vacía.");
            }
            boolean encontrado = false;
            for (ItemPedido existente : resultado) {
                if (existente.getIdProducto() == item.getIdProducto()) {
                    existente.setCantidad(existente.getCantidad() + item.getCantidad());
                    encontrado = true;
                    break;
                }
            }
            if (!encontrado) {
                resultado.add(new ItemPedido(item.getIdProducto(), item.getCantidad()));
            }
        }
        return resultado;
    }

    private void descontarConRollback(ArrayList<ItemPedido> items) {
        ArrayList<ItemPedido> descontados = new ArrayList<>();
        try {
            for (ItemPedido item : items) {
                arbol.descontarStock(item.getIdProducto(), item.getCantidad());
                descontados.add(item);
            }
        } catch (IllegalArgumentException e) {
            for (ItemPedido d : descontados) {
                arbol.reponerStock(d.getIdProducto(), d.getCantidad());
            }
            throw e;
        }
    }

    private ArrayList<ItemPedido> copiarItems(ArrayList<ItemPedido> items) {
        ArrayList<ItemPedido> copia = new ArrayList<>();
        for (ItemPedido item : items) {
            copia.add(new ItemPedido(item.getIdProducto(), item.getCantidad()));
        }
        return copia;
    }

    // Insercion directa. porPrioridad: puntaje desc + secuencia asc; si no, secuencia desc.
    private void ordenar(ArrayList<Pedido> lista, boolean porPrioridad) {
        for (int i = 1; i < lista.size(); i++) {
            Pedido actual = lista.get(i);
            int j = i - 1;
            while (j >= 0 && debeIrDespues(lista.get(j), actual, porPrioridad)) {
                lista.set(j + 1, lista.get(j));
                j--;
            }
            lista.set(j + 1, actual);
        }
    }

    // true si 'a' (ya colocado) debe quedar despues de 'b'
    private boolean debeIrDespues(Pedido a, Pedido b, boolean porPrioridad) {
        if (!porPrioridad) {
            return a.getSecuencia() < b.getSecuencia();
        }
        if (a.getPuntaje() != b.getPuntaje()) {
            return a.getPuntaje() < b.getPuntaje();
        }
        return a.getSecuencia() > b.getSecuencia();
    }
}

