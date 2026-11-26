package com.eureka.candidat;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CandidatRepository repository;

    public DataInitializer(CandidatRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(new Candidat("Ben Salah", "Amira", "amira.bensalah@example.com"));
            repository.save(new Candidat("Trabelsi", "Karim", "karim.trabelsi@example.com"));
            repository.save(new Candidat("Gharbi", "Sana", "sana.gharbi@example.com"));
        }
    }
}
