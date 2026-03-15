package com.example.gestion_clinique_medical.Service;

import com.example.gestion_clinique_medical.Models.RendezVous;
import java.util.List;

public interface IRendezVousService {
    void planifierRendezVous(RendezVous rdv);
    void modifierRendezVous(RendezVous rdv);
    void annulerRendezVous(RendezVous rdv);

    List<RendezVous> getTousLesRendezVousParPatient(Long patientId);
    List<RendezVous> getRendezVousDuJour();
    List<RendezVous> getRendezVousParMedecin(int medecinId);
    List<RendezVous> getTousLesRendezVous();
}