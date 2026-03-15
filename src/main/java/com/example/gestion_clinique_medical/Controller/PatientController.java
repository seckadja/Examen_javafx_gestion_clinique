package com.example.gestion_clinique_medical.Controller;

import com.example.gestion_clinique_medical.Models.Medecin;
import com.example.gestion_clinique_medical.Models.Patient;
import com.example.gestion_clinique_medical.Models.RendezVous;
import com.example.gestion_clinique_medical.Models.SessionUtilisateur;
import com.example.gestion_clinique_medical.Models.enums.Sexe;
import com.example.gestion_clinique_medical.Models.enums.Role;
import com.example.gestion_clinique_medical.Repository.Implementation.MedecinRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.PatientRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.RendezVousRepository;
import com.example.gestion_clinique_medical.Service.IMedecinService;
import com.example.gestion_clinique_medical.Service.IPatientService;
import com.example.gestion_clinique_medical.Service.MedecinService;
import com.example.gestion_clinique_medical.Service.PatientService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class PatientController {

    private final IPatientService patientService = new PatientService(new PatientRepository());
    private final IMedecinService medecinService = new MedecinService(new MedecinRepository());
    private final RendezVousRepository rdvRepository = new RendezVousRepository();

    @FXML private TableView<Patient>            tablePatients;
    @FXML private TableColumn<Patient, Integer> colId;
    @FXML private TableColumn<Patient, String>  colNom;
    @FXML private TableColumn<Patient, String>  colPrenom;
    @FXML private TableColumn<Patient, LocalDate> colDateNaissance;
    @FXML private TableColumn<Patient, String>  colTelephone;
    @FXML private TableColumn<Patient, String>  colSexe;
    @FXML private TableColumn<Patient, String>  colGroupeSanguin;
    @FXML private TableColumn<Patient, String>  colAdresse;
    @FXML private TableColumn<Patient, String>  colEmail;
    @FXML private TableColumn<Patient, String>  colAntecedents;

    @FXML private TextField      champNom;
    @FXML private TextField      champPrenom;
    @FXML private DatePicker     champDateNaissance;
    @FXML private TextField      champTelephone;
    @FXML private TextField      champEmail;
    @FXML private TextField      champAdresse;
    @FXML private TextField      champGroupeSanguin;
    @FXML private TextArea       champAntecedents;
    @FXML private ComboBox<Sexe> champSexe;
    @FXML private TextField      champRecherche;
    @FXML private Label          labelMessage;

    @FXML
    public void initialize() {
        champSexe.setItems(FXCollections.observableArrayList(Sexe.values()));

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colDateNaissance.setCellValueFactory(new PropertyValueFactory<>("dateNaissance"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colSexe.setCellValueFactory(new PropertyValueFactory<>("sexe"));
        colGroupeSanguin.setCellValueFactory(new PropertyValueFactory<>("groupeSanguin"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colAntecedents.setCellValueFactory(new PropertyValueFactory<>("antecedentsMedicaux"));

        champAntecedents.setStyle("-fx-text-fill: white; -fx-control-inner-background: #1e2a3a;");

        tablePatients.getSelectionModel().selectedItemProperty().addListener(
                (obs, ancien, nouveau) -> { if (nouveau != null) remplirFormulaire(nouveau); }
        );

        afficherPatients();
    }

    private void afficherPatients() {
        SessionUtilisateur session = SessionUtilisateur.getInstance();

        if (session.getRole() == Role.ADMIN || session.getRole() == Role.RECEPTIONNISTE) {
            tablePatients.setItems(FXCollections.observableArrayList(patientService.getTousLesPatients()));
        }
        else if (session.getRole() == Role.MEDECIN) {
            int idUser = session.getId();

            Medecin medecinConnecte = medecinService.getTousLesMedecins().stream()
                    .filter(med -> med.getUtilisateur() != null && med.getUtilisateur().getId() == idUser)
                    .findFirst()
                    .orElse(null);

            if (medecinConnecte != null) {

                List<Patient> patientsDuMedecin = patientService.getPatientsParMedecin(medecinConnecte.getId());
                tablePatients.setItems(FXCollections.observableArrayList(patientsDuMedecin));
            } else {
                tablePatients.getItems().clear();
            }
        }
    }

    @FXML
    public void handleAjouter() {
        try {

            Patient nouveauPatient = construirePatientDepuisFormulaire();
            patientService.ajouterPatient(nouveauPatient);


            SessionUtilisateur session = SessionUtilisateur.getInstance();
            if (session.getRole() == Role.MEDECIN) {
                int userId = session.getId();

                Medecin medecinConnecte = medecinService.getTousLesMedecins().stream()
                        .filter(med -> med.getUtilisateur() != null && med.getUtilisateur().getId() == userId)
                        .findFirst()
                        .orElse(null);

                if (medecinConnecte != null) {
                    RendezVous lienInitial = new RendezVous();
                    lienInitial.setPatient(nouveauPatient);
                    lienInitial.setMedecin(medecinConnecte);
                    lienInitial.setDate(LocalDate.now());
                    lienInitial.setHeure(LocalTime.now());
                    lienInitial.setMotif("Ouverture de dossier");


                    rdvRepository.sauvegarder(lienInitial);
                }
            }

            afficherPatients();
            viderFormulaire();
            afficherMessage("Patient ajouté et rattaché à votre liste.", "green");

        } catch (Exception e) {
            afficherMessage("Erreur : " + e.getMessage(), "red");
            e.printStackTrace();
        }
    }

    @FXML
    public void handleRechercher() {
        SessionUtilisateur session = SessionUtilisateur.getInstance();
        String motCle = champRecherche.getText().toLowerCase().trim();
        List<Patient> baseDeRecherche;

        if (session.getRole() == Role.ADMIN || session.getRole() == Role.RECEPTIONNISTE) {
            baseDeRecherche = patientService.getTousLesPatients();
        } else {
            int idUser = session.getId();
            Medecin m = medecinService.getTousLesMedecins().stream()
                    .filter(med -> med.getUtilisateur() != null && med.getUtilisateur().getId() == idUser)
                    .findFirst()
                    .orElse(null);
            baseDeRecherche = (m != null) ? patientService.getPatientsParMedecin(m.getId()) : List.of();
        }

        if (motCle.isEmpty()) {
            tablePatients.setItems(FXCollections.observableArrayList(baseDeRecherche));
        } else {
            List<Patient> resultats = baseDeRecherche.stream()
                    .filter(p -> (p.getNom() != null && p.getNom().toLowerCase().contains(motCle)) ||
                            (p.getPrenom() != null && p.getPrenom().toLowerCase().contains(motCle)) ||
                            (p.getTelephone() != null && p.getTelephone().contains(motCle)))
                    .collect(Collectors.toList());
            tablePatients.setItems(FXCollections.observableArrayList(resultats));
        }
    }

    @FXML
    public void handleModifier() {
        Patient selected = tablePatients.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherMessage("Sélectionnez un patient.", "red"); return; }
        try {
            Patient p = construirePatientDepuisFormulaire();
            p.setId(selected.getId());
            patientService.modifierPatient(p);
            afficherPatients();
            afficherMessage("Patient modifié avec succès.", "green");
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), "red");
        }
    }

    @FXML
    public void handleSupprimer() {
        Patient selected = tablePatients.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherMessage("Sélectionnez un patient.", "red"); return; }
        patientService.supprimerPatient(selected);
        afficherPatients();
        viderFormulaire();
        afficherMessage("Patient supprimé.", "orange");
    }

    @FXML
    public void handleAfficherTous() {
        afficherPatients();
        champRecherche.clear();
    }

    @FXML
    public void viderFormulaire() {
        champNom.clear(); champPrenom.clear(); champTelephone.clear();
        champEmail.clear(); champAdresse.clear(); champGroupeSanguin.clear();
        champAntecedents.clear(); champSexe.setValue(null);
        champDateNaissance.setValue(null); champRecherche.clear();
        tablePatients.getSelectionModel().clearSelection();
        labelMessage.setText("");
    }

    private Patient construirePatientDepuisFormulaire() {
        Patient p = new Patient();
        p.setNom(champNom.getText());
        p.setPrenom(champPrenom.getText());
        p.setTelephone(champTelephone.getText());
        p.setEmail(champEmail.getText());
        p.setAdresse(champAdresse.getText());
        p.setGroupeSanguin(champGroupeSanguin.getText());
        p.setAntecedentsMedicaux(champAntecedents.getText());
        p.setSexe(champSexe.getValue());
        p.setDateNaissance(champDateNaissance.getValue());
        return p;
    }

    private void remplirFormulaire(Patient p) {
        champNom.setText(p.getNom());
        champPrenom.setText(p.getPrenom());
        champTelephone.setText(p.getTelephone());
        champEmail.setText(p.getEmail());
        champAdresse.setText(p.getAdresse());
        champGroupeSanguin.setText(p.getGroupeSanguin());
        champAntecedents.setText(p.getAntecedentsMedicaux());
        champSexe.setValue(p.getSexe());
        champDateNaissance.setValue(p.getDateNaissance());
    }

    private void afficherMessage(String message, String couleur) {
        labelMessage.setText(message);
        labelMessage.setStyle("-fx-text-fill: " + couleur + "; -fx-font-size: 12px;");
    }
}