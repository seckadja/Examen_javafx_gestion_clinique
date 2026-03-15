package com.example.gestion_clinique_medical.Models;

import javax.persistence.*;
import com.example.gestion_clinique_medical.Models.enums.Role;
import lombok.Data;
import lombok.Setter;

@Data
@Entity
@Table(name = "utilisateurs")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Setter
    private String username;
    @Setter
    private String motDePasseHash;
    @Setter
    private String nom;
    @Setter
    private String prenom;
    @Setter
    private String email;


    @Setter
    @Enumerated(EnumType.STRING)
    private Role role;

    public Utilisateur() {
    }
    public Utilisateur(String username, String motDePasseHash, String nom,
                       String prenom, String email, Role role) {
        this.username       = username;
        this.motDePasseHash = motDePasseHash;
        this.nom            = nom;
        this.prenom         = prenom;
        this.email          = email;
        this.role           = role;
    }

    public int getId()                                  { return id; }
    public void setId(Long id)                           { this.id = Math.toIntExact(id); }
    public String getUsername()                          { return username; }

    public String getMotDePasseHash()                    { return motDePasseHash; }

    public String getNom()                               { return nom; }

    public String getPrenom()                            { return prenom; }

    public String getEmail()                             { return email; }

    public Role getRole()                                { return role; }

    public String getNomComplet() { return prenom + " " + nom; }

    public void setPassword(String hashedPw) {

    }
}
