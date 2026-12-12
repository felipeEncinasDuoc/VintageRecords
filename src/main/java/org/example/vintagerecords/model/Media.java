package org.example.vintagerecords.model;

import java.util.List;

public abstract class Media implements Valorizable {

    public static final int ID_TIPO_PELICULA = 1;
    public static final int ID_TIPO_JUEGO = 2;
    public static final int ID_MINIMO = 10000;
    public static final int ANIO_MINIMO = 1900;
    public static final int ANIO_MAXIMO = 2009;
    public static final int COSTO_MINIMO = 1000;
    public static final int COSTO_MAXIMO = 500000;
    public static final int LARGO_MAXIMO_TEXTO = 100;

    private int id;
    private String titulo;
    private int anio;
    private boolean cajaOriginal;
    private int precioCosto;
    private Estado estado;
    private Encargado encargado;



    public Media(String titulo, int anio, boolean cajaOriginal, int precioCosto) throws ValidacionException {
        setTitulo(titulo);
        setAnio(anio);
        this.cajaOriginal = cajaOriginal;
        setPrecioCosto(precioCosto);
        this.estado = Estado.ENCARGADO;
    }

    public Media(int id, String titulo, int anio, boolean cajaOriginal, int precioCosto, Estado estado)
            throws ValidacionException {
        this(titulo, anio, cajaOriginal, precioCosto);
        setId(id);
        setEstado(estado);
    }

    // Un ítem recién creado siempre parte en el primer estado (regla C6)
    public Media() {
        this.estado = Estado.ENCARGADO;
    }

    public abstract String getTipo();

    public abstract int getIdTipo();

    public int getId() {
        return id;
    }

    public void setId(int id) throws ValidacionException {
        if (this.id != 0) {
            throw new ValidacionException("El identificador no se puede modificar una vez registrado");
        }
        if (id < ID_MINIMO) {
            throw new ValidacionException("El identificador debe ser un número desde " + ID_MINIMO);
        }
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) throws ValidacionException {
        titulo = validarTexto(titulo, "título");
        this.titulo = titulo;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) throws ValidacionException {
        if (anio < ANIO_MINIMO || anio > ANIO_MAXIMO) {
            throw new ValidacionException("El año debe estar entre " + ANIO_MINIMO + " y " + ANIO_MAXIMO);
        }
        this.anio = anio;
    }

    public boolean isCajaOriginal() {
        return cajaOriginal;
    }

    public void setCajaOriginal(boolean cajaOriginal) {
        this.cajaOriginal = cajaOriginal;
    }

    public int getPrecioCosto() {
        return precioCosto;
    }

    public void setPrecioCosto(int precioCosto) throws ValidacionException {
        if (precioCosto < COSTO_MINIMO || precioCosto > COSTO_MAXIMO) {
            throw new ValidacionException("El costo debe estar entre " + COSTO_MINIMO + " y " + COSTO_MAXIMO);
        }
        this.precioCosto = precioCosto;
    }

    public String getEstado() {
        return estado == null ? "" : estado.toString();
    }

    public void setEstado(Estado estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("Debe seleccionar un estado");
        }
        this.estado = estado;
    }

    public Encargado getEncargado() {
        return encargado;
    }

    public void setEncargado(Encargado encargado) throws ValidacionException {
        if (encargado == null) {
            throw new ValidacionException("Debe seleccionar un encargado del producto");
        }
        this.encargado = encargado;
    }

    // Texto para la columna "Encargado" de la tabla
    public String getNombreEncargado() {
        return encargado == null ? "" : encargado.getNombreCompleto();
    }

    // Revisa que el ítem esté completo y válido antes de guardarlo.
    // Sirve para los objetos creados con el constructor vacío, donde algún setter pudo no llamarse.
    public void validarCompleto() throws ValidacionException {
        setTitulo(titulo);
        setAnio(anio);
        setPrecioCosto(precioCosto);
        setEstado(estado);
        setEncargado(encargado);
    }

    public int getPrecioVenta() {
        return (int) calcularPrecioVenta();
    }

    protected static String validarTexto(String texto, String nombreCampo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El " + nombreCampo + " no puede estar vacío");
        }
        texto = texto.trim();
        if (texto.length() > LARGO_MAXIMO_TEXTO) {
            throw new ValidacionException("El " + nombreCampo + " no puede superar los " + LARGO_MAXIMO_TEXTO + " caracteres");
        }
        return texto;
    }
}