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
}
