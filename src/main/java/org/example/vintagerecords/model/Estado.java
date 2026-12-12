package org.example.vintagerecords.model;

public enum Estado {
    ENCARGADO("Encargado"),
    RECIBIDO("Recibido"),
    EN_RESTAURACION("En restauración"),
    EN_VENTA("En venta"),
    VENDIDO("Vendido");

    private final String nombre;

    Estado(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }

    public static Estado fromString(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpio = texto.trim();
        for (Estado estado : Estado.values()) {
            if (estado.nombre.equalsIgnoreCase(limpio) || estado.name().equalsIgnoreCase(limpio)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("No existe un Estado para el valor: " + texto);
    }
}
