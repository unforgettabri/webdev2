package com.example.tasktracker.week9.capstone.api;

import com.example.tasktracker.week9.capstone.api.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/owners")
public class OwnerApiController {
    private final OwnerApiService service;
    public OwnerApiController(OwnerApiService service) { this.service = service; }

    @PreAuthorize("hasAnyRole('READER','MANAGER')")

    @GetMapping public List<OwnerResponseDTO> getAll() { return service.getAll(); }
    @PreAuthorize("hasAnyRole('READER','MANAGER')")    @GetMapping("/{id}") public OwnerResponseDTO getById(@PathVariable Long id) { return service.getById(id); }

    @PreAuthorize("hasRole('MANAGER')")

    @PostMapping
    public ResponseEntity<OwnerResponseDTO> create(@Valid @RequestBody OwnerRequest request) {
        OwnerResponseDTO created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PreAuthorize("hasRole('MANAGER')")

    @PutMapping("/{id}")
    public OwnerResponseDTO replace(@PathVariable Long id, @Valid @RequestBody OwnerRequest request) {
        return service.replace(id, request);
    }

    @PreAuthorize("hasRole('MANAGER')")

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
