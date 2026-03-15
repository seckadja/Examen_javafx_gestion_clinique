package com.example.gestion_clinique_medical.Service;
import com.example.gestion_clinique_medical.Models.Medecin;

import java.util.List;

public interface IMedecinService {

    void ajouterMedecin(Medecin medecin);

    void modifierMedecin(Medecin medecin);

    void supprimerMedecin(Medecin medecin);

    List<Medecin> getTousLesMedecins();

    List<Medecin> rechercherMedecins(String motCle);
}
