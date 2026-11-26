package com.eureka.job;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final JobRepository repository;

    public DataInitializer(JobRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(new Job("Developpeur Java", "IT", true));
            repository.save(new Job("Data Analyst", "Data", true));
            repository.save(new Job("Chef de projet", "PMO", false));
        }
    }
}
