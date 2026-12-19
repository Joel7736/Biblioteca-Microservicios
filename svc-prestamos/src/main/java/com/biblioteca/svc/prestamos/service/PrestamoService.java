package com.biblioteca.svc.prestamos.service;

import com.biblioteca.svc.prestamos.dto.PrestamoRequest;
import com.biblioteca.svc.prestamos.model.Prestamo;
import com.biblioteca.svc.prestamos.repository.PrestamoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class PrestamoService {
    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private ObjectMapper objectMapper;

    public Map<String, Object> crearPrestamo(PrestamoRequest dto) {
        String id = "PRE-" + System.currentTimeMillis();

        Prestamo prestamo = new Prestamo();

        prestamo.setId(id);
        prestamo.setIsbn(dto.getIsbn());
        prestamo.setMiembroId(dto.getMiembroId());
        prestamo.setFechaPrestamo(new Date().toString());
        prestamo.setFechaDevolucionEstimada(new Date(System.currentTimeMillis() + 14L * 24 * 60 * 60 * 1000).toString());
        prestamo.setFechaDevolucionReal(null);
        prestamo.setEstado("ACTIVO");

        prestamoRepository.save(prestamo);

        return Map.of("mensaje: ", "Préstamo creado exitosamente!", "id: ", id);
    }

    public Map<String, Object> obtenerPrestamo(String id) {
        String claveCache = "prestamo:" + id;

        String enCache = redis.opsForValue().get(claveCache);

        if (enCache != null) {
            try {
                Map<String, Object> prestamoDesdeCache = objectMapper.readValue(
                        enCache, new TypeReference<Map<String, Object>>() {
                        });
                return Map.of("fuente: ", "CACHE Redis (~2ms)", "datos: ", prestamoDesdeCache);
            } catch (Exception e) {
                redis.delete(claveCache);
            }
        }

        Optional<Prestamo> prestamoOpt = prestamoRepository.findById(id);

        if (prestamoOpt.isEmpty()) {
            return Map.of("error: ", "Préstamo no encontrado: " + id);
        }

        Prestamo prestamo = prestamoOpt.get();

        try {
            String jsonPrestamo = objectMapper.writeValueAsString(prestamo);
            redis.opsForValue().set(claveCache, jsonPrestamo, 60, TimeUnit.SECONDS);
        } catch (Exception e) {
        }

        return Map.of("fuente: ", "BASE DE DATOS (~80ms)", "datos: ", prestamo);
    }
}
