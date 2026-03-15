package com.example.gestion_clinique_medical.Controller;

import com.example.gestion_clinique_medical.Models.Facture;
import com.example.gestion_clinique_medical.Models.enums.Modepaiement;
import com.example.gestion_clinique_medical.Models.enums.Statutpaiement;
import com.example.gestion_clinique_medical.Repository.Implementation.FactureRepository;
import com.example.gestion_clinique_medical.Service.FactureService;
import com.example.gestion_clinique_medical.Service.IFactureService;
import com.example.gestion_clinique_medical.Service.PdfService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

// --- LES IMPORTS QUI MANQUAIENT (POUR CORRIGER TES ERREURS) ---
import java.util.List;
import java.util.Arrays;
import java.util.Optional;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FactureController {

    private final IFactureService factureService = new FactureService();
    private final FactureRepository factureRepository = new FactureRepository();
    private final PdfService pdfService = new PdfService();
    @FXML private TableView<Facture> tableFactures;
    @FXML private TableColumn<Facture, String> colNumero;
    @FXML private TableColumn<Facture, String> colPatient;
    @FXML private TableColumn<Facture, Double> colMontant;
    @FXML private TableColumn<Facture, String> colDate;
    @FXML private TableColumn<Facture, String> colStatut;

    @FXML
    public void initialize() {
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montantTotal"));


        colPatient.setCellValueFactory(cellData -> {
            var p = cellData.getValue().getConsultation().getPatient();
            return new SimpleStringProperty(p.getPrenom() + " " + p.getNom());
        });


        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        colDate.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDateEmission().format(formatter)));


        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        rafraichirTableau();
    }

    @FXML
    public void handlePayer() {

        Facture selectionnee = tableFactures.getSelectionModel().getSelectedItem();

        if (selectionnee == null) {
            afficherAlerte("Erreur", "Veuillez sélectionner une facture dans le tableau.");
            return;
        }

        if (selectionnee.getStatut() == Statutpaiement.PAYE) {
            afficherAlerte("Info", "Cette facture est déjà réglée.");
            return;
        }


        List<Modepaiement> options = Arrays.asList(Modepaiement.values());
        ChoiceDialog<Modepaiement> dialog = new ChoiceDialog<>(Modepaiement.ESPECES, options);
        dialog.setTitle("Enregistrement du Paiement");
        dialog.setHeaderText("Facture N° " + selectionnee.getNumero());
        dialog.setContentText("Choisissez le mode de paiement :");


        Optional<Modepaiement> result = dialog.showAndWait();

        result.ifPresent(modeChoisi -> {
            try {

                selectionnee.setStatut(Statutpaiement.PAYE);
                selectionnee.setModePaiement(modeChoisi);
                selectionnee.setDatePaiement(LocalDate.now());


                factureRepository.mettreAJour(selectionnee);


                rafraichirTableau();
                afficherAlerte("Succès", "Le paiement en " + modeChoisi + " a été enregistré.");

            } catch (Exception e) {
                afficherAlerte("Erreur DB", "Impossible d'enregistrer le paiement : " + e.getMessage());
            }
        });
    }

    private void rafraichirTableau() {
        tableFactures.setItems(FXCollections.observableArrayList(factureService.getToutesLesFactures()));
    }

    private void afficherAlerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    @FXML
    public void handleImprimerFacture() {

        Facture selectionnee = tableFactures.getSelectionModel().getSelectedItem();

        if (selectionnee == null) {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Sélection requise");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner une facture dans le tableau pour l'imprimer.");
            alert.showAndWait();
            return;
        }

        try {

            pdfService.genererFacturePDF(selectionnee);


            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setContentText("La facture PDF a été générée avec succès ");
            success.showAndWait();

        } catch (Exception e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setContentText("Erreur lors de la génération : " + e.getMessage());
            error.showAndWait();
        }
    }
}