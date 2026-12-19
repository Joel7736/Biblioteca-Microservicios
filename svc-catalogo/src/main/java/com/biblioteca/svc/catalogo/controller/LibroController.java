package com.biblioteca.svc.catalogo.controller;

import com.biblioteca.svc.catalogo.dto.LibroRequest;
import com.biblioteca.svc.catalogo.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class LibroController {
    @Autowired
    private LibroService libroService;

    @PostMapping("/libros")
    public Map<String, Object> crearLibro(@Valid @RequestBody LibroRequest dto) {
        return libroService.crearLibro(dto);
    }

    @GetMapping("/libros/{isbn}")
    public Map<String, Object> obtenerLibro(@PathVariable String isbn) {
        return libroService.obtenerLibro(isbn);
    }

    @GetMapping("/catalogo/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-catalogo", "estado", "ok");
    }
}
