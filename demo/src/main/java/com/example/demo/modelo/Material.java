package com.example.demo.modelo;

public abstract class Material implements Prestable {
    private int id;
    private String titulo;
    private int anio;
    private boolean disponible;

    public Material(int id, String titulo, int anio, boolean disponible) {
        this.id = id;
        this.titulo = titulo;
        this.anio = anio;
        this.disponible = disponible;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public abstract double calcularMulta(int diasAtraso);

    @Override
    public void prestar() throws MaterialNoDisponibleException {
        if (!disponible) {
            throw new MaterialNoDisponibleException("El material ya está prestado: " + titulo);
        }
        disponible = false;
    }

    @Override
    public void devolver() {
        disponible = true;
    }
}