package org.example.vintagerecords.model;

import java.util.ArrayList;
import java.util.List;

public class Juego extends Media {

    public static final List<String> PLATAFORMAS = List.of(
            "NES", "Super Nintendo", "Nintendo 64", "GameCube", "Game Boy",
            "Sega Genesis", "Dreamcast", "PlayStation", "PlayStation 2", "Xbox", "PC","Otro");

    private String plataforma;
    private boolean multijugador;

    public Juego() {
    }

    public List<String> getPlataformasDisponibles(){
        return PLATAFORMAS;
    }

    public Juego(String titulo, int anio, boolean cajaOriginal, int precioCosto,
                 String plataforma, boolean multijugador) throws ValidacionException {
        super(titulo, anio, cajaOriginal, precioCosto);
        setPlataforma(plataforma);
        this.multijugador = multijugador;
    }

    public Juego(int id, String titulo, int anio, boolean cajaOriginal, int precioCosto, Estado estado,
                 String plataforma, boolean multijugador) throws ValidacionException {
        super(id, titulo, anio, cajaOriginal, precioCosto, estado);
        setPlataforma(plataforma);
        this.multijugador = multijugador;
    }

    @Override
    public String getTipo() {
        return "Juego";
    }

    @Override
    public int getIdTipo() {
        return ID_TIPO_JUEGO;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) throws ValidacionException {
        if (plataforma == null || !PLATAFORMAS.contains(plataforma)) {
            throw new ValidacionException("Debe seleccionar una plataforma de la lista");
        }
        this.plataforma = plataforma;
    }

    public boolean isMultijugador() {
        return multijugador;
    }

    public void setMultijugador(boolean multijugador) {
        this.multijugador = multijugador;
    }

    @Override
    public void validarCompleto() throws ValidacionException {
        super.validarCompleto();
        setPlataforma(plataforma);
    }

    @Override
    public double calcularPrecioBase() {
        return getPrecioCosto() + 10000;
    }

    @Override
    public double calcularPrecioVenta() {
        double precio = calcularPrecioBase();
        if (multijugador) {
            precio = precio * 1.2;
        }
        if (isCajaOriginal()) {
            precio = precio * 1.3;
        }
        return Math.round(precio);
    }
}