package org.example.vintagerecords.model;

public class Encargado {

    public static final int MAX_ITEMS_ACTIVOS = 4;
    public static final int RUN_MINIMO = 1000000;
    public static final int RUN_MAXIMO = 99999999;
    public static final int LARGO_MAXIMO_NOMBRE = 50;

    private int idEncargado;
    private String nombre;
    private String apellido;
    private int run;
    private String dv;
    private String correo;

    public Encargado() {
    }

    public Encargado(String nombre, String apellido, int run, String dv, String correo) throws ValidacionException {
        setNombre(nombre);
        setApellido(apellido);
        setRun(run);
        setDv(dv);
        setCorreo(correo);
    }

    public Encargado(int idEncargado, String nombre, String apellido, int run, String dv, String correo)
            throws ValidacionException {
        this(nombre, apellido, run, dv, correo);
        setIdEncargado(idEncargado);
    }

    public int getIdEncargado() {
        return idEncargado;
    }

    public void setIdEncargado(int idEncargado) {
        this.idEncargado = idEncargado;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        this.nombre = validarNombre(nombre, "nombre");
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) throws ValidacionException {
        this.apellido = validarNombre(apellido, "apellido");
    }

    public int getRun() {
        return run;
    }

    public void setRun(int run) throws ValidacionException {
        if (run < RUN_MINIMO || run > RUN_MAXIMO) {
            throw new ValidacionException("El RUN debe tener 7 u 8 dígitos, sin puntos ni dígito verificador");
        }
        this.run = run;
    }

    public String getDv() {
        return dv;
    }

    public void setDv(String dv) throws ValidacionException {
        if (dv == null || dv.trim().length() != 1) {
            throw new ValidacionException("El dígito verificador debe ser un solo carácter (0-9 o K)");
        }
        this.dv = dv.trim().toUpperCase();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionException {
        if (correo == null || correo.trim().isEmpty()) {
            throw new ValidacionException("El correo no puede estar vacío");
        }
        if (!correo.contains("@")) {
            throw new ValidacionException("El correo debe tener un @");
        }
        this.correo = correo.trim();
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    private static String validarNombre(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El " + campo + " del encargado no puede estar vacío");
        }
        texto = texto.trim();
        if (texto.length() > LARGO_MAXIMO_NOMBRE) {
            throw new ValidacionException("El " + campo + " no puede superar los " + LARGO_MAXIMO_NOMBRE + " caracteres");
        }
        return texto;
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " (" + run + "-" + dv + ")";
    }
}