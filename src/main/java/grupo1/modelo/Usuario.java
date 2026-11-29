package grupo1.modelo;

public class Usuario {
    private final String username;
    private final String password;
    private final String nombreCompleto;
    private final Rol rol;

    public Usuario(String username, String password, String nombreCompleto, Rol rol) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("La contrasena es obligatoria.");
        }
        if (rol == null) {
            throw new IllegalArgumentException("El rol es obligatorio.");
        }
        this.username = username.trim();
        this.password = password;
        this.nombreCompleto = (nombreCompleto == null) ? "" : nombreCompleto.trim();
        this.rol = rol;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean validarPassword(String claveIngresada) {
        return claveIngresada != null && this.password.equals(claveIngresada);
    }

    public boolean esAdministrador() {
        return this.rol == Rol.ADMINISTRADOR;
    }

    public boolean esVendedor() {
        return this.rol == Rol.VENDEDOR;
    }

    public boolean esRepartidor() {
        return this.rol == Rol.REPARTIDOR;
    }

    public String aLineaArchivo() {
        return username + ";" + password + ";" + nombreCompleto + ";" + rol.name();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rol.getEtiqueta() + ")";
    }
}
