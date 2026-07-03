package com.hospital.risservice.repository;

import com.hospital.risservice.domain.ImagingModality;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImagingModalityRepository extends JpaRepository<ImagingModality, Long> {
    Optional<ImagingModality> findByModalityCode(String modalityCode);
    List<ImagingModality> findAllByActiveTrue();
}
