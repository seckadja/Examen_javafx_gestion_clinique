package com.example.gestion_clinique_medical.Models;

import javax.persistence.*;
import com.example.gestion_clinique_medical.Models.enums.StatutRendezVous;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Data;

@Data
@Entity
@Table(name = "rendez_vous")
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private LocalDate date;
    private LocalTime heure;
    private String motif;

    @Enumerated(EnumType.STRING)
    private StatutRendezVous statut = StatutRendezVous.PROGRAMME;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medecin_id")
    private com.example.gestion_clinique_medical.Models.Medecin medecin;

    @OneToOne(mappedBy = "rendezVous", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Consultation consultation;

    public RendezVous() {
    }

    public String getStatutCalculé() {
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime heureRDV = LocalDateTime.of(this.date, this.heure);


        if (this.statut == StatutRendezVous.TERMINE) {
            return "TERMINÉ";
        }


        if (heureRDV.isBefore(maintenant) && this.statut == StatutRendezVous.PROGRAMME) {
            return "PASSÉ ";
        }


        return this.statut.toString();
    }
}
