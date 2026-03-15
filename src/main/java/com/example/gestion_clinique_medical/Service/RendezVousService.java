package com.example.gestion_clinique_medical.Service;

import com.example.gestion_clinique_medical.Models.RendezVous;
import com.example.gestion_clinique_medical.Models.enums.StatutRendezVous;
import com.example.gestion_clinique_medical.Repository.Implementation.RendezVousRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class RendezVousService implements IRendezVousService {

    private final RendezVousRepository rendezVousRepository;

    public RendezVousService(RendezVousRepository rendezVousRepository) {
        this.rendezVousRepository = rendezVousRepository;
    }

    @Override
    public void planifierRendezVous(RendezVous rdv) {
        rdv.setStatut(StatutRendezVous.PROGRAMME);
        rendezVousRepository.sauvegarder(rdv);
    }

    @Override
    public void modifierRendezVous(RendezVous rdv) {
        rendezVousRepository.mettrAJour(rdv);
    }

    @Override
    public void annulerRendezVous(RendezVous rdv) {
        rdv.setStatut(StatutRendezVous.ANNULE);
        rendezVousRepository.mettrAJour(rdv);
    }

    @Override
    public List<RendezVous> getTousLesRendezVousParPatient(Long patientId) {
        // Correction : On utilise directement le Long attendu par le repository
        return rendezVousRepository.trouverParPatient(patientId);
    }

    @Override
    public List<RendezVous> getRendezVousDuJour() {
        return rendezVousRepository.trouverTous().stream()
                .filter(r -> r.getDate().equals(LocalDate.now()))
                .collect(Collectors.toList());
    }

    @Override
    public List<RendezVous> getTousLesRendezVous() {
        return rendezVousRepository.trouverTous();
    }

    // FIX : Implémentation de la méthode manquante définie dans IRendezVousService
    @Override
    public List<RendezVous> getRendezVousParMedecin(int medecinId) {
        // Logique de filtrage par ID de médecin
        return rendezVousRepository.trouverTous().stream()
                .filter(r -> r.getMedecin() != null && r.getMedecin().getId() == medecinId)
                .collect(Collectors.toList());
    }
}