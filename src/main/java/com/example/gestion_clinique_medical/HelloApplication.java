package com.example.gestion_clinique_medical;

import com.example.gestion_clinique_medical.Service.AuthService;
import com.example.gestion_clinique_medical.Utils.JPAUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        JPAUtil.init();


        AuthService authService = new AuthService();
        authService.initialiserAdminParDefaut();


        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("/views/login.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("PolyClinique de l'Amitié");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {

        JPAUtil.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
