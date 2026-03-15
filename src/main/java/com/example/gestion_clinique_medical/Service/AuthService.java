package com.example.gestion_clinique_medical.Service;

import com.example.gestion_clinique_medical.Models.SessionUtilisateur;
import com.example.gestion_clinique_medical.Models.Utilisateur;
import com.example.gestion_clinique_medical.Models.enums.Role;
import com.example.gestion_clinique_medical.Repository.IUtilisateurRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.UtilisateurRepository;
import com.example.gestion_clinique_medical.Utils.PasswordUtil;

public class AuthService {

    private final IUtilisateurRepository utilisateurRepository = new UtilisateurRepository();

    public boolean connecter(String username, String motDePasse) {

        if (username == null || username.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            return false;
        }


        Utilisateur utilisateur = utilisateurRepository
                .trouverParUsername(username)
                .orElse(null);

        if (utilisateur == null) {
            return false;
        }

        if (!PasswordUtil.verifier(motDePasse, utilisateur.getMotDePasseHash())) {
            return false;
        }

        SessionUtilisateur.getInstance().connecter(utilisateur);
        return true;
    }

    public void initialiserAdminParDefaut() {
        boolean adminExiste = utilisateurRepository
                .trouverParUsername("admin")
                .isPresent();

        if (!adminExiste) {
            Utilisateur admin = new Utilisateur(
                    "admin",
                    PasswordUtil.hasher("admin123"),
                    "Admin",
                    "Super",
                    "admin@clinique.com",
                    Role.ADMIN
            );
            utilisateurRepository.sauvegarder(admin);
            System.out.println("le compte admin est créé : username=admin / password=admin123");
        }
    }

    public void deconnecter() {
        SessionUtilisateur.getInstance().deconnecter();
    }
}