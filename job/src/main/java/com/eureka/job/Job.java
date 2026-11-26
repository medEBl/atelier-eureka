package com.eureka.job;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titre;
    private String service;
    private boolean disponible;

    protected Job() {
    }

    public Job(String titre, String service, boolean disponible) {
        this.titre = titre;
        this.service = service;
        this.disponible = disponible;
    }

    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public String getService() { return service; }
    public boolean isDisponible() { return disponible; }
}
