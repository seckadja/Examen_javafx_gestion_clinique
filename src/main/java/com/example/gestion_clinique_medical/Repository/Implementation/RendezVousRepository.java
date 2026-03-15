package com.example.gestion_clinique_medical.Repository.Implementation;

import com.example.gestion_clinique_medical.Config.FactoryJPA;
import com.example.gestion_clinique_medical.Models.RendezVous;
import com.example.gestion_clinique_medical.Models.enums.StatutRendezVous;
import com.example.gestion_clinique_medical.Repository.IRendezVousRepository;
import javax.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RendezVousRepository implements IRendezVousRepository {

    @Override
    public void sauvegarder(RendezVous rdv) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(rdv);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur ajout : " + e.getMessage());
        } finally {
            em.close();
        }
    }

    @Override
    public void mettrAJour(RendezVous rdv) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(rdv);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur maj : " + e.getMessage());
        } finally {
            em.close();
        }
    }

    @Override
    public void supprimer(RendezVous rdv) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            RendezVous r = em.find(RendezVous.class, rdv.getId());
            if (r != null) em.remove(r);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<RendezVous> trouverParId(Integer id) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return em.createQuery("SELECT r FROM RendezVous r JOIN FETCH r.patient JOIN FETCH r.medecin WHERE r.id = :id", RendezVous.class)
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<RendezVous> trouverTous() {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return em.createQuery("SELECT r FROM RendezVous r JOIN FETCH r.patient JOIN FETCH r.medecin", RendezVous.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<RendezVous> trouverParPatient(Long patientId) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return em.createQuery("SELECT r FROM RendezVous r JOIN FETCH r.patient JOIN FETCH r.medecin WHERE r.patient.id = :pId", RendezVous.class)
                    .setParameter("pId", patientId)
                    .getResultList();
        } catch (Exception e) {
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    @Override
    public List<RendezVous> trouverParDate(LocalDate date) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return em.createQuery("SELECT r FROM RendezVous r JOIN FETCH r.patient JOIN FETCH r.medecin WHERE r.date = :d", RendezVous.class)
                    .setParameter("d", date)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<RendezVous> trouverParMedecin(int medecinId) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return em.createQuery("SELECT r FROM RendezVous r JOIN FETCH r.patient JOIN FETCH r.medecin WHERE r.medecin.id = :mId", RendezVous.class)
                    .setParameter("mId", medecinId)
                    .getResultList();
        } catch (Exception e) {
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean existeConflitHoraire(int medecinId, LocalDate date, LocalTime heure, int excludeId) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(r) FROM RendezVous r WHERE r.medecin.id = :mId AND r.date = :d AND r.heure = :h AND r.id <> :exId", Long.class)
                    .setParameter("mId", medecinId)
                    .setParameter("d", date)
                    .setParameter("h", heure)
                    .setParameter("exId", excludeId)
                    .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }

    public void mettreAJourStatutsPassés() {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            em.createQuery("UPDATE RendezVous r SET r.statut = :termine " +
                            "WHERE (r.date < :today OR (r.date = :today AND r.heure < :now)) " +
                            "AND r.statut = :programme")
                    .setParameter("termine", StatutRendezVous.TERMINE)
                    .setParameter("programme", StatutRendezVous.PROGRAMME)
                    .setParameter("today", LocalDate.now())
                    .setParameter("now", LocalTime.now())
                    .executeUpdate();
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}