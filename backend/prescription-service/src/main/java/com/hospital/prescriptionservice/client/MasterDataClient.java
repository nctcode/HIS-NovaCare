package com.hospital.prescriptionservice.client;

import com.hospital.prescriptionservice.config.FeignConfig;
import com.hospital.prescriptionservice.dto.MedicineDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "MASTER-DATA-SERVICE", configuration = FeignConfig.class)
public interface MasterDataClient {

    @GetMapping("/api/v1/master/medicines/{id}")
    MedicineDto getMedicineById(@PathVariable("id") Long id);

    @GetMapping("/api/v1/master/medicines/code/{code}")
    MedicineDto getMedicineByCode(@PathVariable("code") String code);
}
