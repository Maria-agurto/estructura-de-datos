package grupo1;

import grupo1.estructuras.arbol.ArbolRojoNegro;
import grupo1.estructuras.cola.MaxHeap;
import grupo1.estructuras.cola.Pila;
import grupo1.estructuras.grafo.Grafo;
import grupo1.estructuras.hash.TablaHash;
import grupo1.modelo.MapaCiudad;
import grupo1.modelo.Pedido;
import grupo1.modelo.Usuario;
import grupo1.persistencia.ArchivoPedidos;
import grupo1.persistencia.ArchivoProductos;
import grupo1.persistencia.ArchivoUsuarios;
import grupo1.servicio.ServicioDespacho;
import grupo1.servicio.ServicioPedidos;
import grupo1.ui.swing.AdaptadorDespacho;
import grupo1.ui.swing.PanelPedidos;
import grupo1.ui.swing.TemaLogiMarket;
import grupo1.ui.swing.VentanaPrincipal;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.ArrayList;
import java.util.function.Function;
import java.util.function.IntPredicate;

public class LogiMarket {

    public static void main(String[] args) {
        // 1. Aplicar estilo global antes de crear componentes Swing
        TemaLogiMarket.aplicar();

        // 2. Instanciar una sola vez las estructuras compartidas
        ArbolRojoNegro arbolProductos = new ArbolRojoNegro();
        TablaHash<String, Usuario> tablaUsuarios = new TablaHash<>();
        TablaHash<String, Pedido> tablaPedidos = new TablaHash<>(100);

        // Carga del grafo desde TXT mediante el metodo de Daniela
        Grafo grafo = MapaCiudad.crear();

        MaxHeap colaPedidos = new MaxHeap();
        Pila pilaAcciones = new Pila();
        ArchivoPedidos archivoPedidos = new ArchivoPedidos();

        // 3. Carga inicial de archivos .txt
        ArrayList<String> avisosCarga = new ArrayList<>();
        avisosCarga.addAll(ArchivoUsuarios.cargar(tablaUsuarios));

        ArrayList<String> erroresProductos = ArchivoProductos.cargar(arbolProductos);
        boolean cargaProductosSinErrores = erroresProductos.isEmpty();
        avisosCarga.addAll(erroresProductos);

        // Debe cargarse despues de productos: no descuenta stock, solo reconstruye hash y cola (EN_COLA)
        avisosCarga.addAll(archivoPedidos.cargar(tablaPedidos, colaPedidos));

        ServicioPedidos servicioPedidos = new ServicioPedidos(arbolProductos, tablaPedidos, colaPedidos,
                pilaAcciones, grafo, archivoPedidos.getSiguienteSecuencia());
        ServicioDespacho servicioDespacho = new ServicioDespacho(colaPedidos, tablaPedidos, grafo);
        AdaptadorDespacho adaptadorDespacho = new AdaptadorDespacho(servicioDespacho, tablaPedidos, grafo);

        // 4. Abrir interfaz Swing en el hilo de eventos (EDT)
        SwingUtilities.invokeLater(() -> {
            if (!avisosCarga.isEmpty()) {
                StringBuilder sb = new StringBuilder("Avisos durante la carga inicial:\n");
                for (String aviso : avisosCarga) {
                    sb.append("- ").append(aviso).append("\n");
                }
                JOptionPane.showMessageDialog(null, sb.toString(),
                        "Carga inicial", JOptionPane.WARNING_MESSAGE);
            }

            IntPredicate tienePedidoActivo = servicioPedidos::tienePedidoActivo;

            Function<Usuario, JPanel> fabricaPanelPedidos = usuario ->
                    new PanelPedidos(servicioPedidos, arbolProductos, grafo, usuario.getUsername());

            VentanaPrincipal ventana = new VentanaPrincipal(
                    arbolProductos,
                    tablaUsuarios,
                    tablaPedidos,
                    grafo,
                    tienePedidoActivo,
                    fabricaPanelPedidos,
                    adaptadorDespacho,
                    () -> guardarTodoAlCerrar(arbolProductos, cargaProductosSinErrores,
                            tablaPedidos, archivoPedidos)
            );

            ventana.setVisible(true);
        });
    }

    private static void guardarTodoAlCerrar(
            ArbolRojoNegro arbolProductos,
            boolean cargaProductosSinErrores,
            TablaHash<String, Pedido> tablaPedidos,
            ArchivoPedidos archivoPedidos) {

        ArrayList<String> erroresGuardado = new ArrayList<>();

        if (cargaProductosSinErrores) {
            try {
                ArchivoProductos.guardar(arbolProductos);
            } catch (IOException e) {
                erroresGuardado.add("No se pudo guardar el inventario en data/productos.txt: " + e.getMessage());
            }
        } else {
            erroresGuardado.add("No se sobrescribio data/productos.txt porque hubo errores al cargar los datos iniciales.");
        }

        erroresGuardado.addAll(archivoPedidos.guardar(tablaPedidos));

        if (!erroresGuardado.isEmpty()) {
            StringBuilder sb = new StringBuilder("Avisos al guardar datos:\n");
            for (String err : erroresGuardado) {
                sb.append("- ").append(err).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString(),
                    "Persistencia", JOptionPane.WARNING_MESSAGE);
        }
    }
}
