package com.example.gestion_clinique_medical.Models;


import javax.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;


@Data
@Entity
@Table(name = "consultations")
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private LocalDateTime dateHeure = LocalDateTime.now();
    private String diagnostic;
    private String observations;
    private String prescription;
    @Setter
    @Getter
    private Double prixConsultation;
    @Setter
    private Double tauxRemise;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private com.example.gestion_clinique_medical.Models.Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medecin_id")
    private com.example.gestion_clinique_medical.Models.Medecin medecin;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rendez_vous_id")
    private com.example.gestion_clinique_medical.Models.RendezVous rendezVous;

    @OneToOne(mappedBy = "consultation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Facture facture;

    public Consultation() {
    }


}
