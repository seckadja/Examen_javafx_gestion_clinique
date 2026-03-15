module com.example.gestion_clinique_medical {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.persistence;
    requires org.hibernate.orm.core;
    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires org.kordamp.bootstrapfx.core;
    requires jbcrypt;
    requires static lombok;
    requires java.desktop;
    requires itextpdf;

    opens com.example.gestion_clinique_medical to javafx.fxml;
    exports com.example.gestion_clinique_medical;


    opens com.example.gestion_clinique_medical.Controller to javafx.fxml;
    exports com.example.gestion_clinique_medical.Controller;


    opens com.example.gestion_clinique_medical.Models to org.hibernate.orm.core, java.persistence;
    opens com.example.gestion_clinique_medical.Models.enums to org.hibernate.orm.core, java.persistence;
    exports com.example.gestion_clinique_medical.Models;
    exports com.example.gestion_clinique_medical.Models.enums;


    opens com.example.gestion_clinique_medical.Config to org.hibernate.orm.core;
    exports com.example.gestion_clinique_medical.Config;


    exports com.example.gestion_clinique_medical.Repository;
    opens com.example.gestion_clinique_medical.Repository to org.hibernate.orm.core;

    exports com.example.gestion_clinique_medical.Repository.Implementation;
    opens com.example.gestion_clinique_medical.Repository.Implementation to org.hibernate.orm.core;


    exports com.example.gestion_clinique_medical.Service;
    exports com.example.gestion_clinique_medical.Utils;
    opens com.example.gestion_clinique_medical.Utils to java.persistence, org.hibernate.orm.core;
}