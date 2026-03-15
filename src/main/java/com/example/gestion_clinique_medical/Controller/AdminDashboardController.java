package com.example.gestion_clinique_medical.Controller;
import com.example.gestion_clinique_medical.Models.RendezVous;
import com.example.gestion_clinique_medical.Models.SessionUtilisateur;
import com.example.gestion_clinique_medical.Models.enums.Role;
import com.example.gestion_clinique_medical.Repository.Implementation.RendezVousRepository;
import com.example.gestion_clinique_medical.Service.AuthService;
import com.example.gestion_clinique_medical.Service.Dashboardservice;
import com.example.gestion_clinique_medical.Utils.Navigation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class AdminDashboardController {
    @FXML private Label labelDateHeure;
    @FXML private Label labelBienvenueHeader;
    @FXML private Label labelNomUtilisateur;
    @FXML private Label labelRole;
    @FXML private Button btnUtilisateurs;
    @FXML private Button btnMedecins;
    @FXML private Label statTotalPatients;
    @FXML private Label statRdvAujourdhui;
    @FXML private Label statConsultations;
    @FXML private Label statFacturesNonPayees;
    @FXML private TableView<RendezVous> tableRdv;
    @FXML private TableColumn<RendezVous, String> colPatient;
    @FXML private TableColumn<RendezVous, String> colMedecin;
    @FXML private TableColumn<RendezVous, String> colHeure;
    @FXML private TableColumn<RendezVous, String> colMotif;
    @FXML private TableColumn<RendezVous, String> colStatut;
    @FXML private BarChart<String, Number> graphPatients;
    @FXML private BarChart<String, Number> graphRdv;
    private AuthService authService;
    private Dashboardservice dashboardService;

    @FXML
    public void initialize() {
        authService = new AuthService();
        dashboardService = new Dashboardservice();
        SessionUtilisateur session = SessionUtilisateur.getInstance();
        labelNomUtilisateur.setText(session.getNomComplet());
        labelBienvenueHeader.setText(session.getNomComplet());
        labelRole.setText(session.getRole() != null ? session.getRole().name() : "");
        if (session.getRole() != Role.ADMIN) {
            btnUtilisateurs.setVisible(false);
            btnUtilisateurs.setManaged(false);
        }
        demarrerHorloge();
        afficherStatistiques();
        afficherTableauRdv();
        afficherGraphiques();
    }

    private void demarrerHorloge() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss");
        Timeline horloge = new Timeline(
                new KeyFrame(Duration.seconds(1), event -> {
                    String maintenant = LocalDateTime.now().format(format);
                    labelDateHeure.setText(maintenant);
                })
        );
        horloge.setCycleCount(Timeline.INDEFINITE);
        horloge.play();
    }

    private void afficherStatistiques() {
        try {
            int nbPatients  = dashboardService.getTotalPatients();
            long nbRdv      = dashboardService.getRdvAujourdhui();
            int nbConsult   = dashboardService.getTotalConsultations();
            int nbFactures  = dashboardService.getFacturesNonPayees();
            statTotalPatients.setText(String.valueOf(nbPatients));
            statRdvAujourdhui.setText(String.valueOf(nbRdv));
            statConsultations.setText(String.valueOf(nbConsult));
            statFacturesNonPayees.setText(String.valueOf(nbFactures));
        } catch (Exception e) {
            System.err.println("Une erreur de chargement statistique : " + e.getMessage());
        }
    }

    private void afficherTableauRdv() {
        colPatient.setCellValueFactory(cellData -> {
            RendezVous rdv = cellData.getValue();
            if (rdv.getPatient() == null) return new SimpleStringProperty("-");
            return new SimpleStringProperty(rdv.getPatient().getPrenom() + " " + rdv.getPatient().getNom());
        });
        colMedecin.setCellValueFactory(cellData -> {
            RendezVous rdv = cellData.getValue();
            if (rdv.getMedecin() == null) return new SimpleStringProperty("-");
            return new SimpleStringProperty("Dr. " + rdv.getMedecin().getNom());
        });
        colHeure.setCellValueFactory(cellData -> {
            String heure = cellData.getValue().getHeure() != null
                    ? cellData.getValue().getHeure().toString() : "-";
            return new SimpleStringProperty(heure);
        });
        colMotif.setCellValueFactory(cellData -> {
            String motif = cellData.getValue().getMotif() != null
                    ? cellData.getValue().getMotif() : "-";
            return new SimpleStringProperty(motif);
        });
        colStatut.setCellValueFactory(cellData -> {
            String statut = cellData.getValue().getStatut() != null
                    ? cellData.getValue().getStatut().name() : "-";
            return new SimpleStringProperty(statut);
        });
        try {
            List<RendezVous> listeRdv = dashboardService.getRdvDuJour();
            tableRdv.setItems(FXCollections.observableArrayList(listeRdv));
        } catch (Exception e) {
            System.err.println("Erreur chargement RDV : " + e.getMessage());
        }
    }

    private void afficherGraphiques() {
        try {
            Map<String, Integer> donneesPatients = dashboardService.getPatientsParJour();
            XYChart.Series<String, Number> seriePatients = new XYChart.Series<>();
            for (Map.Entry<String, Integer> entree : donneesPatients.entrySet()) {
                seriePatients.getData().add(new XYChart.Data<>(entree.getKey(), entree.getValue()));
            }
            graphPatients.getData().clear();
            graphPatients.getData().add(seriePatients);

            Map<String, Integer> donneesRdv = dashboardService.getRdvParJour();
            XYChart.Series<String, Number> serieRdv = new XYChart.Series<>();
            for (Map.Entry<String, Integer> entree : donneesRdv.entrySet()) {
                serieRdv.getData().add(new XYChart.Data<>(entree.getKey(), entree.getValue()));
            }
            graphRdv.getData().clear();
            graphRdv.getData().add(serieRdv);
        } catch (Exception e) {
            System.err.println("Erreur de chargement graphique : " + e.getMessage());
        }
    }

    @FXML
    public void afficherAccueil(ActionEvent actionEvent) {
    }

    @FXML
    public void ouvrirRendezVous(ActionEvent actionEvent) {
        Navigation.ouvrirFenetre("/views/Rendezvous.fxml", "Rendezvous");
    }

    @FXML
    public void ouvrirConsultations(ActionEvent actionEvent) {
        Navigation.ouvrirFenetre("/views/Consultations.fxml", "Gestions des Consultations");
    }

    @FXML
    public void ouvrirFactures(ActionEvent actionEvent) {
        Navigation.ouvrirFenetre("/views/Facture.fxml", "Gestion de la Facturation");
    }

    @FXML
    public void ouvrirPatients() {
        Navigation.ouvrirFenetre("/views/Patients.fxml", "Patients");
    }

    @FXML
    public void ouvrirMedecins() {
        Navigation.ouvrirFenetre("/views/Medecins.fxml", "Médecins");
    }

    @FXML
    public void ouvrirUtilisateurs() {
        Navigation.ouvrirFenetre("/views/utilisateurs.fxml", "Utilisateurs");
    }

    @FXML
    public void seDeconnecter() {
        authService.deconnecter();
        Stage stage = (Stage) labelDateHeure.getScene().getWindow();
        Navigation.changerFenetre("/views/login.fxml", "Connexion", stage);
    }
}