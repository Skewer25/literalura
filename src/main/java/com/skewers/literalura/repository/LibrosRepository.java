package com.skewers.literalura.repository;

import com.skewers.literalura.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LibrosRepository extends JpaRepository<Libro, Long> {
    List<Libro> findByIdiomasContainsIgnoreCase(String idioma);
    boolean existsByTituloAndAutorId(String titulo, Long autorId);

    List<Libro> findByAutorId(Long autorId);
}
