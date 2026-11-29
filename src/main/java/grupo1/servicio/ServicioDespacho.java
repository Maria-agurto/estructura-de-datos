package grupo1.servicio;

import grupo1.estructuras.hash.TablaHash;
import grupo1.estructuras.cola.MaxHeap;
import grupo1.estructuras.grafo.Dijkstra;
import grupo1.estructuras.grafo.Grafo;
import grupo1.modelo.EstadoPedido;
import grupo1.modelo.MapaCiudad;
import grupo1.modelo.Pedido;
import grupo1.modelo.Ruta;

/**
 * Logica de despacho (sin Scanner ni System.out), reutilizable desde Swing.
 * Todas las estructuras se reciben por el constructor: son las MISMAS instancias que usa
 * el resto de la aplicacion (nunca se crean copias aqui).
 *
 * Errores: los datos invalidos lanzan IllegalArgumentException; los problemas de estado
 * (cola vacia, pedido en otro estado, destino inalcanzable) lanzan IllegalStateException
 * (o su subclase DestinoInalcanzableException). El mensaje esta listo para mostrarse al usuario.
 */
public class ServicioDespacho {

    /** El destino del pedido mas urgente no tiene camino desde el almacen. El pedido NO se toca. */
    public static class DestinoInalcanzableException extends IllegalStateException {
        private final String codigoPedido;

        public DestinoInalcanzableException(String codigoPedido, String mensaje) {
            super(mensaje);
            this.codigoPedido = codigoPedido;
        }

        public String getCodigoPedido() {
            return codigoPedido;
        }
    }

    /** Resultado de un despacho exitoso: el pedido ya ASIGNADO y su hoja de ruta. */
    public static class ResultadoDespacho {
        private final Pedido pedido;
        private final Ruta ruta;

        public ResultadoDespacho(Pedido pedido, Ruta ruta) {
            if (pedido == null || ruta == null) {
                throw new IllegalArgumentException("El resultado de despacho necesita pedido y ruta");
            }
            this.pedido = pedido;
            this.ruta = ruta;
        }

        public Pedido getPedido() {
            return pedido;
        }

        public Ruta getRuta() {
            return ruta;
        }

        public int getTiempoTotalMin() {
            return ruta.getTiempoTotal();
        }
    }

    private final MaxHeap heap;
    private final TablaHash<String, Pedido> tablaPedidos;
    private final Grafo grafo;

    public ServicioDespacho(MaxHeap heap, TablaHash<String, Pedido> tablaPedidos, Grafo grafo) {
        if (heap == null || tablaPedidos == null || grafo == null) {
            throw new IllegalArgumentException("Las estructuras compartidas no pueden ser nulas");
        }
        this.heap = heap;
        this.tablaPedidos = tablaPedidos;
        this.grafo = grafo;
    }

    // ------------------------------------------------------------------
    // Asignar (RN-08, RN-09, RN-10)
    // ------------------------------------------------------------------

    /**
     * Asigna al repartidor el pedido mas urgente de la cola (despacho 1 a 1, RN-09).
     * Orden de operaciones: ver el maximo SIN extraerlo -> Dijkstra desde el almacen ->
     * solo si hay camino, extraer del heap y marcar ASIGNADO. Si no hay camino, el pedido
     * sigue EN_COLA y dentro del MaxHeap.
     *
     * @throws IllegalArgumentException      si el username del repartidor esta vacio
     * @throws IllegalStateException         si la cola esta vacia o el heap es inconsistente
     * @throws DestinoInalcanzableException  si no existe camino hacia el destino
     */
    public ResultadoDespacho asignarSiguientePedido(String usernameRepartidor) {
        if (usernameRepartidor == null || usernameRepartidor.trim().isEmpty()) {
            throw new IllegalArgumentException("No hay un repartidor identificado para asignar el pedido.");
        }
        if (heap.estaVacia()) {
            throw new IllegalStateException("No hay pedidos en cola para despachar.");
        }

        Pedido pedido = heap.verMax();
        if (pedido.getEstado() != EstadoPedido.EN_COLA) {
            throw new IllegalStateException("El pedido " + pedido.getCodigo() + " está en la cola pero su estado es "
                    + pedido.getEstado() + "; no se puede asignar.");
        }

        int destino = pedido.getIdNodoDestino();
        if (!grafo.existeNodo(destino)) {
            throw new DestinoInalcanzableException(pedido.getCodigo(), "El destino " + destino + " del pedido "
                    + pedido.getCodigo() + " no existe en el mapa. El pedido sigue en cola.");
        }

        // RN-08: el origen siempre es el almacen; RN-10: el peso de las aristas son minutos
        Ruta ruta = Dijkstra.calcular(grafo, MapaCiudad.ALMACEN, destino);
        if (ruta == null) {
            throw new DestinoInalcanzableException(pedido.getCodigo(), "El destino \"" + grafo.getNombre(destino)
                    + "\" del pedido " + pedido.getCodigo() + " es inalcanzable desde el almacén. "
                    + "El pedido sigue en cola.");
        }

        // Hay ruta valida: recien ahora se saca el pedido del heap
        Pedido extraido = heap.extraerMax();
        if (extraido != pedido) {
            // no deberia ocurrir (nada modifica el heap entre verMax y extraerMax); se revierte por seguridad
            if (extraido != null) {
                heap.insertar(extraido);
            }
            throw new IllegalStateException("La cola cambió durante la asignación. Intente de nuevo.");
        }

        pedido.setEstado(EstadoPedido.ASIGNADO);
        pedido.setRepartidor(usernameRepartidor.trim());
        pedido.setTiempoEstimadoMin(ruta.getTiempoTotal());
        return new ResultadoDespacho(pedido, ruta);
    }

    // ------------------------------------------------------------------
    // Confirmar entrega
    // ------------------------------------------------------------------

    /**
     * Marca como ENTREGADO un pedido ASIGNADO. La busqueda en la tabla hash es O(1).
     *
     * @return el pedido entregado
     * @throws IllegalArgumentException si el codigo esta vacio o no existe
     * @throws IllegalStateException    si el pedido no esta ASIGNADO
     */
    public Pedido confirmarEntrega(String codigoPedido) {
        if (codigoPedido == null || codigoPedido.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del pedido no puede estar vacío.");
        }
        Pedido pedido = tablaPedidos.buscar(codigoPedido.trim());
        if (pedido == null) {
            throw new IllegalArgumentException("No existe un pedido con el código " + codigoPedido.trim() + ".");
        }
        if (pedido.getEstado() != EstadoPedido.ASIGNADO) {
            throw new IllegalStateException("No se puede confirmar la entrega: el pedido " + pedido.getCodigo()
                    + " está " + pedido.getEstado() + " (debe estar ASIGNADO).");
        }
        pedido.setEstado(EstadoPedido.ENTREGADO);
        return pedido;
    }
}
