package com.biblioteca.svc.catalogo.service;

import com.biblioteca.svc.catalogo.dto.LibroRequest;
import com.biblioteca.svc.catalogo.model.Libro;
import com.biblioteca.svc.catalogo.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class LibroService {
    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private ObjectMapper objectMapper;

    public Map<String, Object> crearLibro(LibroRequest dto) {
        Libro libro = new Libro();

        libro.setIsbn(dto.getIsbn());
        libro.setTitulo(dto.getTitulo());
        libro.setAutor(dto.getAutor());
        libro.setGenero(dto.getGenero());
        libro.setAnioPublicacion(dto.getAnioPublicacion());
        libro.setCopiasTotales(dto.getCopiasTotales());
        libro.setCopiasDisponibles(dto.getCopiasTotales());
        libro.setDisponible(dto.getCopiasTotales() > 0);

        libroRepository.save(libro);

        return Map.of("mensaje: ", "Libro creado exitosamente!", "isbn: ", dto.getIsbn());
    }

    public Map<String, Object> obtenerLibro(String isbn) {
        String claveCache = "libro:" + isbn;

        String enCache = redis.opsForValue().get(claveCache);

        if (enCache != null) {
            try {
                Map<String, Object> libroDesdeCache = objectMapper.readValue(
                        enCache, new TypeReference<Map<String, Object>>() {
                        });
                return Map.of("fuente: ", "CACHE Redis (~2ms)", "datos: ", libroDesdeCache);
            } catch (Exception e) {
                redis.delete(claveCache);
            }
        }

        Optional<Libro> libroOpt = libroRepository.findById(isbn);

        if (libroOpt.isEmpty()) {
            return Map.of("error: ", "Libro no encontrado: " + isbn);
        }

        Libro libro = libroOpt.get();

        try {
            String jsonLibro = objectMapper.writeValueAsString(libro);
            redis.opsForValue().set(claveCache, jsonLibro, 60, TimeUnit.SECONDS);
        } catch (Exception e) {
        }

        return Map.of("fuente: ", "BASE DE DATOS (~80ms)", "datos: ", libro);
    }
}
