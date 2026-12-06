package com.example.tasktracker.week9.capstone.api;

import com.example.tasktracker.week9.capstone.api.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/owners")
public class OwnerApiController {
    private final OwnerApiService service;
    public OwnerApiController(OwnerApiService service) { this.service = service; }

    @GetMapping public List<OwnerResponseDTO> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public OwnerResponseDTO getById(@PathVariable Long id) { return service.getById(id); }

    @PostMapping
    public ResponseEntity<OwnerResponseDTO> create(@Valid @RequestBody OwnerRequest request) {
        OwnerResponseDTO created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public OwnerResponseDTO replace(@PathVariable Long id, @Valid @RequestBody OwnerRequest request) {
        return service.replace(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
