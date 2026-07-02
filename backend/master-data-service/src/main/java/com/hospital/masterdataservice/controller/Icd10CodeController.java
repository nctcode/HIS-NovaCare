package com.hospital.masterdataservice.controller;

import com.hospital.masterdataservice.domain.Icd10Code;
import com.hospital.masterdataservice.service.Icd10CodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/master/icd10")
@RequiredArgsConstructor
public class Icd10CodeController {

    private final Icd10CodeService service;

    @GetMapping
    public ResponseEntity<List<Icd10Code>> getAll(@RequestParam(required = false) String query) {
        return ResponseEntity.ok(service.getAll(query));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Icd10Code> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<Icd10Code> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(service.getByCode(code));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Icd10Code> create(@Valid @RequestBody Icd10Code icd10Code) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(icd10Code));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Icd10Code> update(@PathVariable Long id, @Valid @RequestBody Icd10Code icd10Code) {
        return ResponseEntity.ok(service.update(id, icd10Code));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
