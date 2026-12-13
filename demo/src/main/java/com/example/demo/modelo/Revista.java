package com.example.demo.modelo;

public class Revista extends Material {
    private int numero;
    private String mes;

    public Revista(int id, String titulo, int anio, boolean disponible, int numero, String mes) {
        super(id, titulo, anio, disponible);
        this.numero = numero;
        this.mes = mes;
    }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public String getMes() { return mes; }
    public void setMes(String mes) { this.mes = mes; }

    @Override
    public double calcularMulta(int diasAtraso) {
        return diasAtraso * 50;
    }
}
