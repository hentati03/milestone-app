package tn.iit.milestone.dto;

import java.util.List;

public record Statistiques(
        long enCours,
        long termines,
        long annules,
        long sansEncadrant,
        long etapesAValider,
        int progressionMoyenne,
        List<Comptage> parEtapeCourante,
        List<Comptage> parEntreprise,
        List<Comptage> parFiliere,
        List<Comptage> parEnseignant) {
}
