package com.hospital.masterdataservice.service;

import com.hospital.masterdataservice.domain.ServiceCatalog;
import com.hospital.masterdataservice.exception.ResourceAlreadyExistsException;
import com.hospital.masterdataservice.exception.ResourceNotFoundException;
import com.hospital.masterdataservice.repository.ServiceCatalogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceCatalogService {

    private final ServiceCatalogRepository repository;

    @Transactional(readOnly = true)
    public List<ServiceCatalog> getAll(String query) {
        if (query != null && !query.trim().isEmpty()) {
            return repository.findByServiceNameContainingIgnoreCaseOrServiceCodeContainingIgnoreCase(query, query);
        }
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ServiceCatalog> getAllActive() {
        return repository.findAllByActiveTrue();
    }

    @Transactional(readOnly = true)
    public ServiceCatalog getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dịch vụ y tế với ID: " + id));
    }

    @Transactional(readOnly = true)
    public ServiceCatalog getByCode(String code) {
        return repository.findByServiceCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dịch vụ y tế với mã: " + code));
    }

    @Transactional
    public ServiceCatalog create(ServiceCatalog serviceCatalog) {
        if (repository.findByServiceCode(serviceCatalog.getServiceCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã dịch vụ đã tồn tại: " + serviceCatalog.getServiceCode());
        }
        return repository.save(serviceCatalog);
    }

    @Transactional
    public ServiceCatalog update(Long id, ServiceCatalog details) {
        ServiceCatalog existing = getById(id);

        if (!existing.getServiceCode().equals(details.getServiceCode()) &&
            repository.findByServiceCode(details.getServiceCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã dịch vụ đã tồn tại: " + details.getServiceCode());
        }

        existing.setServiceCode(details.getServiceCode());
        existing.setServiceName(details.getServiceName());
        existing.setPrice(details.getPrice());
        existing.setActive(details.getActive());

        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        ServiceCatalog service = getById(id);
        repository.delete(service);
    }
}
