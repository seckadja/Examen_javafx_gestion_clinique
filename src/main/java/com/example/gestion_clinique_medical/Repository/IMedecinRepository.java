package com.example.gestion_clinique_medical.Repository;
import com.example.gestion_clinique_medical.Models.Medecin;

import com.example.gestion_clinique_medical.Models.Medecin;

import java.util.List;

public interface IMedecinRepository extends GenericDAO<Medecin, Integer> {
    Medecin trouverParUtilisateurId(int utilisateurId);
    List<Medecin> trouverParMotCle(String motCle);
}