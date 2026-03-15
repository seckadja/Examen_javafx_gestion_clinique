package com.example.gestion_clinique_medical.Models;


import com.example.gestion_clinique_medical.Models.enums.Modepaiement;
import com.example.gestion_clinique_medical.Models.enums.Statutpaiement;

import javax.persistence.*;
import java.time.LocalDate;
import lombok.Data;

@Data
@Entity
@Table(name = "factures")
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String numero;
    private LocalDate dateEmission = LocalDate.now();
    private Double montantTotal;
    private LocalDate datePaiement;


    @Enumerated(EnumType.STRING)
    private Modepaiement modePaiement;

    @Enumerated(EnumType.STRING)
    private Statutpaiement statut = Statutpaiement.NON_PAYE;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consultation_id")
    private Consultation consultation;

    public Facture() {
    }
    public boolean estEnAttente() {
        return this.statut == Statutpaiement.NON_PAYE;
    }
}
