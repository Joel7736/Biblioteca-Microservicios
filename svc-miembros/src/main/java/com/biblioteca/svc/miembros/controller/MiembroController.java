package com.biblioteca.svc.miembros.controller;

import com.biblioteca.svc.miembros.dto.MiembroRequest;
import com.biblioteca.svc.miembros.service.MiembroService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class MiembroController {
    @Autowired
    private MiembroService miembroService;

    @PostMapping("/miembros")
    public Map<String, Object> crearMiembro(@Valid @RequestBody MiembroRequest dto) {
        return miembroService.crearMiembro(dto);
    }

    @GetMapping("/miembros/{id}")
    public Map<String, Object> obtenerMiembro(@PathVariable String id) {
        return miembroService.obtenerMiembro(id);
    }

    @GetMapping("/miembros/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-miembros", "estado", "ok");
    }
}
