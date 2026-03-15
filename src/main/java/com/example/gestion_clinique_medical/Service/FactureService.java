package com.example.gestion_clinique_medical.Service;



import com.example.gestion_clinique_medical.Models.Consultation;
import com.example.gestion_clinique_medical.Models.Facture;
import com.example.gestion_clinique_medical.Models.enums.Statutpaiement;
import com.example.gestion_clinique_medical.Repository.IFactureRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.FactureRepository;

import java.time.LocalDate;
import java.util.List;

public class FactureService implements IFactureService {

    private final IFactureRepository factureRepository;

    public FactureService() {
        this.factureRepository = new FactureRepository();
    }

    @Override
    public void genererFacture(Facture facture) {
        if (facture.getMontantTotal() <= 0) {
            throw new RuntimeException("Le montant de la facture doit être positif.");
        }
        factureRepository.sauvegarder(facture);
    }

    @Override
    public void encaisserFacture(Integer id) {
        factureRepository.trouverParId(id).ifPresent(f -> {
            f.setStatut(Statutpaiement.PAYE);
            f.setDatePaiement(LocalDate.now());
            factureRepository.mettreAJour(f);
        });
    }

    @Override
    public List<Facture> getToutesLesFactures() {
        return factureRepository.trouverToutes();
    }

    @Override
    public List<Facture> getFacturesParPatient(Integer patientId) {
        return factureRepository.trouverParPatient(patientId);
    }

    @Override
    public void genererFacture(Consultation consultation) {
        Facture nouvelleFacture = new Facture();
        nouvelleFacture.setConsultation(consultation);
        nouvelleFacture.setNumero("FACT-" + System.currentTimeMillis());


        Double prixBase = (consultation.getPrixConsultation() != null) ? consultation.getPrixConsultation() : 0.0;


        Double tauxApplique = 0.0;
        int age = consultation.getPatient().getAge();

        if (consultation.getTauxRemise() != null && consultation.getTauxRemise() > 0) {

            tauxApplique = consultation.getTauxRemise();
        } else {

            if (age < 12) {
                tauxApplique = 0.20; // 20%
            } else if (age > 65) {
                tauxApplique = 0.30; // 30%
            }
        }


        Double montantRemise = prixBase * tauxApplique;
        Double montantFinal = prixBase - montantRemise;


        nouvelleFacture.setMontantTotal(montantFinal);
        nouvelleFacture.setStatut(Statutpaiement.NON_PAYE);
        nouvelleFacture.setDateEmission(LocalDate.now());

        factureRepository.sauvegarder(nouvelleFacture);
    }
}
