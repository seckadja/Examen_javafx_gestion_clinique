package com.example.gestion_clinique_medical.Models;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lombok.Data;
import lombok.ToString;

@Data
@Entity
@Table(name = "medecins")
public class Medecin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String specialite;

    @OneToOne
    @JoinColumn(name = "utilisateur_id")
    private com.example.gestion_clinique_medical.Models.Utilisateur utilisateur;

    @OneToMany(mappedBy = "medecin", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<RendezVous> rendezVousList = new HashSet<>();

    @OneToMany(mappedBy = "medecin", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Consultation> consultations = new HashSet<>();


    @Override
    public String toString() {
        return "Dr. " + prenom + " " + nom;
    }
}
