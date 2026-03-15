package com.example.gestion_clinique_medical.Repository;

import com.example.gestion_clinique_medical.Models.RendezVous;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
public interface IRendezVousRepository extends GenericDAO<RendezVous, Integer> {

    List<RendezVous> trouverParPatient(Long patientId);

    List<RendezVous> trouverParDate(LocalDate date);

    List<RendezVous> trouverParMedecin(int medecinId);

    boolean existeConflitHoraire(int medecinId, LocalDate date, LocalTime heure, int excludeId);
}
