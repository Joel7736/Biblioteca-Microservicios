package com.biblioteca.prestamos;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Map;

@RestController
public class LoansController {

    private final CachedStore<Loan> store;

    public LoansController(StringRedisTemplate redis, ObjectMapper mapper) {
        this.store = new CachedStore<>(redis, mapper, Loan.class, "loan:", Duration.ofSeconds(60));
    }

    @PostMapping("/loans")
    public ResponseEntity<Loan> create(@RequestBody Loan request) {
        LocalDate today = LocalDate.now();
        Loan loan = new Loan("PRE-" + System.currentTimeMillis(), request.isbn(), request.memberId(),
                today.toString(), today.plusDays(14).toString(), null, "ACTIVE");
        store.save(loan.id(), loan);
        return ResponseEntity.status(HttpStatus.CREATED).body(loan);
    }

    @GetMapping("/loans/{id}")
    public ResponseEntity<?> get(@PathVariable String id) {
        return store.find(id).<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/loans/{id}/return")
    public ResponseEntity<Loan> giveBack(@PathVariable String id) {
        return store.findInDb(id).map(l -> {
            Loan returned = new Loan(l.id(), l.isbn(), l.memberId(), l.loanDate(),
                    l.estimatedReturnDate(), LocalDate.now().toString(), "RETURNED");
            store.save(id, returned);
            return ResponseEntity.ok(returned);
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/loans/health")
    public Map<String, String> health() {
        return Map.of("service", "svc-loans", "status", "UP");
    }
}
