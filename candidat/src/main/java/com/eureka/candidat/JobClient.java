package com.eureka.candidat;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Client Feign vers le microservice Job.
 * name = "job" : nom du service dans Eureka (spring.application.name du MS Job).
 * Feign resout l'adresse via Eureka et fait du load balancing automatiquement.
 */
@FeignClient(name = "job")
public interface JobClient {

    @GetMapping("/api/jobs")
    List<JobDto> getAllJobs();

    @GetMapping("/api/jobs/hello")
    String hello();
}
