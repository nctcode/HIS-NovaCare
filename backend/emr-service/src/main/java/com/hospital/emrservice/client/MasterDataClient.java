package com.hospital.emrservice.client;

import com.hospital.emrservice.dto.Icd10CodeDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "MASTER-DATA-SERVICE", configuration = com.hospital.emrservice.config.FeignConfig.class)
public interface MasterDataClient {

    @GetMapping("/api/v1/master/icd10/code/{code}")
    Icd10CodeDto getIcd10ByCode(@PathVariable("code") String code);

    @GetMapping("/api/v1/master/icd10")
    List<Icd10CodeDto> searchIcd10(@RequestParam("query") String query);
}
