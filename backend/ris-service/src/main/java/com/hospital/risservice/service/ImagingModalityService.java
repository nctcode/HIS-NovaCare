package com.hospital.risservice.service;

import com.hospital.risservice.domain.ImagingModality;
import com.hospital.risservice.dto.ImagingModalityResponse;
import com.hospital.risservice.exception.ResourceNotFoundException;
import com.hospital.risservice.repository.ImagingModalityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImagingModalityService {

    private final ImagingModalityRepository modalityRepository;

    public List<ImagingModalityResponse> getAllActiveModalities() {
        return modalityRepository.findAllByActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ImagingModalityResponse> getAllModalities() {
        return modalityRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ImagingModalityResponse getModalityByCode(String code) {
        ImagingModality modality = modalityRepository.findByModalityCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Modality not found with code: " + code));
        return mapToResponse(modality);
    }

    @Transactional
    public ImagingModalityResponse createModality(ImagingModalityResponse request) {
        if (modalityRepository.findByModalityCode(request.getModalityCode()).isPresent()) {
            throw new IllegalArgumentException("Modality code already exists: " + request.getModalityCode());
        }
        ImagingModality modality = ImagingModality.builder()
                .modalityCode(request.getModalityCode())
                .modalityName(request.getModalityName())
                .description(request.getDescription())
                .requiresContrast(request.getRequiresContrast() != null && request.getRequiresContrast())
                .preparationInstructions(request.getPreparationInstructions())
                .price(request.getPrice())
                .contrastPrice(request.getContrastPrice())
                .active(request.getActive() == null || request.getActive())
                .build();

        ImagingModality saved = modalityRepository.save(modality);
        log.info("Created imaging modality: {} ({})", saved.getModalityName(), saved.getModalityCode());
        return mapToResponse(saved);
    }

    @Transactional
    public ImagingModalityResponse updateModality(Long id, ImagingModalityResponse request) {
        ImagingModality modality = modalityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Modality not found with id: " + id));

        modality.setModalityName(request.getModalityName());
        modality.setDescription(request.getDescription());
        modality.setRequiresContrast(request.getRequiresContrast() != null && request.getRequiresContrast());
        modality.setPreparationInstructions(request.getPreparationInstructions());
        modality.setPrice(request.getPrice());
        modality.setContrastPrice(request.getContrastPrice());
        if (request.getActive() != null) {
            modality.setActive(request.getActive());
        }

        ImagingModality saved = modalityRepository.save(modality);
        log.info("Updated imaging modality id: {}", saved.getId());
        return mapToResponse(saved);
    }

    public ImagingModalityResponse mapToResponse(ImagingModality entity) {
        return ImagingModalityResponse.builder()
                .id(entity.getId())
                .modalityCode(entity.getModalityCode())
                .modalityName(entity.getModalityName())
                .description(entity.getDescription())
                .requiresContrast(entity.getRequiresContrast())
                .preparationInstructions(entity.getPreparationInstructions())
                .price(entity.getPrice())
                .contrastPrice(entity.getContrastPrice())
                .active(entity.getActive())
                .build();
    }
}
