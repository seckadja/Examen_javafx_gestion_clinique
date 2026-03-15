package com.example.gestion_clinique_medical.Controller;

import com.example.gestion_clinique_medical.Models.Facture;
import com.example.gestion_clinique_medical.Models.RendezVous;
import com.example.gestion_clinique_medical.Models.SessionUtilisateur;
import com.example.gestion_clinique_medical.Repository.Implementation.FactureRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.RendezVousRepository;
import com.example.gestion_clinique_medical.Service.FactureService;
import com.example.gestion_clinique_medical.Service.IFactureService;
import com.example.gestion_clinique_medical.Service.IRendezVousService;
import com.example.gestion_clinique_medical.Service.RendezVousService;
import com.example.gestion_clinique_medical.Utils.Navigation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class ReceptionnisteDashboardController {


    private final IRendezVousService rendezVousService = new RendezVousService(new RendezVousRepository());
    private final IFactureService factureService = new FactureService();

    @FXML private Label labelNomUtilisateur;
    @FXML private Label labelDateHeure;
    @FXML private Label statRdvAujourdhui;
    @FXML private Label statPatientsArrives;
    @FXML private Label statFacturesAttente;
    @FXML private TableView<RendezVous> tableRdv;

    @FXML
    public void initialize() {

        SessionUtilisateur session = SessionUtilisateur.getInstance();
        if (session.estConnecte()) {
            labelNomUtilisateur.setText(session.getNomComplet());
        }
        lancerHorloge();
        actualiserStatistiques();
    }

    private void lancerHorloge() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy - HH:mm:ss");
        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            if (labelDateHeure != null) {
                labelDateHeure.setText(LocalDateTime.now().format(formatter));
            }
        }), new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    private void actualiserStatistiques() {
        LocalDate aujourdhui = LocalDate.now();
        List<RendezVous> tousLesRdv = rendezVousService.getTousLesRendezVous();

        long nbRdv = tousLesRdv.stream()
                .filter(rdv -> rdv.getDate() != null && rdv.getDate().equals(aujourdhui))
                .count();


        long nbArrives = tousLesRdv.stream()
                .filter(rdv -> rdv.getDate() != null && rdv.getDate().equals(aujourdhui)
                        && "ARRIVE".equalsIgnoreCase(String.valueOf(rdv.getStatut())))
                .count();

        long nbFactures = factureService.getToutesLesFactures().stream()
                .filter(Facture::estEnAttente)
                .count();

        statRdvAujourdhui.setText(String.valueOf(nbRdv));
        statPatientsArrives.setText(String.valueOf(nbArrives));
        statFacturesAttente.setText(String.valueOf(nbFactures));


        if (tableRdv != null) {
            List<RendezVous> rdvDuJour = tousLesRdv.stream()
                    .filter(rdv -> rdv.getDate() != null && rdv.getDate().equals(aujourdhui))
                    .collect(Collectors.toList());
            tableRdv.setItems(FXCollections.observableArrayList(rdvDuJour));
        }
    }

    @FXML
    private void seDeconnecter() {
        SessionUtilisateur.getInstance().deconnecter();
        Stage stage = (Stage) labelNomUtilisateur.getScene().getWindow();
        Navigation.changerFenetre("/views/login.fxml", "Connexion", stage);
    }

    @FXML private void ouvrirRendezVous() { Navigation.allerVersRendezVous(); }
    @FXML private void ouvrirPatients() { Navigation.allerVersPatients(); }
    @FXML private void ouvrirFactures() { Navigation.allerVersFacturation(); }
}