package com.example.gestion_clinique_medical.Service;
import com.example.gestion_clinique_medical.Models.Consultation;
import com.example.gestion_clinique_medical.Repository.IConsultationRepository;
import java.util.List;

public class ConsultationService implements IConsultationService {

    private final IConsultationRepository consultationRepository;

    public ConsultationService(IConsultationRepository consultationRepository) {
        this.consultationRepository = consultationRepository;
    }

    @Override
    public void enregistrerConsultation(Consultation consultation) {
        validerConsultation(consultation);
        consultationRepository.sauvegarder(consultation);
    }

    @Override
    public void modifierConsultation(Consultation consultation) {
        if (consultation.getId() <= 0)
            throw new IllegalArgumentException("Identifiant de consultation invalide.");
        validerConsultation(consultation);
        consultationRepository.mettrAJour(consultation);
    }

    @Override
    public void supprimerConsultation(Consultation consultation) {
        if (consultation == null)
            throw new IllegalArgumentException("Aucune consultation sélectionnée.");
        consultationRepository.supprimer(consultation);
    }

    @Override
    public List<Consultation> getToutesLesConsultations() {
        return consultationRepository.trouverTous();
    }

    private void validerConsultation(Consultation c) {
        if (c.getPatient() == null)
            throw new IllegalArgumentException("Le patient est obligatoire.");
        if (c.getMedecin() == null)
            throw new IllegalArgumentException("Le médecin est obligatoire.");
        if (c.getDiagnostic() == null || c.getDiagnostic().isBlank())
            throw new IllegalArgumentException("Le diagnostic est obligatoire.");
        if (c.getPrescription() == null || c.getPrescription().isBlank())
            throw new IllegalArgumentException("La prescription est obligatoire.");
    }
}
