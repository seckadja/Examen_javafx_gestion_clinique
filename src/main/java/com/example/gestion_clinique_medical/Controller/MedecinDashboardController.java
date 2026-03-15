package com.example.gestion_clinique_medical.Controller;

import com.example.gestion_clinique_medical.Models.Consultation;
import com.example.gestion_clinique_medical.Models.Medecin;
import com.example.gestion_clinique_medical.Models.RendezVous;
import com.example.gestion_clinique_medical.Models.SessionUtilisateur;
import com.example.gestion_clinique_medical.Service.AuthService;
import com.example.gestion_clinique_medical.Service.Dashboardservice;
import com.example.gestion_clinique_medical.Utils.Navigation;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class MedecinDashboardController {

    @FXML private Label labelDateHeure;
    @FXML private Label labelNomUtilisateur;
    @FXML private Label statConsultationsJour;
    @FXML private Label statPatientsSuivis;
    @FXML private Label statOrdonnancesJour;

    @FXML private TableView<RendezVous> tableMesRdv;
    @FXML private TableColumn<RendezVous, String> colHeure;
    @FXML private TableColumn<RendezVous, String> colPatient;
    @FXML private TableColumn<RendezVous, String> colMotif;
    @FXML private TableColumn<RendezVous, String> colStatut;

    private AuthService authService;
    private Dashboardservice dashboardService;

    @FXML
    public void initialize() {

        authService = new AuthService();
        dashboardService = new Dashboardservice();

        SessionUtilisateur session = SessionUtilisateur.getInstance();
        labelNomUtilisateur.setText("Dr. " + session.getNomComplet());

        demarrerHorloge();
        configurerTableau();
        chargerDonneesMedecin();
    }

    private void demarrerHorloge() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss");

        Timeline horloge = new Timeline(
                new KeyFrame(Duration.seconds(1), event -> {
                    labelDateHeure.setText(LocalDateTime.now().format(format));
                })
        );

        horloge.setCycleCount(Timeline.INDEFINITE);
        horloge.play();
    }

    private void configurerTableau() {

        colHeure.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getHeure() != null
                                ? cellData.getValue().getHeure().toString()
                                : "-"
                ));

        colPatient.setCellValueFactory(cellData -> {

            RendezVous rdv = cellData.getValue();

            if (rdv.getPatient() == null)
                return new SimpleStringProperty("Inconnu");

            return new SimpleStringProperty(
                    rdv.getPatient().getPrenom() + " " + rdv.getPatient().getNom()
            );
        });

        colMotif.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getMotif() != null
                                ? cellData.getValue().getMotif()
                                : "-"
                ));

        colStatut.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getStatut() != null
                                ? cellData.getValue().getStatut().name()
                                : "-"
                ));
    }

    private void chargerDonneesMedecin() {
        try {
            int utilisateurId = SessionUtilisateur.getInstance().getId();

            Medecin medecinConnecte = dashboardService.getMedecinParUtilisateur(utilisateurId);
            if (medecinConnecte == null) {
                System.out.println("Aucun médecin trouvé");
                return;
            }

            List<RendezVous> tousMesRdv = dashboardService.getRendezVousDuMedecin(medecinConnecte.getId());


            List<RendezVous> rdvAujourdhui = tousMesRdv.stream()
                    .filter(r -> r.getDate() != null && r.getDate().equals(LocalDate.now()))
                    .collect(Collectors.toList());

            tableMesRdv.setItems(FXCollections.observableArrayList(rdvAujourdhui));
            statConsultationsJour.setText(String.valueOf(rdvAujourdhui.size()));
            statPatientsSuivis.setText("...");
            statOrdonnancesJour.setText("0");

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du dashboard : " + e.getMessage());
            e.printStackTrace();
        }
    }



    @FXML
    public void ouvrirMesConsultations(ActionEvent actionEvent) {

        Navigation.ouvrirFenetre(
                "/views/Consultations.fxml",
                "Mes Consultations"
        );
    }

    @FXML
    public void ouvrirDossiersPatients(ActionEvent actionEvent) {

        Navigation.ouvrirFenetre(
                "/views/Patients.fxml",
                "Dossiers Patients"
        );
    }

    @FXML
    public void seDeconnecter() {

        authService.deconnecter();

        Stage stage =
                (Stage) labelDateHeure.getScene().getWindow();

        Navigation.changerFenetre(
                "/views/login.fxml",
                "Connexion",
                stage
        );
    }
}

