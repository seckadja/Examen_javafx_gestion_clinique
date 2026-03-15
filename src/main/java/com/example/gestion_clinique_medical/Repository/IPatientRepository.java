package com.example.gestion_clinique_medical.Repository;

import com.example.gestion_clinique_medical.Models.Patient;

import java.util.List;


public interface IPatientRepository extends GenericDAO<Patient, Integer> {

    List<Patient> trouverParMotCle(String motCle);
}
