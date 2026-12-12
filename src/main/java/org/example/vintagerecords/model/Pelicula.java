package org.example.vintagerecords.model;

public class Pelicula extends Media {

    public static final int DURACION_MINIMA = 30;
    public static final int DURACION_MAXIMA = 600;

    private String director;
    private int duracion;

    public Pelicula(String titulo, int anio, boolean cajaOriginal, int precioCosto,
                    String director, int duracion) throws ValidacionException {
        super(titulo, anio, cajaOriginal, precioCosto);
        setDirector(director);
        setDuracion(duracion);
    }

    public Pelicula() {
    }

    public Pelicula(int id, String titulo, int anio, boolean cajaOriginal, int precioCosto, Estado estado,
                    String director, int duracion) throws ValidacionException {
        super(id, titulo, anio, cajaOriginal, precioCosto, estado);
        setDirector(director);
        setDuracion(duracion);
    }

    @Override
    public String getTipo() {
        return "Película";
    }


    @Override
    public int getIdTipo() {
        return ID_TIPO_PELICULA;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) throws ValidacionException {
        this.director = validarTexto(director, "director");
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) throws ValidacionException {
        if (duracion < DURACION_MINIMA || duracion > DURACION_MAXIMA) {
            throw new ValidacionException("La duración debe estar entre " + DURACION_MINIMA
                    + " y " + DURACION_MAXIMA + " minutos");
        }
        this.duracion = duracion;
    }

    @Override
    public void validarCompleto() throws ValidacionException {
        super.validarCompleto();
        setDirector(director);
        setDuracion(duracion);
    }

    @Override
    public double calcularPrecioBase() {
        return getPrecioCosto() * 1.25;
    }

    @Override
    public double calcularPrecioVenta() {
        double precio = calcularPrecioBase();
        if (isCajaOriginal()) {
            precio = precio * 1.4;
        }
        if (duracion > 120) {
            precio = precio * 1.1;
        }
        return Math.round(precio);
    }
}