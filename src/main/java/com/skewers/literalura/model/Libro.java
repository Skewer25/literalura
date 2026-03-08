package com.skewers.literalura.model;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "autor_id")
    private Autor autor;
    private String titulo;
    private String idiomas;
    private int numeroDescargas;

    public Libro(){}

    public Libro(DatosLibro datosLibro, Autor autor){
        this.autor = autor;
        this.titulo = datosLibro.titulo();
        this.idiomas = String.join(", ", datosLibro.idiomas());
        this.numeroDescargas = datosLibro.numeroDescargas();
    }

    public Autor getAutor() {
        return autor;
    }

    public void setAutor(Autor autor) {
        this.autor = autor;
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
                titulo,
                autor != null ? autor.getNombreAutor() : "Desconocido",
                idiomas,
                numeroDescargas);
    }
}
