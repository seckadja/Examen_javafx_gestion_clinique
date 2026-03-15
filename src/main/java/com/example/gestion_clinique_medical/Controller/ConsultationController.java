package com.example.gestion_clinique_medical.Controller;

import com.example.gestion_clinique_medical.Models.*;
import com.example.gestion_clinique_medical.Models.enums.Role;
import com.example.gestion_clinique_medical.Repository.Implementation.ConsultationRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.MedecinRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.PatientRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.RendezVousRepository;
import com.example.gestion_clinique_medical.Service.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class ConsultationController {

    private final ConsultationService consultationService = new ConsultationService(new ConsultationRepository());
    private final PatientService patientService = new PatientService(new PatientRepository());
    private final IMedecinService medecinService = new MedecinService(new MedecinRepository());
    private final IRendezVousService rendezVousService = new RendezVousService(new RendezVousRepository());
    private final PdfService pdfService = new PdfService();
    private final IFactureService factureService = new FactureService();

    @FXML private TableView<Consultation> tableConsultations;
    @FXML private TableColumn<Consultation, Integer> colId;
    @FXML private TableColumn<Consultation, String> colPatient;
    @FXML private TableColumn<Consultation, String> colMedecin;
    @FXML private TableColumn<Consultation, String> colDiagnostic;
    @FXML private TableColumn<Consultation, String> colDate;

    @FXML private ComboBox<Patient> comboPatient;
    @FXML private ComboBox<Medecin> comboMedecin;
    @FXML private ComboBox<RendezVous> comboRendezVous;

    @FXML private TextField champPrix;
    @FXML private TextArea champDiagnostic;
    @FXML private TextArea champObservations;
    @FXML private TextArea champPrescription;
    @FXML private Label labelMessage;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDiagnostic.setCellValueFactory(new PropertyValueFactory<>("diagnostic"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        colDate.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDateHeure().format(formatter)));

        colPatient.setCellValueFactory(cellData -> {
            Patient p = cellData.getValue().getPatient();
            return new SimpleStringProperty(p != null ? p.getPrenom() + " " + p.getNom() : "N/A");
        });

        colMedecin.setCellValueFactory(cellData -> {
            Medecin m = cellData.getValue().getMedecin();
            return new SimpleStringProperty(m != null ? m.getPrenom() + " " + m.getNom() : "N/A");
        });


        SessionUtilisateur session = SessionUtilisateur.getInstance();

        if (session.getRole() == Role.ADMIN) {
            comboPatient.setItems(FXCollections.observableArrayList(patientService.getTousLesPatients()));
            comboMedecin.setItems(FXCollections.observableArrayList(medecinService.getTousLesMedecins()));
        } else {
            Medecin medecinConnecte = obtenirMedecinConnecte();
            if (medecinConnecte != null) {
                comboMedecin.setItems(FXCollections.observableArrayList(medecinConnecte));
                comboMedecin.getSelectionModel().select(medecinConnecte);
                comboMedecin.setDisable(true);
                List<Patient> patientsFiltres = patientService.getTousLesPatients().stream()
                        .filter(p -> rendezVousService.getTousLesRendezVousParPatient(p.getId()).stream()
                                .anyMatch(rdv -> rdv.getMedecin() != null && rdv.getMedecin().getId() == medecinConnecte.getId()))
                        .collect(Collectors.toList());
                comboPatient.setItems(FXCollections.observableArrayList(patientsFiltres));
            }
        }


        comboPatient.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                List<RendezVous> rdvDisponibles = rendezVousService.getTousLesRendezVousParPatient(newVal.getId());
                if (session.getRole() != Role.ADMIN) {
                    Medecin m = obtenirMedecinConnecte();
                    if (m != null) {
                        rdvDisponibles = rdvDisponibles.stream()
                                .filter(rdv -> rdv.getMedecin() != null && rdv.getMedecin().getId() == m.getId())
                                .collect(Collectors.toList());
                    }
                }
                comboRendezVous.setItems(FXCollections.observableArrayList(rdvDisponibles));
            }
        });

        comboRendezVous.setConverter(new StringConverter<RendezVous>() {
            @Override public String toString(RendezVous rdv) {
                return (rdv == null) ? "Choisir un RDV" : "RDV du " + rdv.getDate() + " à " + rdv.getHeure();
            }
            @Override public RendezVous fromString(String string) { return null; }
        });

        rafraichirTableau();
    }

    private Medecin obtenirMedecinConnecte() {
        int idUser = SessionUtilisateur.getInstance().getId();
        return medecinService.getTousLesMedecins().stream()
                .filter(m -> m.getUtilisateur() != null && m.getUtilisateur().getId() == idUser)
                .findFirst()
                .orElse(null);
    }

    private void rafraichirTableau() {
        SessionUtilisateur session = SessionUtilisateur.getInstance();

        if (session.getRole() == Role.ADMIN) {

            tableConsultations.setItems(FXCollections.observableArrayList(consultationService.getToutesLesConsultations()));
        } else {
            int idUser = session.getId();
            List<Consultation> mesConsultations = consultationService.getToutesLesConsultations().stream()
                    .filter(c -> c.getMedecin() != null &&
                            c.getMedecin().getUtilisateur() != null &&
                            c.getMedecin().getUtilisateur().getId() == idUser)
                    .collect(Collectors.toList());
            tableConsultations.setItems(FXCollections.observableArrayList(mesConsultations));
        }
    }

    @FXML
    public void handleEnregistrer() {
        if (comboPatient.getValue() == null || champPrix.getText().isEmpty() || comboMedecin.getValue() == null) {
            afficherMessage("Veuillez remplir les champs obligatoires.", "red");
            return;
        }
        try {
            Consultation c = new Consultation();
            c.setPatient(comboPatient.getValue());
            c.setMedecin(comboMedecin.getValue());
            c.setRendezVous(comboRendezVous.getValue());
            c.setDiagnostic(champDiagnostic.getText());
            c.setObservations(champObservations.getText());
            c.setPrescription(champPrescription.getText());
            c.setDateHeure(LocalDateTime.now());
            c.setPrixConsultation(Double.parseDouble(champPrix.getText()));

            consultationService.enregistrerConsultation(c);
            factureService.genererFacture(c);
            rafraichirTableau();
            viderFormulaire();
            afficherMessage("Consultation enregistrée avec succès.", "green");
        } catch (Exception e) {
            afficherMessage("Erreur : " + e.getMessage(), "red");
        }
    }

    @FXML
    public void viderFormulaire() {
        comboPatient.getSelectionModel().clearSelection();
        comboRendezVous.getSelectionModel().clearSelection();
        if (SessionUtilisateur.getInstance().getRole() == Role.ADMIN) {
            comboMedecin.getSelectionModel().clearSelection();
        }
        champPrix.clear();
        champDiagnostic.clear();
        champObservations.clear();
        champPrescription.clear();
        labelMessage.setText("");
    }

    private void afficherMessage(String msg, String color) {
        labelMessage.setText(msg);
        labelMessage.setStyle("-fx-text-fill: " + color);
    }

    @FXML
    public void handleSupprimer() {
        Consultation selectionnee = tableConsultations.getSelectionModel().getSelectedItem();
        if (selectionnee != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous supprimer cette consultation ?", ButtonType.YES, ButtonType.NO);
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    consultationService.supprimerConsultation(selectionnee);
                    rafraichirTableau();
                }
            });
        }
    }

    @FXML
    public void handleGenererPDF() {
        Consultation selectionnee = tableConsultations.getSelectionModel().getSelectedItem();
        if (selectionnee == null) {
            afficherMessage("Sélectionnez une consultation.", "red");
            return;
        }
        try {
            pdfService.genererOrdonnancePDF(selectionnee);
            afficherMessage("Ordonnance PDF générée.", "green");
        } catch (Exception e) {
            afficherMessage("Erreur PDF : " + e.getMessage(), "red");
        }
    }
}