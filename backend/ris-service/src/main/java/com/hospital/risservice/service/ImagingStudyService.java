package com.hospital.risservice.service;

import com.hospital.risservice.domain.ImagingOrder;
import com.hospital.risservice.domain.ImagingStudy;
import com.hospital.risservice.dto.ImagingStudyRequest;
import com.hospital.risservice.exception.ResourceNotFoundException;
import com.hospital.risservice.repository.ImagingOrderRepository;
import com.hospital.risservice.repository.ImagingStudyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImagingStudyService {

    private final ImagingStudyRepository studyRepository;
    private final ImagingOrderRepository orderRepository;

    @Transactional
    public void associateStudy(Long orderId, ImagingStudyRequest request) {
        log.info("Associating DICOM Study UID {} with order ID {}", request.getStudyUid(), orderId);

        ImagingOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu chụp ID: " + orderId));

        Optional<ImagingStudy> existing = studyRepository.findByImagingOrderId(orderId);
        ImagingStudy study = existing.orElseGet(ImagingStudy::new);

        study.setImagingOrderId(orderId);
        study.setStudyUid(request.getStudyUid());
        study.setStudyDate(request.getStudyDate() != null ? request.getStudyDate() : LocalDateTime.now());
        study.setStudyDescription(request.getStudyDescription());
        study.setSeriesCount(request.getSeriesCount());
        study.setImageCount(request.getImageCount());
        study.setDicomPath(request.getDicomPath());
        study.setPacsUid(request.getPacsUid());
        study.setStorageSize(request.getStorageSize());

        studyRepository.save(study);
        log.info("Saved DICOM Study metadata for order {}", order.getOrderCode());
    }
}
