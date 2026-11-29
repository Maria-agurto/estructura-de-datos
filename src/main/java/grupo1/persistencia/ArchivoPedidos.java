package grupo1.persistencia;

import grupo1.estructuras.hash.TablaHash;
import grupo1.estructuras.cola.MaxHeap;
import grupo1.modelo.EstadoPedido;
import grupo1.modelo.ItemPedido;
import grupo1.modelo.Pedido;
import grupo1.modelo.TipoEnvio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Lectura y escritura de data/pedidos.txt (UTF-8, separador '|', lineas '#' = comentario).
 *
 * Formato (diccionario, seccion 5):
 *   codigo|cliente|idNodoDestino|tipoEnvio|estado|puntaje|secuencia|vendedor|repartidor|fechaRegistro|items
 *   items = idProducto:cantidad,idProducto:cantidad      repartidor = "-" si aun no se asigna
 *
 * Ampliacion compatible: se acepta un campo 12 opcional, tiempoEstimadoMin ("-" si es nulo),
 * para que el tiempo calculado por Dijkstra sobreviva entre sesiones (lo necesita el rastreo).
 * Los archivos de 11 campos del diccionario se leen sin problema.
 *
 * Importante: cargar() NO toca el stock del arbol; el stock ya se descontó cuando se
 * registro el pedido y vive en productos.txt.
 */
public class ArchivoPedidos {
    public static final String RUTA_POR_DEFECTO = "data/pedidos.txt";
    private static final String VACIO = "-";

    private final Path path;
    private long siguienteSecuencia = 1;

    public ArchivoPedidos() {
        this(Path.of(RUTA_POR_DEFECTO));
    }

    public ArchivoPedidos(Path path) {
        this.path = path;
    }

    /** Siguiente secuencia libre = mayor secuencia cargada + 1 (1 si no hay pedidos). */
    public long getSiguienteSecuencia() {
        return siguienteSecuencia;
    }

    /**
     * Inserta todos los pedidos validos en la tabla hash y solo los EN_COLA en el heap.
     * Una linea invalida no detiene la carga: se informa en la lista devuelta.
     * Al terminar, getSiguienteSecuencia() queda listo para generar PED-XXXX sin colisiones.
     */
    public ArrayList<String> cargar(TablaHash<String, Pedido> tabla, MaxHeap heap) {
        ArrayList<String> errores = new ArrayList<>();
        long maxSecuencia = 0;

        if (!Files.exists(path)) {
            siguienteSecuencia = 1;   // primera ejecucion: no hay pedidos previos
            return errores;
        }

        try (BufferedReader lector = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea;
            int numeroLinea = 0;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (numeroLinea == 1 && !linea.isEmpty() && linea.charAt(0) == '\uFEFF') {
                    linea = linea.substring(1);   // BOM que agregan algunos editores
                }
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                try {
                    Pedido pedido = convertirLinea(linea);
                    if (tabla.buscar(pedido.getCodigo()) != null) {
                        throw new IllegalArgumentException("el código " + pedido.getCodigo() + " está repetido");
                    }
                    tabla.insertar(pedido.getCodigo(), pedido);
                    if (pedido.getEstado() == EstadoPedido.EN_COLA) {
                        heap.insertar(pedido);   // misma referencia que la tabla hash
                    }
                    if (pedido.getSecuencia() > maxSecuencia) {
                        maxSecuencia = pedido.getSecuencia();
                    }
                } catch (IllegalArgumentException | DateTimeException e) {
                    errores.add("Línea " + numeroLinea + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            errores.add("No se pudo leer " + path + ": " + e.getMessage());
        }
        siguienteSecuencia = maxSecuencia + 1;
        return errores;
    }

    /**
     * Recorre la tabla hash y sobrescribe el archivo (ordenado por secuencia).
     * Escribe primero a un temporal y luego lo mueve, para no dejar el archivo a medias si falla.
     * Devuelve la lista de errores (vacia si todo salio bien).
     */
    public ArrayList<String> guardar(TablaHash<String, Pedido> tabla) {
        ArrayList<String> errores = new ArrayList<>();
        ArrayList<Pedido> pedidos = tabla.obtenerValores();
        ordenarPorSecuencia(pedidos);

        Path temporal = Path.of(path.toString() + ".tmp");
        try {
            Path carpeta = path.toAbsolutePath().getParent();
            if (carpeta != null) {
                Files.createDirectories(carpeta);
            }
            try (BufferedWriter escritor = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
                escritor.write("# codigo|cliente|idNodoDestino|tipoEnvio|estado|puntaje|secuencia|vendedor|repartidor|fechaRegistro|items|tiempoEstimadoMin");
                escritor.newLine();
                for (Pedido p : pedidos) {
                    escritor.write(convertirPedido(p));
                    escritor.newLine();
                }
            }
            Files.move(temporal, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            errores.add("No se pudo guardar " + path + ": " + e.getMessage());
        }
        return errores;
    }

    // ---------- conversion linea <-> Pedido ----------

    private static Pedido convertirLinea(String linea) {
        String[] c = linea.split("\\|", -1);
        if (c.length != 11 && c.length != 12) {
            throw new IllegalArgumentException("se esperaban 11 campos (o 12 con tiempo estimado) y hay " + c.length);
        }
        try {
            String codigo = c[0].trim();
            String cliente = c[1].trim();
            int idNodoDestino = Integer.parseInt(c[2].trim());
            TipoEnvio tipoEnvio = parsearTipoEnvio(c[3]);
            EstadoPedido estado = parsearEstado(c[4]);
            int puntaje = Integer.parseInt(c[5].trim());
            long secuencia = Long.parseLong(c[6].trim());
            String vendedor = c[7].trim();
            String repartidor = esVacio(c[8]) ? null : c[8].trim();
            LocalDateTime fecha = LocalDateTime.parse(c[9].trim());
            ArrayList<ItemPedido> items = parsearItems(c[10]);
            Integer tiempo = null;
            if (c.length == 12 && !esVacio(c[11])) {
                tiempo = Integer.valueOf(c[11].trim());
            }
            // El constructor del Pedido valida cada campo (cliente, vendedor, items, etc.).
            return new Pedido(codigo, cliente, idNodoDestino, tipoEnvio, puntaje, secuencia,
                    items, estado, vendedor, repartidor, fecha, tiempo);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("un campo numérico (nodo, puntaje, secuencia, cantidad o tiempo) no es válido");
        }
    }

    private static String convertirPedido(Pedido p) {
        StringBuilder items = new StringBuilder();
        for (ItemPedido item : p.getItems()) {
            if (items.length() > 0) {
                items.append(',');
            }
            items.append(item.getIdProducto()).append(':').append(item.getCantidad());
        }
        String repartidor = (p.getRepartidor() == null || p.getRepartidor().trim().isEmpty())
                ? VACIO : limpiar(p.getRepartidor());
        String tiempo = p.getTiempoEstimadoMin() == null ? VACIO : String.valueOf(p.getTiempoEstimadoMin());

        return p.getCodigo() + "|" + limpiar(p.getCliente()) + "|" + p.getIdNodoDestino() + "|"
                + p.getTipoEnvio() + "|" + p.getEstado() + "|" + p.getPuntaje() + "|"
                + p.getSecuencia() + "|" + limpiar(p.getVendedor()) + "|" + repartidor + "|"
                + p.getFechaRegistro().withNano(0) + "|" + items + "|" + tiempo;
    }

    private static ArrayList<ItemPedido> parsearItems(String texto) {
        ArrayList<ItemPedido> items = new ArrayList<>();
        String t = texto.trim();
        if (t.isEmpty() || t.equals(VACIO)) {
            return items;   // el Pedido rechazara una lista vacia con un mensaje claro
        }
        for (String par : t.split(",")) {
            String[] partes = par.trim().split(":");
            if (partes.length != 2) {
                throw new IllegalArgumentException("ítem mal formado: '" + par.trim() + "' (use idProducto:cantidad)");
            }
            items.add(new ItemPedido(Integer.parseInt(partes[0].trim()), Integer.parseInt(partes[1].trim())));
        }
        return items;
    }

    private static TipoEnvio parsearTipoEnvio(String texto) {
        try {
            return TipoEnvio.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("tipo de envío desconocido: '" + texto.trim() + "'");
        }
    }

    private static EstadoPedido parsearEstado(String texto) {
        try {
            return EstadoPedido.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("estado desconocido: '" + texto.trim() + "'");
        }
    }

    private static boolean esVacio(String texto) {
        String t = texto.trim();
        return t.isEmpty() || t.equals(VACIO);
    }

    // Defensa: un '|' o un salto de linea dentro de un texto romperia el formato del archivo.
    private static String limpiar(String texto) {
        return texto.replace('|', '/').replace('\r', ' ').replace('\n', ' ');
    }

    // Insercion directa: suficiente para la cantidad de pedidos y no usa utilidades externas.
    private static void ordenarPorSecuencia(ArrayList<Pedido> lista) {
        for (int i = 1; i < lista.size(); i++) {
            Pedido actual = lista.get(i);
            int j = i - 1;
            while (j >= 0 && lista.get(j).getSecuencia() > actual.getSecuencia()) {
                lista.set(j + 1, lista.get(j));
                j--;
            }
            lista.set(j + 1, actual);
        }
    }
}
