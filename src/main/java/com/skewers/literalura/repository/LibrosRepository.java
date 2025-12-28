package com.skewers.literalura.repository;

import com.skewers.literalura.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibrosRepository extends JpaRepository<Libro, Long> {
}
