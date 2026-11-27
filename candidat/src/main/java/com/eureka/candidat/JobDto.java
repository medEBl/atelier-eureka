package com.eureka.candidat;

/** Copie des champs de l'entite Job, recue en JSON depuis le MS Job. */
public record JobDto(Long id, String titre, String service, boolean disponible) {
}
