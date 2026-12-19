package com.biblioteca.svc.prestamos.repository;

import com.biblioteca.svc.prestamos.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestamoRepository extends JpaRepository<Prestamo, String> {
}
