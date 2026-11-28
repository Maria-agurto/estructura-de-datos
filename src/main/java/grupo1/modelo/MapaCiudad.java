package grupo1.modelo;

import grupo1.estructuras.grafo.Grafo;
import grupo1.persistencia.ArchivoMapa;
import java.io.IOException;

public class MapaCiudad {

    public static final int ALMACEN = 0;

    public static Grafo crear() {

        try {
            return ArchivoMapa.cargar();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar el mapa de la ciudad: "+ e.getMessage(), e);
        }
    }
}