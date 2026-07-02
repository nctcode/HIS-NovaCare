package com.hospital.masterdataservice.service;

import com.hospital.masterdataservice.domain.Icd10Code;
import com.hospital.masterdataservice.exception.ResourceAlreadyExistsException;
import com.hospital.masterdataservice.exception.ResourceNotFoundException;
import com.hospital.masterdataservice.repository.Icd10CodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class Icd10CodeService {

    private final Icd10CodeRepository repository;

    @Transactional(readOnly = true)
    public List<Icd10Code> getAll(String query) {
        if (query != null && !query.trim().isEmpty()) {
            return repository.findByDescriptionContainingIgnoreCaseOrCodeContainingIgnoreCase(query, query);
        }
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Icd10Code getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mã ICD-10 với ID: " + id));
    }

    @Transactional(readOnly = true)
    public Icd10Code getByCode(String code) {
        return repository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mã ICD-10: " + code));
    }

    @Transactional
    public Icd10Code create(Icd10Code icd10Code) {
        if (repository.findByCode(icd10Code.getCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã ICD-10 đã tồn tại: " + icd10Code.getCode());
        }
        return repository.save(icd10Code);
    }

    @Transactional
    public Icd10Code update(Long id, Icd10Code details) {
        Icd10Code existing = getById(id);

        if (!existing.getCode().equals(details.getCode()) && repository.findByCode(details.getCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã ICD-10 đã tồn tại: " + details.getCode());
        }

        existing.setCode(details.getCode());
        existing.setDescription(details.getDescription());

        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Icd10Code icd10Code = getById(id);
        repository.delete(icd10Code);
    }
}
