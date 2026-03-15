package com.example.gestion_clinique_medical.Repository;
import com.example.gestion_clinique_medical.Models.Facture;
import java.util.List;
import java.util.Optional;

public interface IFactureRepository {
    void sauvegarder(Facture facture);
    void mettreAJour(Facture facture);
    Optional<Facture> trouverParId(Integer id);
    List<Facture> trouverToutes();
    List<Facture> trouverParPatient(Integer patientId);
}