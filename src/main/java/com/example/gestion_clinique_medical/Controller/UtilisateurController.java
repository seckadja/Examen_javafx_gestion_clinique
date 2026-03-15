package com.example.gestion_clinique_medical.Controller;

import com.example.gestion_clinique_medical.Models.Utilisateur;
import com.example.gestion_clinique_medical.Models.enums.Role;
import com.example.gestion_clinique_medical.Repository.Implementation.UtilisateurRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.mindrot.jbcrypt.BCrypt;

public class UtilisateurController {

    @FXML private TextField txtNom, txtPrenom, txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<Role> comboRole;

    @FXML private TableView<Utilisateur> tableUtilisateurs;
    @FXML private TableColumn<Utilisateur, String> colNom, colUsername, colRole;

    private ObservableList<Utilisateur> utilisateurList = FXCollections.observableArrayList();


    private UtilisateurRepository userRepo = new UtilisateurRepository();

    @FXML
    public void initialize() {

        comboRole.setItems(FXCollections.observableArrayList(Role.values()));


        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));


        tableUtilisateurs.setItems(utilisateurList);
        chargerDonnees();
    }

    private void chargerDonnees() {
        utilisateurList.clear();
        utilisateurList.addAll(userRepo.findAll());
    }

    @FXML
    private void handleEnregistrer() {
        Utilisateur user = new Utilisateur();
        user.setNom(txtNom.getText());
        user.setPrenom(txtPrenom.getText());
        user.setUsername(txtUsername.getText());
        String motDePasseEnClair = txtPassword.getText();
        String motDePasseHache = BCrypt.hashpw(motDePasseEnClair, BCrypt.gensalt());


        user.setMotDePasseHash(motDePasseHache);

        user.setRole(comboRole.getValue());

        try {
            userRepo.sauvegarder(user);
            utilisateurList.add(user);
            viderChamps();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void viderChamps() {
        txtNom.clear();
        txtPrenom.clear();
        txtUsername.clear();
        txtPassword.clear();
        comboRole.setValue(null);
    }
}