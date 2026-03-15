package com.example.gestion_clinique_medical.Controller;

import com.example.gestion_clinique_medical.Models.Medecin;
import com.example.gestion_clinique_medical.Models.Patient;
import com.example.gestion_clinique_medical.Models.RendezVous;
import com.example.gestion_clinique_medical.Models.enums.StatutRendezVous;
import com.example.gestion_clinique_medical.Repository.Implementation.MedecinRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.MedecinRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.PatientRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.PatientRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.RendezVousRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.RendezVousRepository;
import com.example.gestion_clinique_medical.Service.IMedecinService;
import com.example.gestion_clinique_medical.Service.IPatientService;
import com.example.gestion_clinique_medical.Service.IRendezVousService;
import com.example.gestion_clinique_medical.Service.MedecinService;
import com.example.gestion_clinique_medical.Service.PatientService;
import com.example.gestion_clinique_medical.Service.RendezVousService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;

import java.time.LocalDate;
import java.util.List;

public class RendezVousController {

    private final IRendezVousService rendezVousService =
            new RendezVousService(new RendezVousRepository());

    private final IPatientService patientService =
            new PatientService(new PatientRepository());

    private final IMedecinService medecinService =
            new MedecinService(new MedecinRepository());


    @FXML private TableView<RendezVous>              tableRendezVous;
    @FXML private TableColumn<RendezVous, Integer>   colId;
    @FXML private TableColumn<RendezVous, String>    colPatient;
    @FXML private TableColumn<RendezVous, String>    colMedecin;
    @FXML private TableColumn<RendezVous, String>    colDate;
    @FXML private TableColumn<RendezVous, String>    colHeure;
    @FXML private TableColumn<RendezVous, String>    colMotif;
    @FXML private TableColumn<RendezVous, String>    colStatut;


    @FXML private ComboBox<Patient>          champPatient;
    @FXML private ComboBox<Medecin>          champMedecin;
    @FXML private DatePicker                 champDate;
    @FXML private TextField                  champHeure;
    @FXML private TextField                  champMotif;
    @FXML private ComboBox<StatutRendezVous> champStatut;


    @FXML private ComboBox<Medecin>          filtreParMedecin;
    @FXML private Label                      labelMessage;

    @FXML
    public void initialize() {

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDate() != null ? c.getValue().getDate().toString() : "-"));
        colHeure.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getHeure() != null ? c.getValue().getHeure().toString() : "-"));
        colMotif.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMotif() != null ? c.getValue().getMotif() : "-"));
        colStatut.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatutCalculé())
        );
        colPatient.setCellValueFactory(c -> {
            Patient p = c.getValue().getPatient();
            return new SimpleStringProperty(p != null ? p.getPrenom() + " " + p.getNom() : "-");
        });
        colMedecin.setCellValueFactory(c -> {
            Medecin m = c.getValue().getMedecin();
            return new SimpleStringProperty(m != null ? "Dr. " + m.getNom() : "-");
        });


        champStatut.setItems(FXCollections.observableArrayList(StatutRendezVous.values()));
        chargerPatients();
        chargerMedecins();

        tableRendezVous.getSelectionModel().selectedItemProperty().addListener(
                (obs, ancien, nouveau) -> { if (nouveau != null) remplirFormulaire(nouveau); }
        );

        afficherRendezVous();
    }

    @FXML
    public void handlePlanifier() {
        try {
            RendezVous rdv = construireRendezVousDepuisFormulaire();
            rendezVousService.planifierRendezVous(rdv);
            afficherRendezVous();
            viderFormulaire();
            afficherMessage("Rendez-vous planifié avec succès.", "green");
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), "red");
        }
    }

    @FXML
    public void handleModifier() {
        RendezVous selected = tableRendezVous.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherMessage("Veuillez sélectionner un rendez-vous.", "red"); return; }
        try {
            selected.setPatient(champPatient.getValue());
            selected.setMedecin(champMedecin.getValue());
            selected.setDate(champDate.getValue());
            selected.setHeure(champHeure.getText() != null && !champHeure.getText().isBlank()
                    ? java.time.LocalTime.parse(champHeure.getText()) : null);
            selected.setMotif(champMotif.getText());
            selected.setStatut(champStatut.getValue());
            rendezVousService.modifierRendezVous(selected);
            afficherRendezVous();
            afficherMessage("Rendez-vous modifié avec succès.", "green");
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), "red");
        }
    }

    @FXML
    public void handleAnnuler() {
        RendezVous selected = tableRendezVous.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherMessage("Veuillez sélectionner un rendez-vous.", "red"); return; }
        rendezVousService.annulerRendezVous(selected);
        afficherRendezVous();
        afficherMessage("Rendez-vous annulé.", "orange");
    }

    @FXML
    public void handleAfficherDuJour() {
        List<RendezVous> liste = rendezVousService.getRendezVousDuJour();
        tableRendezVous.setItems(FXCollections.observableArrayList(liste));
        afficherMessage("Rendez-vous du jour : " + liste.size(), "white");
    }

    @FXML
    public void handleFiltrerParMedecin() {
        Medecin medecin = filtreParMedecin.getValue();
        if (medecin == null) { afficherMessage("Sélectionnez un médecin .", "red"); return; }
        List<RendezVous> liste = rendezVousService.getRendezVousParMedecin(medecin.getId());
        tableRendezVous.setItems(FXCollections.observableArrayList(liste));
        afficherMessage("Rendez-vous de Dr. " + medecin.getNom() + " : " + liste.size(), "white");
    }

    @FXML
    public void handleAfficherTous() {
        afficherRendezVous();
        filtreParMedecin.setValue(null);
    }

    @FXML
    public void viderFormulaire() {
        champPatient.setValue(null);
        champMedecin.setValue(null);
        champDate.setValue(null);
        champHeure.clear();
        champMotif.clear();
        champStatut.setValue(null);
        filtreParMedecin.setValue(null);
        tableRendezVous.getSelectionModel().clearSelection();
        labelMessage.setText("");
    }

    private void afficherRendezVous() {
        tableRendezVous.setItems(FXCollections.observableArrayList(
                rendezVousService.getTousLesRendezVous()
        ));
    }

    private void chargerPatients() {
        List<Patient> patients = patientService.getTousLesPatients();
        champPatient.setItems(FXCollections.observableArrayList(patients));
        // Afficher "Prenom Nom" dans la ComboBox
        champPatient.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Patient p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? null : p.getPrenom() + " " + p.getNom());
            }
        });
        champPatient.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Patient p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? null : p.getPrenom() + " " + p.getNom());
            }
        });
    }

    private void chargerMedecins() {
        List<Medecin> medecins = medecinService.getTousLesMedecins();
        champMedecin.setItems(FXCollections.observableArrayList(medecins));
        filtreParMedecin.setItems(FXCollections.observableArrayList(medecins));

        for (ComboBox<Medecin> combo : List.of(champMedecin, filtreParMedecin)) {
            combo.setCellFactory(lv -> new ListCell<>() {
                @Override protected void updateItem(Medecin m, boolean empty) {
                    super.updateItem(m, empty);
                    setText(empty || m == null ? null : "Dr. " + m.getNom() + " - " + m.getSpecialite());
                }
            });
            combo.setButtonCell(new ListCell<>() {
                @Override protected void updateItem(Medecin m, boolean empty) {
                    super.updateItem(m, empty);
                    setText(empty || m == null ? null : "Dr. " + m.getNom() + " - " + m.getSpecialite());
                }
            });
        }
    }

    private RendezVous construireRendezVousDepuisFormulaire() {
        RendezVous rdv = new RendezVous();
        rdv.setPatient(champPatient.getValue());
        rdv.setMedecin(champMedecin.getValue());
        rdv.setDate(champDate.getValue());
        rdv.setMotif(champMotif.getText());
        if (champHeure.getText() != null && !champHeure.getText().isBlank()) {
            rdv.setHeure(java.time.LocalTime.parse(champHeure.getText()));
        }
        return rdv;
    }

    private void remplirFormulaire(RendezVous rdv) {
        champPatient.setValue(rdv.getPatient());
        champMedecin.setValue(rdv.getMedecin());
        champDate.setValue(rdv.getDate());
        champHeure.setText(rdv.getHeure() != null ? rdv.getHeure().toString() : "");
        champMotif.setText(rdv.getMotif());
        champStatut.setValue(rdv.getStatut());
    }

    private void afficherMessage(String message, String couleur) {
        labelMessage.setText(message);
        labelMessage.setStyle("-fx-text-fill: " + couleur + "; -fx-font-size: 12px;");
    }

}