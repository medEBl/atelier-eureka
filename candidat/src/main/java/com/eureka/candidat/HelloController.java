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

    @Value("${server.port}")
    private String port;

    public HelloController(CandidatRepository repository) {
        this.repository = repository;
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
