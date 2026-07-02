package com.hospital.masterdataservice.service;

import com.hospital.masterdataservice.domain.Department;
import com.hospital.masterdataservice.exception.ResourceAlreadyExistsException;
import com.hospital.masterdataservice.exception.ResourceNotFoundException;
import com.hospital.masterdataservice.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository repository;

    @Transactional(readOnly = true)
    public List<Department> getAll(String query) {
        if (query != null && !query.trim().isEmpty()) {
            return repository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(query, query);
        }
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Department> getAllActive() {
        return repository.findAllByActiveTrue();
    }

    @Transactional(readOnly = true)
    public Department getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khoa/phòng ban với ID: " + id));
    }

    @Transactional
    public Department create(Department department) {
        if (repository.findByCode(department.getCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã khoa/phòng ban đã tồn tại: " + department.getCode());
        }
        return repository.save(department);
    }

    @Transactional
    public Department update(Long id, Department details) {
        Department existing = getById(id);

        if (!existing.getCode().equals(details.getCode()) && repository.findByCode(details.getCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã khoa/phòng ban đã tồn tại: " + details.getCode());
        }

        existing.setCode(details.getCode());
        existing.setName(details.getName());
        existing.setDescription(details.getDescription());
        existing.setActive(details.getActive());

        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Department department = getById(id);
        repository.delete(department);
    }
}
