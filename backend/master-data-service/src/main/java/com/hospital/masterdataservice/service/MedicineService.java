package com.hospital.masterdataservice.service;

import com.hospital.masterdataservice.domain.Medicine;
import com.hospital.masterdataservice.exception.ResourceAlreadyExistsException;
import com.hospital.masterdataservice.exception.ResourceNotFoundException;
import com.hospital.masterdataservice.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository repository;

    @Transactional(readOnly = true)
    public List<Medicine> getAll(String query) {
        if (query != null && !query.trim().isEmpty()) {
            return repository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(query, query);
        }
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Medicine> getAllActive() {
        return repository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public Medicine getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thuốc với ID: " + id));
    }

    @Transactional(readOnly = true)
    public Medicine getByCode(String code) {
        return repository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thuốc với mã: " + code));
    }

    @Transactional
    public Medicine create(Medicine medicine) {
        if (repository.findByCode(medicine.getCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã thuốc đã tồn tại: " + medicine.getCode());
        }
        return repository.save(medicine);
    }

    @Transactional
    public Medicine update(Long id, Medicine details) {
        Medicine existing = getById(id);

        if (!existing.getCode().equalsIgnoreCase(details.getCode()) && 
                repository.findByCode(details.getCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã thuốc đã tồn tại: " + details.getCode());
        }

        existing.setCode(details.getCode());
        existing.setName(details.getName());
        existing.setUnit(details.getUnit());
        existing.setPrice(details.getPrice());
        existing.setActive(details.isActive());

        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Medicine existing = getById(id);
        repository.delete(existing);
    }
}
