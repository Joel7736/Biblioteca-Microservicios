package com.biblioteca.miembros;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
public class MembersController {

    private final CachedStore<Member> store;
    private final AtomicInteger sequence = new AtomicInteger();

    public MembersController(StringRedisTemplate redis, ObjectMapper mapper) {
        this.store = new CachedStore<>(redis, mapper, Member.class, "member:", Duration.ofSeconds(120));
    }

    @PostMapping("/members")
    public ResponseEntity<Member> create(@RequestBody Member request) {
        Member member = new Member(String.format("M%03d", sequence.incrementAndGet()), request.name(),
                request.email(), request.memberType(), LocalDate.now().toString(), 0);
        store.save(member.id(), member);
        return ResponseEntity.status(HttpStatus.CREATED).body(member);
    }

    @GetMapping("/members/{id}")
    public ResponseEntity<?> get(@PathVariable String id) {
        return store.find(id).<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/members/health")
    public Map<String, String> health() {
        return Map.of("service", "svc-members", "status", "UP");
    }
}
