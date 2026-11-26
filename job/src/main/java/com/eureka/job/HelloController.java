package com.eureka.job;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class HelloController {

    private final JobRepository repository;

    @Value("${server.port}")
    private String port;

    public HelloController(JobRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello from Job service (port " + port + ")";
    }

    @GetMapping
    public List<Job> findAll() {
        return repository.findAll();
    }
}
