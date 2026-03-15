package com.example.gestion_clinique_medical.Repository;

import com.example.gestion_clinique_medical.Models.Utilisateur;

import java.util.List;
import java.util.Optional;


public interface IUtilisateurRepository {

    void sauvegarder(Utilisateur utilisateur);

    Optional<Utilisateur> trouverParUsername(String username);

    List<Utilisateur> findAll();
}
