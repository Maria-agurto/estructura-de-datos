package grupo1;

import grupo1.estructuras.arbol.ArbolRojoNegro;
import grupo1.estructuras.hash.TablaHash;
import grupo1.modelo.MapaCiudad;
import grupo1.modelo.Pedido;
import grupo1.modelo.Usuario;
import grupo1.persistencia.ArchivoProductos;
import grupo1.persistencia.ArchivoUsuarios;
import grupo1.ui.swing.PanelDespacho;
import grupo1.ui.swing.TemaLogiMarket;
import grupo1.ui.swing.VentanaPrincipal;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.ArrayList;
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
        MapaCiudad mapaCiudad = MapaCiudad.crear();

        // [INTEGRACION - MARIA] Instanciar MaxHeap, Pila, ServicioPedidos y ServicioDespacho

        // 3. Carga inicial de archivos .txt
        ArrayList<String> avisosCarga = new ArrayList<>();
        avisosCarga.addAll(ArchivoUsuarios.cargar(tablaUsuarios));

        ArrayList<String> erroresProductos = ArchivoProductos.cargar(arbolProductos);
        boolean cargaProductosSinErrores = erroresProductos.isEmpty();
        avisosCarga.addAll(erroresProductos);

        // [INTEGRACION - MARIA] avisosCarga.addAll(ArchivoPedidos.cargar(tablaPedidos, ...));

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

            // [INTEGRACION - MARIA] Reemplazar por servicioPedidos::tienePedidoActivo cuando Maria lo suba
            IntPredicate tienePedidoActivo = idProducto -> false;

            // [INTEGRACION - MARIA] Instanciar PanelPedidos cuando lo suba al repositorio
            JPanel panelPedidos = null;

            // [INTEGRACION - MARIA] Conectar aqui ServicioDespacho
            PanelDespacho.AccionesDespacho adaptadorDespacho = null;

            VentanaPrincipal ventana = new VentanaPrincipal(
                    arbolProductos,
                    tablaUsuarios,
                    tablaPedidos,
                    tienePedidoActivo,
                    panelPedidos,
                    adaptadorDespacho,
                    () -> guardarTodoAlCerrar(arbolProductos, cargaProductosSinErrores, tablaPedidos)
            );

            ventana.setVisible(true);
        });
    }

    private static void guardarTodoAlCerrar(
            ArbolRojoNegro arbolProductos,
            boolean cargaProductosSinErrores,
            TablaHash<String, Pedido> tablaPedidos) {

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

        // [INTEGRACION - MARIA] Invocar ArchivoPedidos.guardar(tablaPedidos) y capturar IOException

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
