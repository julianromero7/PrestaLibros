package com.example.demo.modelo;

public class Dvd extends Material {
    private int duracionMinutos;

    public Dvd(int id, String titulo, int anio, boolean disponible, int duracionMinutos) {
        super(id, titulo, anio, disponible);
        this.duracionMinutos = duracionMinutos;
    }

    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }

    @Override
    public double calcularMulta(int diasAtraso) {
        return diasAtraso * 200;
    }
}
