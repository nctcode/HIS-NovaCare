package com.hospital.masterdataservice.repository;

import com.hospital.masterdataservice.domain.ServiceCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceCatalogRepository extends JpaRepository<ServiceCatalog, Long> {
    Optional<ServiceCatalog> findByServiceCode(String serviceCode);
    List<ServiceCatalog> findAllByActiveTrue();
    List<ServiceCatalog> findByServiceNameContainingIgnoreCaseOrServiceCodeContainingIgnoreCase(String serviceName, String serviceCode);
}
