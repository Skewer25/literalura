package com.skewers.literalura.repository;

import com.skewers.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AutoresRepository extends JpaRepository<Autor, Long> {
    //Optional<Autor> findByNombre(String nombre);
}
