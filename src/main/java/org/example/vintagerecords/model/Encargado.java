package org.example.vintagerecords.model;

import java.util.Objects;
import java.util.regex.Pattern;

public class Encargado {

    public static final int MAX_ITEMS_ACTIVOS = 4;
    public static final int RUN_MINIMO = 1000000;
    public static final int RUN_MAXIMO = 99999999;
    public static final int LARGO_MAXIMO_NOMBRE = 50;
    public static final int LARGO_MAXIMO_CORREO = 150;

    // Letras (con tildes y ñ), espacios, guion, apóstrofe y punto. Debe partir con una letra.
    private static final Pattern PATRON_NOMBRE = Pattern.compile("^\\p{L}[\\p{L} '.\\-]*$");
    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9\\-]+(\\.[A-Za-z0-9\\-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_DV = Pattern.compile("^[0-9K]$");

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
        validarCompleto();
    }

    public Encargado(int idEncargado, String nombre, String apellido, int run, String dv, String correo)
            throws ValidacionException {
        this(nombre, apellido, run, dv, correo);
        setIdEncargado(idEncargado);
    }

    public int getIdEncargado() {
        return idEncargado;
    }

    public void setIdEncargado(int idEncargado) throws ValidacionException {
        if (idEncargado < 0) {
            throw new ValidacionException("El identificador del encargado no puede ser negativo");
        }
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
        if (dv == null || !PATRON_DV.matcher(dv.trim().toUpperCase()).matches()) {
            throw new ValidacionException("El dígito verificador debe ser un número del 0 al 9 o la letra K");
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
        correo = correo.trim().toLowerCase();
        if (correo.length() > LARGO_MAXIMO_CORREO) {
            throw new ValidacionException("El correo no puede superar los " + LARGO_MAXIMO_CORREO + " caracteres");
        }
        if (!PATRON_CORREO.matcher(correo).matches()) {
            throw new ValidacionException("El correo no es válido (ejemplo: nombre.apellido@vintagerecords.cl)");
        }
        this.correo = correo;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    // Revisa todos los campos juntos. El dígito verificador solo se puede comprobar
    // cuando ya se conoce el RUN, por eso se hace aquí y no en setDv().
    public void validarCompleto() throws ValidacionException {
        setNombre(nombre);
        setApellido(apellido);
        setRun(run);
        setDv(dv);
        setCorreo(correo);
        if (!calcularDv(run).equals(dv)) {
            throw new ValidacionException("El dígito verificador no corresponde al RUN " + run);
        }
    }

    // Dígito verificador del RUN con el método módulo 11
    public static String calcularDv(int run) {
        int suma = 0;
        int factor = 2;
        for (int resto = run; resto > 0; resto /= 10) {
            suma += (resto % 10) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return "0";
        }
        if (resultado == 10) {
            return "K";
        }
        return String.valueOf(resultado);
    }

    private static String validarNombre(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El " + campo + " del encargado no puede estar vacío");
        }
        texto = texto.trim().replaceAll("\\s+", " ");
        if (texto.length() > LARGO_MAXIMO_NOMBRE) {
            throw new ValidacionException("El " + campo + " no puede superar los " + LARGO_MAXIMO_NOMBRE + " caracteres");
        }
        if (!PATRON_NOMBRE.matcher(texto).matches()) {
            throw new ValidacionException("El " + campo + " solo puede tener letras, espacios, guion o apóstrofe");
        }
        return texto;
    }

    // Dos encargados son la misma persona si tienen el mismo RUN
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Encargado)) {
            return false;
        }
        return run == ((Encargado) otro).run;
    }

    @Override
    public int hashCode() {
        return Objects.hash(run);
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " (" + run + "-" + dv + ")";
    }
}