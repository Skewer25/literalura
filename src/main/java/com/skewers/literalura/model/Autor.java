package com.skewers.literalura.model;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "autores")
public class Autor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private Integer fechaNacimiento;
    private Integer fechaDeceso;

    public Autor(){}

    public Autor(DatosAutor datosAutor){
        this.nombre = datosAutor.nombreAutor();
        this.fechaNacimiento = datosAutor.fechaNacimiento();
        this.fechaDeceso = datosAutor.fechaDeceso();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreAutor() {
        return nombre;
    }

    public void setNombreAutor(String nombreAutor) {
        this.nombre = nombre;
    }

    public int getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(int fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public int getFechaDeceso() {
        return fechaDeceso;
    }

    public void setFechaDeceso(int fechaDeceso) {
        this.fechaDeceso = fechaDeceso;
    }

    @Override
    public String toString() {
        return String.format("""
                ========================================
                Autor:       %s
                Fecha de nacimiento: %d
                Fecha de fallecimiento: %s
                ========================================""",
                nombre != null ? nombre : "Desconocido",
                fechaNacimiento != null ? fechaNacimiento : 0,
                fechaDeceso != null ? fechaDeceso : "Aún vivo");
    }
}
