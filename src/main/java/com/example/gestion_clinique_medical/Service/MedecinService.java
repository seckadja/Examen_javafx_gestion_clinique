package com.example.gestion_clinique_medical.Service;
import com.example.gestion_clinique_medical.Models.Medecin;
import com.example.gestion_clinique_medical.Repository.IMedecinRepository;

import java.util.List;

public class MedecinService implements IMedecinService {

    private final IMedecinRepository medecinRepository;

    public MedecinService(IMedecinRepository medecinRepository) {
        this.medecinRepository = medecinRepository;
    }

    @Override
    public void ajouterMedecin(Medecin medecin) {
        validerMedecin(medecin);
        medecinRepository.sauvegarder(medecin);
    }

    @Override
    public void modifierMedecin(Medecin medecin) {
        if (medecin.getId() <= 0)
            throw new IllegalArgumentException("L'identifiant du médecin est invalide.");
        validerMedecin(medecin);
        medecinRepository.mettrAJour(medecin);
    }

    @Override
    public void supprimerMedecin(Medecin medecin) {
        if (medecin == null)
            throw new IllegalArgumentException("Aucun médecin sélectionné.");
        medecinRepository.supprimer(medecin);
    }

    @Override
    public List<Medecin> getTousLesMedecins() {
        return medecinRepository.trouverTous();
    }

    @Override
    public List<Medecin> rechercherMedecins(String motCle) {
        if (motCle == null || motCle.isBlank())
            return medecinRepository.trouverTous();
        return medecinRepository.trouverParMotCle(motCle.trim());
    }

    private static void validerMedecin(Medecin medecin) {
        if (medecin == null)
            throw new IllegalArgumentException("Le médecin ne peut pas être null.");
        if (medecin.getNom() == null || medecin.getNom().isBlank())
            throw new IllegalArgumentException("Le nom du médecin est obligatoire.");
        if (medecin.getPrenom() == null || medecin.getPrenom().isBlank())
            throw new IllegalArgumentException("Le prénom du médecin est obligatoire.");
        if (medecin.getTelephone() == null || medecin.getTelephone().isBlank())
            throw new IllegalArgumentException("Le téléphone du médecin est obligatoire.");
        if (medecin.getSpecialite() == null || medecin.getSpecialite().isBlank())
            throw new IllegalArgumentException("La spécialité du médecin est obligatoire.");
        if (medecin.getEmail() == null || medecin.getEmail().isBlank())
            throw new IllegalArgumentException("L'email du médecin est obligatoire.");
    }
}
