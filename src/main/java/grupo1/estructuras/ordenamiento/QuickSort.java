package grupo1.estructuras.ordenamiento;

import grupo1.modelo.Producto;
import java.util.ArrayList;

public class QuickSort {

    public static void ordenarPorNombre(ArrayList<Producto> lista) {
        quickSort(lista, 0, lista.size() - 1);
    }

    private static void quickSort(ArrayList<Producto> lista,int inicio, int fin) {
        if (inicio < fin) {
            int pivote = particionar(lista, inicio, fin);

            quickSort(lista, inicio, pivote - 1);
            quickSort(lista, pivote + 1, fin);
        }
    }

    private static int particionar(ArrayList<Producto> lista,int inicio, int fin) {
        String pivote = lista.get(fin).getNombre();
        int i = inicio - 1;

        for (int j = inicio; j < fin; j++) {
            if (lista.get(j).getNombre().compareToIgnoreCase(pivote) <= 0) {
                i++;
                intercambiar(lista, i, j);
            }
        }

        intercambiar(lista, i + 1, fin);
        return i + 1;
    }

    private static void intercambiar(ArrayList<Producto> lista,int i, int j) {
        Producto temporal = lista.get(i);
        lista.set(i, lista.get(j));
        lista.set(j, temporal);
    }
}