package com.skewers.literalura.repository;

import com.skewers.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AutoresRepository extends JpaRepository<Autor, Long> {
    Autor findByNombreContainsIgnoreCase(String nombre);

    @Query("SELECT a FROM Autor a WHERE a.fechaNacimiento <= :anio AND (a.fechaDeceso > :anio OR a.fechaDeceso IS NULL)")
    List<Autor> findAutoresVivosEnAnioOrdered(@Param("anio") Integer anio);
}
