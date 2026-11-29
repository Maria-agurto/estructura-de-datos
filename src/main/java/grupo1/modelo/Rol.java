package grupo1.modelo;

public enum Rol {
    ADMINISTRADOR("Administrador"),
    VENDEDOR("Vendedor"),
    REPARTIDOR("Repartidor");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static Rol desdeTexto(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El rol no puede estar vacio.");
        }
        String normalizado = texto.trim().toUpperCase();
        for (Rol r : values()) {
            if (r.name().equals(normalizado)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Rol desconocido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
