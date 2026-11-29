package grupo1.estructuras.hash;

import java.util.ArrayList;

public class TablaHash<K, V> {

    private static class NodoHash<K, V> {
        final K clave;
        V valor;
        NodoHash<K, V> siguiente;

        NodoHash(K clave, V valor) {
            this.clave = clave;
            this.valor = valor;
        }
    }

    private static final int CAPACIDAD_INICIAL_DEFECTO = 32;
    private static final double FACTOR_CARGA_MAXIMO = 0.75;

    private NodoHash<K, V>[] cubetas;
    private int capacidad;
    private int tamanio;

    public TablaHash() {
        this(CAPACIDAD_INICIAL_DEFECTO);
    }

    @SuppressWarnings("unchecked")
    public TablaHash(int capacidadInicial) {
        this.capacidad = Math.max(8, capacidadInicial);
        this.cubetas = (NodoHash<K, V>[]) new NodoHash[this.capacidad];
        this.tamanio = 0;
    }

    private int calcularIndice(K clave, int cap) {
        return Math.floorMod(clave.hashCode(), cap);
    }

    public void insertar(K clave, V valor) {
        if (clave == null) {
            throw new IllegalArgumentException("La clave no puede ser nula.");
        }

        if ((double) (tamanio + 1) / capacidad > FACTOR_CARGA_MAXIMO) {
            redimensionar(capacidad * 2);
        }

        int indice = calcularIndice(clave, capacidad);
        NodoHash<K, V> actual = cubetas[indice];

        while (actual != null) {
            if (actual.clave.equals(clave)) {
                actual.valor = valor;
                return;
            }
            actual = actual.siguiente;
        }

        NodoHash<K, V> nuevo = new NodoHash<>(clave, valor);
        nuevo.siguiente = cubetas[indice];
        cubetas[indice] = nuevo;
        tamanio++;
    }

    public V buscar(K clave) {
        if (clave == null) {
            return null;
        }
        int indice = calcularIndice(clave, capacidad);
        NodoHash<K, V> actual = cubetas[indice];

        while (actual != null) {
            if (actual.clave.equals(clave)) {
                return actual.valor;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public V eliminar(K clave) {
        if (clave == null) {
            return null;
        }
        int indice = calcularIndice(clave, capacidad);
        NodoHash<K, V> actual = cubetas[indice];
        NodoHash<K, V> anterior = null;

        while (actual != null) {
            if (actual.clave.equals(clave)) {
                if (anterior == null) {
                    cubetas[indice] = actual.siguiente;
                } else {
                    anterior.siguiente = actual.siguiente;
                }
                tamanio--;
                return actual.valor;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return null;
    }

    public boolean contieneClave(K clave) {
        return buscar(clave) != null;
    }

    public int tamanio() {
        return tamanio;
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }

    public ArrayList<V> obtenerValores() {
        ArrayList<V> valores = new ArrayList<>(tamanio);
        for (int i = 0; i < capacidad; i++) {
            NodoHash<K, V> actual = cubetas[i];
            while (actual != null) {
                valores.add(actual.valor);
                actual = actual.siguiente;
            }
        }
        return valores;
    }

    public ArrayList<K> obtenerClaves() {
        ArrayList<K> claves = new ArrayList<>(tamanio);
        for (int i = 0; i < capacidad; i++) {
            NodoHash<K, V> actual = cubetas[i];
            while (actual != null) {
                claves.add(actual.clave);
                actual = actual.siguiente;
            }
        }
        return claves;
    }

    @SuppressWarnings("unchecked")
    private void redimensionar(int nuevaCapacidad) {
        NodoHash<K, V>[] nuevasCubetas = (NodoHash<K, V>[]) new NodoHash[nuevaCapacidad];
        for (int i = 0; i < capacidad; i++) {
            NodoHash<K, V> actual = cubetas[i];
            while (actual != null) {
                NodoHash<K, V> siguiente = actual.siguiente;
                int nuevoIndice = calcularIndice(actual.clave, nuevaCapacidad);
                actual.siguiente = nuevasCubetas[nuevoIndice];
                nuevasCubetas[nuevoIndice] = actual;
                actual = siguiente;
            }
        }
        this.cubetas = nuevasCubetas;
        this.capacidad = nuevaCapacidad;
    }
}
