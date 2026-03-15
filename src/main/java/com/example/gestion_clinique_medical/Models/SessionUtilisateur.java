package com.example.gestion_clinique_medical.Models;

import com.example.gestion_clinique_medical.Models.enums.Role;

public class SessionUtilisateur {

    private static SessionUtilisateur instance;

    private int id;
    private String username;
    private String nom;
    private String prenom;
    private String email;
    private Role role;

    private SessionUtilisateur() {}

    public static SessionUtilisateur getInstance() {
        if (instance == null) {
            instance = new SessionUtilisateur();
        }
        return instance;
    }

    public void connecter(Utilisateur utilisateur) {
        this.id       = utilisateur.getId();
        this.username = utilisateur.getUsername();
        this.nom      = utilisateur.getNom();
        this.prenom   = utilisateur.getPrenom();
        this.email    = utilisateur.getEmail();
        this.role     = utilisateur.getRole();
    }

    public void deconnecter() {
        this.id       = 0;
        this.username = null;
        this.nom      = null;
        this.prenom   = null;
        this.email    = null;
        this.role     = null;
    }

    public boolean estConnecte() { return username != null; }

    public int    getId()         { return id; }
    public String getUsername()   { return username; }
    public String getNom()        { return nom; }
    public String getPrenom()     { return prenom; }
    public String getEmail()      { return email; }
    public Role   getRole()       { return role; }
    public String getNomComplet() { return prenom + " " + nom; }

    public Utilisateur getUtilisateur() {
        if (!estConnecte()) return null;

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId((long) this.id);

        utilisateur.setUsername(this.username);
        utilisateur.setNom(this.nom);
        utilisateur.setPrenom(this.prenom);
        utilisateur.setEmail(this.email);
        utilisateur.setRole(this.role);

        return utilisateur;
    }
}
