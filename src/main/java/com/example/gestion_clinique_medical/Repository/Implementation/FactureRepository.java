package com.example.gestion_clinique_medical.Repository.Implementation;

import com.example.gestion_clinique_medical.Config.FactoryJPA;
import com.example.gestion_clinique_medical.Models.Facture;
import com.example.gestion_clinique_medical.Repository.IFactureRepository;
import javax.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FactureRepository implements IFactureRepository {

    @Override
    public void sauvegarder(Facture facture) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(facture);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur sauvegarde facture : " + e.getMessage());
        } finally {
            em.close();
        }
    }

    @Override
    public void mettreAJour(Facture facture) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(facture);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur mise à jour : " + e.getMessage());
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Facture> trouverParId(Integer id) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            // Utilisation de JOIN FETCH pour éviter le LazyInitializationException
            return em.createQuery("SELECT f FROM Facture f JOIN FETCH f.consultation c JOIN FETCH c.patient WHERE f.id = :id", Facture.class)
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Facture> trouverToutes() {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return em.createQuery("SELECT f FROM Facture f JOIN FETCH f.consultation c JOIN FETCH c.patient", Facture.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Facture> trouverParPatient(Integer patientId) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return em.createQuery("SELECT f FROM Facture f JOIN FETCH f.consultation c JOIN FETCH c.patient p WHERE p.id = :pId", Facture.class)
                    .setParameter("pId", patientId)
                    .getResultList();
        } catch (Exception e) {
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }
}