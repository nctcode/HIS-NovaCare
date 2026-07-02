package com.hospital.masterdataservice.controller;

import com.hospital.masterdataservice.domain.ServiceCatalog;
import com.hospital.masterdataservice.service.ServiceCatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/master/services")
@RequiredArgsConstructor
public class ServiceCatalogController {

    private final ServiceCatalogService service;

    @GetMapping
    public ResponseEntity<List<ServiceCatalog>> getAll(@RequestParam(required = false) String query) {
        return ResponseEntity.ok(service.getAll(query));
    }

    @GetMapping("/active")
    public ResponseEntity<List<ServiceCatalog>> getAllActive() {
        return ResponseEntity.ok(service.getAllActive());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceCatalog> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ServiceCatalog> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(service.getByCode(code));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceCatalog> create(@Valid @RequestBody ServiceCatalog serviceCatalog) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(serviceCatalog));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceCatalog> update(@PathVariable Long id, @Valid @RequestBody ServiceCatalog serviceCatalog) {
        return ResponseEntity.ok(service.update(id, serviceCatalog));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
