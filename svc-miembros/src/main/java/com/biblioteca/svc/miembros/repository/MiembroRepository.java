package com.biblioteca.svc.miembros.repository;

import com.biblioteca.svc.miembros.model.Miembro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MiembroRepository extends JpaRepository<Miembro, String> {
}
