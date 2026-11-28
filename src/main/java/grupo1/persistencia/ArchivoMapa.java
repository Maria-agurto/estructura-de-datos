package grupo1.persistencia;

import grupo1.estructuras.grafo.Grafo;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ArchivoMapa {

    public static Grafo cargar() throws IOException {
        Grafo grafo = new Grafo();
        Path path = Path.of("data/mapa.txt");

        int seccion = 0;
        int numeroLinea = 0;

        try (BufferedReader lector = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                linea = linea.trim();

                if (linea.isEmpty()) {
                    continue;
                }

                try {
                    // Identificar la seccion de nodos
                    if (linea.equals("# NODOS") && seccion == 0) {
                        seccion = 1;
                        continue;
                    }

                    // Identificar la seccion de aristas
                    if (linea.equals("# ARISTAS") && seccion == 1) {
                        seccion = 2;
                        continue;
                    }

                    String[] campos = linea.split("\\|", -1);

                    if (seccion == 1) {
                        cargarNodo(grafo, campos);
                    } else if (seccion == 2) {
                        cargarArista(grafo, campos);
                    } else {
                        throw new IllegalArgumentException("Falta la seccion # NODOS");
                    }

                } catch (IllegalArgumentException e) {
                    throw new IOException("mapa.txt, linea " + numeroLinea+ ": " + e.getMessage(), e);
                }
            }
        }

        if (seccion != 2 || !grafo.existeNodo(0)|| grafo.getCantidadAristas() == 0) {
            throw new IOException("El mapa no contiene nodos y aristas validos");
        }
        return grafo;
    }

    private static void cargarNodo(Grafo grafo, String[] campos) {

        if (campos.length != 2) {
            throw new IllegalArgumentException("Se esperaban 2 campos para el nodo");
        }

        int id = Integer.parseInt(campos[0].trim());
        String nombre = campos[1].trim();

        if (id != grafo.getCantidadNodos()) {
            throw new IllegalArgumentException("Los IDs deben ser consecutivos desde 0");
        }

        grafo.agregarNodo(nombre);
    }

    private static void cargarArista(Grafo grafo, String[] campos) {
        if (campos.length != 3) {
            throw new IllegalArgumentException("Se esperaban 3 campos para la arista");
        }

        int origen = Integer.parseInt(campos[0].trim());
        int destino = Integer.parseInt(campos[1].trim());
        int minutos = Integer.parseInt(campos[2].trim());

        grafo.agregarArista(origen, destino, minutos);
    }
}