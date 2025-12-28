package com.skewers.literalura.model;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String autorNombre;
    private String titulo;
    private String idiomas;
    private int numeroDescargas;

    public Libro(){}

    public Libro(DatosLibro datosLibro, DatosAutor datosAutor){
        this.autorNombre = datosAutor.nombreAutor();
        this.titulo = datosLibro.titulo();
        this.idiomas = String.join(", ", datosLibro.idiomas());
        this.numeroDescargas = datosLibro.numeroDescargas();
    }

    public String getAutorNombre() {
        return autorNombre;
    }

    public void setAutorNombre(String autorNombre) {
        this.autorNombre = autorNombre;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getIdiomas() {
        return idiomas;
    }

    public void setIdiomas(String idiomas) {
        this.idiomas = idiomas;
    }

    public int getNumeroDescargas() {
        return numeroDescargas;
    }

    public void setNumeroDescargas(int numeroDescargas) {
        this.numeroDescargas = numeroDescargas;
    }

    @Override
    public String toString() {
        return String.format("""
        ========================================
        Título:      %s
        Autor:       %s
        Idioma(s):   %s
        Descargas:   %,d
        ========================================""",
                titulo, autorNombre, idiomas, numeroDescargas);
    }
}
