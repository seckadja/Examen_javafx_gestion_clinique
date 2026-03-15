package com.example.gestion_clinique_medical.Service;

import com.example.gestion_clinique_medical.Models.Patient;
import java.util.List;

public interface IPatientService {

    void ajouterPatient(Patient patient);

    void modifierPatient(Patient patient);

    void supprimerPatient(Patient patient);

    List<Patient> getTousLesPatients();

    List<Patient> rechercherPatients(String motCle);


    List<Patient> getPatientsParMedecin(long medecinId);
}