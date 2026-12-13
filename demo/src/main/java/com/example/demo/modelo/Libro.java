package com.example.demo.modelo;

public class Libro extends Material{
    private String autor;
    private int paginas;

    public Libro(int id, String titulo, int anio, boolean disponible, String autor, int paginas) {
        super(id, titulo, anio, disponible);
        this.autor = autor;
        this.paginas = paginas;
    }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public int getPaginas() { return paginas; }
    public void setPaginas(int paginas) { this.paginas = paginas; }

    @Override
    public double calcularMulta(int diasAtraso) {
        return diasAtraso * 100;
    }
}
