package com.hospital.billingservice.client;

import com.hospital.billingservice.config.FeignConfig;
import com.hospital.billingservice.dto.ServiceCatalogDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "MASTER-DATA-SERVICE", configuration = FeignConfig.class)
public interface MasterDataClient {

    @GetMapping("/api/v1/master/services/{id}")
    ServiceCatalogDto getServiceById(@PathVariable("id") Long id);

    @GetMapping("/api/v1/master/services/code/{code}")
    ServiceCatalogDto getServiceByCode(@PathVariable("code") String code);
}
