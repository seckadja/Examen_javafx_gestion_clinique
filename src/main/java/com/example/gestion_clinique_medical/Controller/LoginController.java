package com.example.gestion_clinique_medical.Controller;

import com.example.gestion_clinique_medical.Models.Utilisateur;
import com.example.gestion_clinique_medical.Models.enums.Role;
import com.example.gestion_clinique_medical.Service.AuthService;
import com.example.gestion_clinique_medical.Utils.Navigation;
import com.example.gestion_clinique_medical.Models.SessionUtilisateur;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageErreur;

    private final AuthService authService = new AuthService();

    @FXML
    public void seConnecter() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            messageErreur.setText("Veuillez remplir tous les champs svp");
            return;
        }


        boolean succes = authService.connecter(username, password);

        if (succes) {

            Utilisateur userConnecte = SessionUtilisateur.getInstance().getUtilisateur();


            redirigerSelonRole(userConnecte);
        } else {
            messageErreur.setText("Identifiants Incorrects veuillez réessayez");
            passwordField.clear();
        }
    }

    private void redirigerSelonRole(Utilisateur user) {
        Stage stage = (Stage) usernameField.getScene().getWindow();

        if (user.getRole() == Role.ADMIN) {
            Navigation.changerFenetre("/views/AdminDashboard.fxml", "Tableau de Bord - Admin", stage);
        }
        else if (user.getRole() == Role.RECEPTIONNISTE) {
            Navigation.allerVersReceptionDashboard(stage);
        }
        else if (user.getRole() == Role.MEDECIN) {

            Navigation.allerVersMedecinDashboard(stage);
        }
    }
}