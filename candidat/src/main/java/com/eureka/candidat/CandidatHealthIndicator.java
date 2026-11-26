package com.eureka.candidat;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * HealthIndicator personnalise : apparait dans /actuator/health sous le nom "candidat".
 * Le service est UP si la table des candidats est accessible et non vide.
 */
@Component("candidat")
public class CandidatHealthIndicator implements HealthIndicator {

    private final CandidatRepository repository;

    public CandidatHealthIndicator(CandidatRepository repository) {
        this.repository = repository;
    }

    @Override
    public Health health() {
        try {
            long count = repository.count();
            if (count == 0) {
                return Health.outOfService()
                        .withDetail("candidats", 0)
                        .withDetail("raison", "Aucun candidat enregistre")
                        .build();
            }
            return Health.up().withDetail("candidats", count).build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }
}
