package com.example.gestion_clinique_medical.Repository.Implementation;



import com.example.gestion_clinique_medical.Config.FactoryJPA;
import com.example.gestion_clinique_medical.Models.Patient;
import com.example.gestion_clinique_medical.Repository.IPatientRepository;

import javax.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class PatientRepository implements IPatientRepository {

    @Override
    public void sauvegarder(Patient patient) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(patient);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur ajout patient : " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void mettrAJour(Patient patient) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(patient);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur modification patient : " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void supprimer(Patient patient) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            Patient managed = em.merge(patient);
            em.remove(managed);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur suppression patient : " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Patient> trouverTous() {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Patient p", Patient.class).getResultList();
        } catch (Exception e) {
            System.err.println("Erreur récupération patients : " + e.getMessage());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Patient> trouverParId(Integer id) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Patient.class, id));
        } catch (Exception e) {
            System.err.println("Erreur recherche patient par ID : " + e.getMessage());
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Patient> trouverParMotCle(String motCle) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            String pattern = "%" + motCle.toLowerCase() + "%";
            return em.createQuery(
                    "SELECT p FROM Patient p WHERE " +
                            "LOWER(p.nom)    LIKE :pattern OR " +
                            "LOWER(p.prenom) LIKE :pattern OR " +
                            "p.telephone     LIKE :pattern",
                    Patient.class
            ).setParameter("pattern", pattern).getResultList();
        } catch (Exception e) {
            System.err.println("Erreur recherche patient : " + e.getMessage());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }
}
