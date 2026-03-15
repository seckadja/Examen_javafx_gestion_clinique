package com.example.gestion_clinique_medical.Service;

import com.example.gestion_clinique_medical.Models.Patient;
import com.example.gestion_clinique_medical.Models.RendezVous;
import com.example.gestion_clinique_medical.Repository.IPatientRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.RendezVousRepository;

import java.util.List;
import java.util.stream.Collectors;

public class PatientService implements IPatientService {

    private final IPatientRepository patientRepository;

    private final IRendezVousService rendezVousService;

    public PatientService(IPatientRepository patientRepository) {
        this.patientRepository = patientRepository;

        this.rendezVousService = new RendezVousService(new RendezVousRepository());
    }

    @Override
    public void ajouterPatient(Patient patient) {
        validerPatient(patient);
        patientRepository.sauvegarder(patient);
    }

    @Override
    public void modifierPatient(Patient patient) {
        if (patient.getId() <= 0)
            throw new IllegalArgumentException("L'identifiant du patient est invalide.");
        validerPatient(patient);
        patientRepository.mettrAJour(patient);
    }

    @Override
    public void supprimerPatient(Patient patient) {
        if (patient == null)
            throw new IllegalArgumentException("Aucun patient sélectionné.");
        patientRepository.supprimer(patient);
    }

    @Override
    public List<Patient> getTousLesPatients() {
        return patientRepository.trouverTous();
    }


    public List<Patient> getPatientsParMedecin(long medecinId) {
        List<Patient> tousLesPatients = patientRepository.trouverTous();

        return tousLesPatients.stream()
                .filter(p -> {
                    List<RendezVous> rdvDuPatient = rendezVousService.getTousLesRendezVousParPatient(p.getId());
                    return rdvDuPatient.stream()
                            .anyMatch(rdv -> rdv.getMedecin() != null && rdv.getMedecin().getId() == medecinId);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Patient> rechercherPatients(String motCle) {
        if (motCle == null || motCle.isBlank())
            return patientRepository.trouverTous();
        return patientRepository.trouverParMotCle(motCle.trim());
    }

    private static void validerPatient(Patient patient) {
        if (patient == null)
            throw new IllegalArgumentException("Le patient ne peut pas être null.");
        if (patient.getNom() == null || patient.getNom().isBlank())
            throw new IllegalArgumentException("Le nom du patient est obligatoire.");
        if (patient.getPrenom() == null || patient.getPrenom().isBlank())
            throw new IllegalArgumentException("Le prénom du patient est obligatoire.");
        if (patient.getTelephone() == null || patient.getTelephone().isBlank())
            throw new IllegalArgumentException("Le téléphone du patient est obligatoire.");
        if (patient.getDateNaissance() == null)
            throw new IllegalArgumentException("La date de naissance est obligatoire.");
        if (patient.getSexe() == null)
            throw new IllegalArgumentException("Le sexe du patient est obligatoire.");
    }
}