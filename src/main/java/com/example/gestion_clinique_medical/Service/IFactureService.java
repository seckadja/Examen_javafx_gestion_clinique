package com.example.gestion_clinique_medical.Service;
import com.example.gestion_clinique_medical.Models.Consultation;
import  com.example.gestion_clinique_medical.Models.Facture;
import java.util.List;

public interface IFactureService {
    void genererFacture(Facture facture);
    void encaisserFacture(Integer id);
    List<Facture> getToutesLesFactures();
    List<Facture> getFacturesParPatient(Integer patientId);


    void genererFacture(Consultation consultation);
}
