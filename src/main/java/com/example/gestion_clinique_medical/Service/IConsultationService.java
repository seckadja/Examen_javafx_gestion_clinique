package com.example.gestion_clinique_medical.Service;

import com.example.gestion_clinique_medical.Models.Consultation;
import java.util.List;

public interface IConsultationService {
    void enregistrerConsultation(Consultation consultation);
    void modifierConsultation(Consultation consultation);
    void supprimerConsultation(Consultation consultation);
    List<Consultation> getToutesLesConsultations();

}
