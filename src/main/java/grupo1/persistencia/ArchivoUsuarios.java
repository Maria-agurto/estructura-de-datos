package grupo1.persistencia;

import grupo1.estructuras.hash.TablaHash;
import grupo1.modelo.Rol;
import grupo1.modelo.Usuario;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class ArchivoUsuarios {

    private static final String RUTA_DEFECTO = "data/usuarios.txt";

    public static ArrayList<String> cargar(TablaHash<String, Usuario> tablaUsuarios) {
        return cargar(tablaUsuarios, RUTA_DEFECTO);
    }

    public static ArrayList<String> cargar(TablaHash<String, Usuario> tablaUsuarios, String ruta) {
        ArrayList<String> avisos = new ArrayList<>();
        File archivo = new File(ruta);

        if (!archivo.exists()) {
            avisos.add("No se encontro el archivo " + ruta + ". Se cargaran usuarios por defecto.");
            cargarUsuariosPorDefecto(tablaUsuarios);
            return avisos;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {

            String linea;
            int numeroLinea = 0;

            while ((linea = br.readLine()) != null) {
                numeroLinea++;
                String limpia = linea.trim();

                if (limpia.isEmpty() || limpia.startsWith("#")) {
                    continue;
                }

                String[] partes = limpia.split(";");
                if (partes.length != 4) {
                    avisos.add("Linea " + numeroLinea + " ignorada: formato invalido (se esperaban 4 campos).");
                    continue;
                }

                try {
                    String username = partes[0].trim();
                    String password = partes[1].trim();
                    String nombre = partes[2].trim();
                    Rol rol = Rol.desdeTexto(partes[3].trim());

                    if (tablaUsuarios.contieneClave(username)) {
                        avisos.add("Linea " + numeroLinea + " ignorada: usuario duplicado (" + username + ").");
                        continue;
                    }

                    tablaUsuarios.insertar(username, new Usuario(username, password, nombre, rol));
                } catch (IllegalArgumentException ex) {
                    avisos.add("Linea " + numeroLinea + " ignorada: " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            avisos.add("Error al leer " + ruta + ": " + ex.getMessage());
        }

        if (tablaUsuarios.estaVacia()) {
            avisos.add("No se cargaron usuarios validos. Se cargaran usuarios por defecto.");
            cargarUsuariosPorDefecto(tablaUsuarios);
        }

        return avisos;
    }

    public static void guardar(TablaHash<String, Usuario> tablaUsuarios) throws IOException {
        guardar(tablaUsuarios, RUTA_DEFECTO);
    }

    public static void guardar(TablaHash<String, Usuario> tablaUsuarios, String ruta) throws IOException {
        File archivo = new File(ruta);
        File carpetaPadre = archivo.getParentFile();
        if (carpetaPadre != null && !carpetaPadre.exists()) {
            carpetaPadre.mkdirs();
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {

            bw.write("# Formato: username;password;nombreCompleto;ROL");
            bw.newLine();

            for (Usuario u : tablaUsuarios.obtenerValores()) {
                bw.write(u.aLineaArchivo());
                bw.newLine();
            }
        }
    }

    private static void cargarUsuariosPorDefecto(TablaHash<String, Usuario> tabla) {
        tabla.insertar("admin", new Usuario("admin", "admin123", "Carlos Mendoza", Rol.ADMINISTRADOR));
        tabla.insertar("vendedor1", new Usuario("vendedor1", "vend123", "Lucia Torres", Rol.VENDEDOR));
        tabla.insertar("repartidor1", new Usuario("repartidor1", "rep123", "Jorge Paredes", Rol.REPARTIDOR));
    }
}
