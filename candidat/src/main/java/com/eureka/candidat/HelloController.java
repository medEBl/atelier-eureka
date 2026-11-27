package com.eureka.candidat;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/candidats")
public class HelloController {

    private final CandidatRepository repository;
    private final JobClient jobClient;

    @Value("${server.port}")
    private String port;

    public HelloController(CandidatRepository repository, JobClient jobClient) {
        this.repository = repository;
        this.jobClient = jobClient;
    }

    // Appel Candidat -> Job via Feign : liste des offres
    @GetMapping("/jobs")
    public List<JobDto> jobs() {
        return jobClient.getAllJobs();
    }

    // Appel Candidat -> Job via Feign : test simple
    @GetMapping("/jobs/hello")
    public String jobHello() {
        return "Candidat (port " + port + ") a appele Job via Feign -> " + jobClient.hello();
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello from Candidat service (port " + port + ")";
    }

    @GetMapping
    public List<Candidat> findAll() {
        return repository.findAll();
    }
}
