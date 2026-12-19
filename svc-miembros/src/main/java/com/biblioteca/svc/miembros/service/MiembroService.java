package com.biblioteca.svc.miembros.service;

import com.biblioteca.svc.miembros.dto.MiembroRequest;
import com.biblioteca.svc.miembros.model.Miembro;
import com.biblioteca.svc.miembros.repository.MiembroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Date;
import java.util.UUID;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class MiembroService {
    @Autowired
    private MiembroRepository miembroRepository;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private ObjectMapper objectMapper;

    public Map<String, Object> crearMiembro(MiembroRequest dto) {
        String id = "M-" + UUID.randomUUID();

        Miembro miembro = new Miembro();

        miembro.setId(id);
        miembro.setNombre(dto.getNombre());
        miembro.setEmail(dto.getEmail());
        miembro.setTipoMiembro(dto.getTipoMiembro());
        miembro.setFechaRegistro(new Date().toString());
        miembro.setPrestamosActivos(0);

        miembroRepository.save(miembro);

        return Map.of("mensaje: ", "Miembro registrado exitosamente!", "id: ", id);
    }

    public Map<String, Object> obtenerMiembro(String id) {
        String claveCache = "miembro:" + id;

        String enCache = redis.opsForValue().get(claveCache);

        if (enCache != null) {
            try {
                Map<String, Object> miembroDesdeCache = objectMapper.readValue(
                        enCache, new TypeReference<Map<String, Object>>() {
                        });
                return Map.of("fuente: ", "CACHE Redis (~2ms)", "datos: ", miembroDesdeCache);
            } catch (Exception e) {
                redis.delete(claveCache);
            }
        }

        Optional<Miembro> miembroOpt = miembroRepository.findById(id);

        if (miembroOpt.isEmpty()) {
            return Map.of("error: ", "Miembro no encontrado: " + id);
        }

        Miembro miembro = miembroOpt.get();

        try {
            String jsonMiembro = objectMapper.writeValueAsString(miembro);
            redis.opsForValue().set(claveCache, jsonMiembro, 120, TimeUnit.SECONDS);
        } catch (Exception e) {
        }

        return Map.of("fuente: ", "BASE DE DATOS (~80ms)", "datos: ", miembro);
    }
}
