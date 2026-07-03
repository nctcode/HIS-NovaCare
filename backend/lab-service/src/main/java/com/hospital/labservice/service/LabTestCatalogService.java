package com.hospital.labservice.service;

import com.hospital.labservice.domain.LabTestCatalog;
import com.hospital.labservice.dto.LabTestCatalogResponse;
import com.hospital.labservice.exception.LabTestNotFoundException;
import com.hospital.labservice.repository.LabTestCatalogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LabTestCatalogService {

    private final LabTestCatalogRepository catalogRepository;

    @Transactional(readOnly = true)
    public List<LabTestCatalogResponse> getAllActive() {
        return catalogRepository.findAllByActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LabTestCatalogResponse> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllActive();
        }
        return catalogRepository.findByCategoryContainingIgnoreCaseOrTestNameContainingIgnoreCase(query, query).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LabTestCatalogResponse getByCode(String code) {
        LabTestCatalog catalog = catalogRepository.findByTestCode(code)
                .orElseThrow(() -> new LabTestNotFoundException("Không tìm thấy xét nghiệm: " + code));
        return mapToResponse(catalog);
    }

    @Transactional
    public LabTestCatalogResponse create(LabTestCatalogResponse dto) {
        LabTestCatalog catalog = LabTestCatalog.builder()
                .testCode(dto.getTestCode())
                .testName(dto.getTestName())
                .category(dto.getCategory())
                .sampleType(dto.getSampleType())
                .unit(dto.getUnit())
                .referenceRange(dto.getReferenceRange())
                .price(dto.getPrice())
                .active(dto.getActive() != null ? dto.getActive() : true)
                .build();
        catalog = catalogRepository.save(catalog);
        return mapToResponse(catalog);
    }

    private LabTestCatalogResponse mapToResponse(LabTestCatalog c) {
        return LabTestCatalogResponse.builder()
                .id(c.getId())
                .testCode(c.getTestCode())
                .testName(c.getTestName())
                .category(c.getCategory())
                .sampleType(c.getSampleType())
                .unit(c.getUnit())
                .referenceRange(c.getReferenceRange())
                .price(c.getPrice())
                .active(c.getActive())
                .build();
    }
}
