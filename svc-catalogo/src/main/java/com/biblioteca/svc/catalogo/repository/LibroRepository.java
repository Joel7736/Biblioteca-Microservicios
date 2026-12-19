package com.biblioteca.svc.catalogo.repository;

import com.biblioteca.svc.catalogo.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibroRepository extends JpaRepository<Libro, String> {
}
