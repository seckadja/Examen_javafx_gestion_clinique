package com.example.gestion_clinique_medical.Utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import com.example.gestion_clinique_medical.HelloApplication;

public class Navigation {

    public static void ouvrirFenetre(String cheminFxml, String titre) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource(cheminFxml)
            );
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(titre);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alerte = new Alert(Alert.AlertType.INFORMATION);
            alerte.setTitle("Information");
            alerte.setHeaderText("");
            alerte.setContentText("");
            alerte.show();
        }
    }

    public static void changerFenetre(String cheminFxml, String titre, Stage stageActuel) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource(cheminFxml)
            );
            stageActuel.setScene(new Scene(loader.load()));
            stageActuel.setTitle(titre);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static void allerVersReceptionDashboard(Stage stage) {
        changerFenetre("/views/ReceptionnisteDashboard.fxml", "Tableau de Bord - Réception", stage);
    }

    public static void allerVersPatients() {
        ouvrirFenetre("/views/Patients.fxml", "Gestion des Patients");
    }

    public static void allerVersRendezVous() {
        ouvrirFenetre("/views/Rendezvous.fxml", "Planning des Rendez-vous");
    }

    public static void allerVersFacturation() {
        ouvrirFenetre("/views/Facture.fxml", "Facturation");
    }


    public static void allerVersMedecinDashboard(Stage stage) {
        changerFenetre("/views/MedecinDashboard.fxml", "Espace Médical - Docteur", stage);
    }
}