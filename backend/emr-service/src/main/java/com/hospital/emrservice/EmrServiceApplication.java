package com.hospital.emrservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients
@EnableScheduling
public class EmrServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmrServiceApplication.class, args);
    }
}
