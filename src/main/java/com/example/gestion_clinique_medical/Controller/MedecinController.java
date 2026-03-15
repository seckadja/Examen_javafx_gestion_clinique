package com.example.gestion_clinique_medical.Controller;
import com.example.gestion_clinique_medical.Models.Medecin;
import com.example.gestion_clinique_medical.Repository.Implementation.MedecinRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.MedecinRepository;
import com.example.gestion_clinique_medical.Service.IMedecinService;
import com.example.gestion_clinique_medical.Service.MedecinService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class MedecinController {

    private final IMedecinService medecinService =
            new MedecinService(new MedecinRepository());

    @FXML private TableView<Medecin>            tableMedecins;
    @FXML private TableColumn<Medecin, Integer> colId;
    @FXML private TableColumn<Medecin, String>  colNom;
    @FXML private TableColumn<Medecin, String>  colPrenom;
    @FXML private TableColumn<Medecin, String>  colSpecialite;
    @FXML private TableColumn<Medecin, String>  colTelephone;
    @FXML private TableColumn<Medecin, String>  colEmail;

    @FXML private TextField champNom;
    @FXML private TextField champPrenom;
    @FXML private TextField champSpecialite;
    @FXML private TextField champTelephone;
    @FXML private TextField champEmail;
    @FXML private TextField champRecherche;
    @FXML private Label     labelMessage;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colSpecialite.setCellValueFactory(new PropertyValueFactory<>("specialite"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        tableMedecins.getSelectionModel().selectedItemProperty().addListener(
                (obs, ancien, nouveau) -> { if (nouveau != null) remplirFormulaire(nouveau); }
        );
        afficherMedecins();
    }

    @FXML
    public void handleAjouter() {
        try {
            medecinService.ajouterMedecin(construireMedecinDepuisFormulaire());
            afficherMedecins();
            viderFormulaire();
            afficherMessage("Médecin ajouté avec succès.", "green");
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), "red");
        }
        afficherMedecins();
    }

    @FXML
    public void handleModifier() {
        Medecin selected = tableMedecins.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherMessage("Veuillez sélectionner un médecin.", "red"); return; }
        try {
            selected.setNom(champNom.getText());
            selected.setPrenom(champPrenom.getText());
            selected.setSpecialite(champSpecialite.getText());
            selected.setTelephone(champTelephone.getText());
            selected.setEmail(champEmail.getText());
            medecinService.modifierMedecin(selected);
            afficherMedecins();
            afficherMessage("Médecin modifié avec succès.", "green");
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), "red");
        }
    }

    @FXML
    public void handleSupprimer() {
        Medecin selected = tableMedecins.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherMessage("Veuillez sélectionner un médecin.", "red"); return; }
        medecinService.supprimerMedecin(selected);
        afficherMedecins();
        viderFormulaire();
        afficherMessage("Médecin supprimé.", "orange");
    }

    @FXML
    public void handleRechercher() {
        tableMedecins.setItems(FXCollections.observableArrayList(
                medecinService.rechercherMedecins(champRecherche.getText())
        ));
    }

    @FXML
    public void handleAfficherTous() {
        afficherMedecins();
        champRecherche.clear();
    }

    @FXML
    public void viderFormulaire() {
        champNom.clear(); champPrenom.clear(); champSpecialite.clear();
        champTelephone.clear(); champEmail.clear(); champRecherche.clear();
        tableMedecins.getSelectionModel().clearSelection();
        labelMessage.setText("");
    }

    private void afficherMedecins() {
        tableMedecins.setItems(FXCollections.observableArrayList(medecinService.getTousLesMedecins()));
    }

    private Medecin construireMedecinDepuisFormulaire() {
        Medecin m = new Medecin();
        m.setNom(champNom.getText());
        m.setPrenom(champPrenom.getText());
        m.setSpecialite(champSpecialite.getText());
        m.setTelephone(champTelephone.getText());
        m.setEmail(champEmail.getText());
        return m;
    }

    private void remplirFormulaire(Medecin m) {
        champNom.setText(m.getNom());
        champPrenom.setText(m.getPrenom());
        champSpecialite.setText(m.getSpecialite());
        champTelephone.setText(m.getTelephone());
        champEmail.setText(m.getEmail());
    }

    private void afficherMessage(String message, String couleur) {
        labelMessage.setText(message);
        labelMessage.setStyle("-fx-text-fill: " + couleur + "; -fx-font-size: 12px;");
    }
}
