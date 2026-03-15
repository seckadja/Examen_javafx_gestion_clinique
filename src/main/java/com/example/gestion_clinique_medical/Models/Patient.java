package com.example.gestion_clinique_medical.Models;

import javax.persistence.*;
import com.example.gestion_clinique_medical.Models.enums.Sexe;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;

import java.util.List;
import lombok.Data;
import lombok.ToString;

@Data
@Entity
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String telephone;
    private String email;
    private String adresse;
    private String groupeSanguin;
    private String antecedentsMedicaux;
    @Enumerated(EnumType.STRING)
    private Sexe sexe;

    @ToString.Exclude
    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<com.example.gestion_clinique_medical.Models.RendezVous> rendezVousList = new ArrayList<>();

    @ToString.Exclude
    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Consultation> consultations = new ArrayList<>();

    @Override
    public String toString() {
        return prenom + " " + nom;
    }

    public int getAge() {
        if (this.dateNaissance == null) return 0;
        return Period.between(this.dateNaissance, LocalDate.now()).getYears();
    }
}