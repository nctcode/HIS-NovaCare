package com.hospital.masterdataservice.service;

import com.hospital.masterdataservice.domain.Specialty;
import com.hospital.masterdataservice.exception.ResourceAlreadyExistsException;
import com.hospital.masterdataservice.exception.ResourceNotFoundException;
import com.hospital.masterdataservice.repository.SpecialtyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SpecialtyService {

    private final SpecialtyRepository repository;

    @Transactional(readOnly = true)
    public List<Specialty> getAll(String query) {
        if (query != null && !query.trim().isEmpty()) {
            return repository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(query, query);
        }
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Specialty getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chuyên khoa với ID: " + id));
    }

    @Transactional
    public Specialty create(Specialty specialty) {
        if (repository.findByCode(specialty.getCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã chuyên khoa đã tồn tại: " + specialty.getCode());
        }
        return repository.save(specialty);
    }

    @Transactional
    public Specialty update(Long id, Specialty details) {
        Specialty existing = getById(id);

        if (!existing.getCode().equals(details.getCode()) && repository.findByCode(details.getCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã chuyên khoa đã tồn tại: " + details.getCode());
        }

        existing.setCode(details.getCode());
        existing.setName(details.getName());

        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Specialty specialty = getById(id);
        repository.delete(specialty);
    }
}
