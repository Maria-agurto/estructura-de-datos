package grupo1.ui.swing;

import grupo1.estructuras.grafo.Dijkstra;
import grupo1.estructuras.grafo.Grafo;
import grupo1.estructuras.hash.TablaHash;
import grupo1.modelo.EstadoPedido;
import grupo1.modelo.MapaCiudad;
import grupo1.modelo.Pedido;
import grupo1.modelo.Ruta;
import grupo1.modelo.Usuario;
import grupo1.servicio.ServicioDespacho;

import java.util.ArrayList;
import java.util.List;

public class AdaptadorDespacho implements PanelDespacho.AccionesDespacho {

    private final ServicioDespacho servicio;
    private final TablaHash<String, Pedido> tablaPedidos;
    private final Grafo grafo;

    public AdaptadorDespacho(ServicioDespacho servicio, TablaHash<String, Pedido> tablaPedidos, Grafo grafo) {
        this.servicio = servicio;
        this.tablaPedidos = tablaPedidos;
        this.grafo = grafo;
    }

    @Override
    public PanelDespacho.ResultadoDespacho solicitarSiguientePedido(Usuario repartidor) {
        // Un solo paquete por viaje: si ya tiene uno ASIGNADO (por ejemplo tras reabrir el programa), se retoma
        Pedido pendiente = buscarAsignado(repartidor.getUsername());
        if (pendiente != null) {
            Ruta ruta = Dijkstra.calcular(grafo, MapaCiudad.ALMACEN, pendiente.getIdNodoDestino());
            if (ruta == null) {
                return error("El pedido " + pendiente.getCodigo() + " ya está asignado a usted, pero su destino "
                        + "no tiene ruta disponible.");
            }
            return convertir(pendiente, ruta);
        }
        try {
            ServicioDespacho.ResultadoDespacho r = servicio.asignarSiguientePedido(repartidor.getUsername());
            return convertir(r.getPedido(), r.getRuta());
        } catch (IllegalStateException e) {
            if (!(e instanceof ServicioDespacho.DestinoInalcanzableException)
                    && e.getMessage() != null && e.getMessage().startsWith("No hay pedidos en cola")) {
                return null;   // el panel muestra "No hay pedidos pendientes"
            }
            return error(e.getMessage());
        } catch (IllegalArgumentException e) {
            return error(e.getMessage());
        }
    }

    @Override
    public boolean confirmarEntrega(String codigoPedido, Usuario repartidor) {
        Pedido pedido = tablaPedidos.buscar(codigoPedido);
        if (pedido == null) {
            return false;
        }
        boolean esDuenio = repartidor != null && repartidor.getUsername().equals(pedido.getRepartidor());
        if (!esDuenio && (repartidor == null || !repartidor.esAdministrador())) {
            return false;
        }
        try {
            servicio.confirmarEntrega(codigoPedido);
            return true;
        } catch (IllegalArgumentException | IllegalStateException e) {
            return false;
        }
    }

    private Pedido buscarAsignado(String username) {
        for (Pedido p : tablaPedidos.obtenerValores()) {
            if (p.getEstado() == EstadoPedido.ASIGNADO && username.equals(p.getRepartidor())) {
                return p;
            }
        }
        return null;
    }

    private PanelDespacho.ResultadoDespacho convertir(Pedido pedido, Ruta ruta) {
        List<PanelDespacho.TramoRuta> tramos = new ArrayList<>();
        for (int i = 1; i < ruta.getCantidadNodos(); i++) {
            tramos.add(new PanelDespacho.TramoRuta(i,
                    grafo.getNombre(ruta.getNodo(i - 1)),
                    grafo.getNombre(ruta.getNodo(i)),
                    ruta.getTiempoTramo(i)));
        }
        return new PanelDespacho.ResultadoDespacho(pedido, tramos, ruta.getTiempoTotal(), null);
    }

    private PanelDespacho.ResultadoDespacho error(String mensaje) {
        return new PanelDespacho.ResultadoDespacho(null, null, 0, mensaje);
    }
}
