package com.example.gestion_clinique_medical.Repository.Implementation;
import com.example.gestion_clinique_medical.Config.FactoryJPA;
import com.example.gestion_clinique_medical.Models.Consultation;
import com.example.gestion_clinique_medical.Repository.IConsultationRepository;
import javax.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConsultationRepository implements IConsultationRepository {

    @Override
    public void sauvegarder(Consultation consultation) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(consultation);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur ajout consultation : " + e.getMessage());
        } finally { em.close(); }
    }

    @Override
    public void mettrAJour(Consultation consultation) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(consultation);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur modification consultation : " + e.getMessage());
        } finally { em.close(); }
    }

    @Override
    public void supprimer(Consultation consultation) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            Consultation managed = em.merge(consultation);
            em.remove(managed);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur suppression consultation : " + e.getMessage());
        } finally { em.close(); }
    }

    @Override
    public List<Consultation> trouverTous() {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Consultation c " +
                                    "JOIN FETCH c.patient " +
                                    "JOIN FETCH c.medecin", Consultation.class)
                    .getResultList();
        } catch (Exception e) {
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Consultation> trouverParId(Integer id) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Consultation.class, id));
        } finally { em.close(); }
    }
}