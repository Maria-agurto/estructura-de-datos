package grupo1;

import grupo1.estructuras.arbol.ArbolRojoNegro;
import grupo1.estructuras.hash.TablaHash;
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
import java.util.ArrayList;

public class LogiMarket {

    public static void main(String[] args) {
        TemaLogiMarket.aplicar();

        // 1. Instanciar una sola vez las estructuras compartidas
        ArbolRojoNegro arbolProductos = new ArbolRojoNegro();
        TablaHash<String, Usuario> tablaUsuarios = new TablaHash<>();
        TablaHash<String, Pedido> tablaPedidos = new TablaHash<>(100);

        // [INTEGRACION - DANIELA] Instanciar MapaCiudad / Grafo usando ArchivoMapa
        // [INTEGRACION - MARIA] Instanciar MaxHeap, Pila, ServicioPedidos y ServicioDespacho

        // 2. Carga inicial de archivos .txt desde data/
        ArrayList<String> avisosCarga = new ArrayList<>();
        avisosCarga.addAll(ArchivoUsuarios.cargar(tablaUsuarios));
        avisosCarga.addAll(ArchivoProductos.cargar(arbolProductos));
        // [INTEGRACION - DANIELA] avisosCarga.addAll(ArchivoMapa.cargar(...));
        // [INTEGRACION - MARIA] avisosCarga.addAll(ArchivoPedidos.cargar(tablaPedidos, ...));

        // 3. Abrir interfaz Swing en el hilo de eventos (EDT)
        SwingUtilities.invokeLater(() -> {
            if (!avisosCarga.isEmpty()) {
                StringBuilder sb = new StringBuilder("Avisos durante la carga inicial:\n");
                for (String aviso : avisosCarga) {
                    sb.append("- ").append(aviso).append("\n");
                }
                JOptionPane.showMessageDialog(null, sb.toString(),
                        "Carga inicial", JOptionPane.WARNING_MESSAGE);
            }

            // [INTEGRACION - DANIELA] Instanciar PanelInventario (ya existe en grupo1.ui.swing)
            JPanel panelInventario = null;

            // [INTEGRACION - MARIA] Instanciar PanelPedidos cuando lo suba al repositorio
            JPanel panelPedidos = null;

            // [INTEGRACION - MARIA / DANIELA] Conectar aqui ServicioDespacho + Ruta
            PanelDespacho.AccionesDespacho adaptadorDespacho = null;

            VentanaPrincipal ventana = new VentanaPrincipal(
                    tablaUsuarios,
                    tablaPedidos,
                    panelInventario,
                    panelPedidos,
                    adaptadorDespacho,
                    puedeEliminar -> {
                        // [INTEGRACION - DANIELA] Llamar al metodo de PanelInventario para habilitar/ocultar eliminar
                    },
                    () -> guardarTodoAlCerrar(arbolProductos, tablaPedidos)
            );

            ventana.setVisible(true);
        });
    }

    private static void guardarTodoAlCerrar(ArbolRojoNegro arbolProductos, TablaHash<String, Pedido> tablaPedidos) {
        ArrayList<String> erroresGuardado = new ArrayList<>();

        // [INTEGRACION - DANIELA] Invocar ArchivoProductos.guardar(arbolProductos) y capturar IOException
        // [INTEGRACION - MARIA] Invocar ArchivoPedidos.guardar(tablaPedidos) y capturar IOException

        if (!erroresGuardado.isEmpty()) {
            StringBuilder sb = new StringBuilder("Ocurrieron errores al guardar los datos:\n");
            for (String err : erroresGuardado) {
                sb.append("- ").append(err).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString(),
                    "Error de persistencia", JOptionPane.ERROR_MESSAGE);
        }
    }
}
