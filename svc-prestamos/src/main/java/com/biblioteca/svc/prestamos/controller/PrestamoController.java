package com.biblioteca.svc.prestamos.controller;

import com.biblioteca.svc.prestamos.dto.PrestamoRequest;
import com.biblioteca.svc.prestamos.service.PrestamoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class PrestamoController {
    @Autowired
    private PrestamoService prestamoService;

    @PostMapping("/prestamos")
    public Map<String, Object> crearPrestamo(@Valid @RequestBody PrestamoRequest dto) {
        return prestamoService.crearPrestamo(dto);
    }

    @GetMapping("/prestamos/{id}")
    public Map<String, Object> obtenerPrestamo(@PathVariable String id) {
        return prestamoService.obtenerPrestamo(id);
    }

    @GetMapping("/prestamos/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-prestamos", "estado", "ok");
    }
}
