package com.biblioteca.catalogo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
public class CatalogController {

    private final CachedStore<Book> store;

    public CatalogController(StringRedisTemplate redis, ObjectMapper mapper) {
        this.store = new CachedStore<>(redis, mapper, Book.class, "book:", Duration.ofSeconds(60));
    }

    @PostMapping("/books")
    public ResponseEntity<Book> create(@RequestBody Book book) {
        store.save(book.isbn(), book);
        return ResponseEntity.status(HttpStatus.CREATED).body(book);
    }

    @GetMapping("/books/{isbn}")
    public ResponseEntity<?> get(@PathVariable String isbn) {
        return store.find(isbn).<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/catalog/health")
    public Map<String, String> health() {
        return Map.of("service", "svc-catalog", "status", "UP");
    }
}
