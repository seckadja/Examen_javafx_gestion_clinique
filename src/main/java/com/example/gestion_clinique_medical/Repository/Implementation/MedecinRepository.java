package com.example.gestion_clinique_medical.Repository.Implementation;

import com.example.gestion_clinique_medical.Config.FactoryJPA;
import com.example.gestion_clinique_medical.Models.Medecin;
import com.example.gestion_clinique_medical.Repository.IMedecinRepository;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedecinRepository implements IMedecinRepository {

    @Override
    public void sauvegarder(Medecin medecin) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(medecin);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur ajout médecin : " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void mettrAJour(Medecin medecin) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(medecin);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur modification médecin : " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void supprimer(Medecin medecin) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            em.getTransaction().begin();
            Medecin managed = em.merge(medecin);
            em.remove(managed);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur suppression médecin : " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Medecin> trouverTous() {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return em.createQuery("SELECT m FROM Medecin m", Medecin.class).getResultList();
        } catch (Exception e) {
            System.err.println("Erreur récupération médecins : " + e.getMessage());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Medecin> trouverParId(Integer id) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Medecin.class, id));
        } catch (Exception e) {
            System.err.println("Erreur recherche médecin par ID : " + e.getMessage());
            return Optional.empty();
        } finally {
            em.close();
        }
    }


    @Override
    public Medecin trouverParUtilisateurId(int utilisateurId) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {

            return em.createQuery(
                            "SELECT m FROM Medecin m " +
                                    "LEFT JOIN FETCH m.rendezVousList " +
                                    "LEFT JOIN FETCH m.consultations " +
                                    "WHERE m.utilisateur.id = :id", Medecin.class)
                    .setParameter("id", utilisateurId)
                    .getSingleResult();
        } catch (NoResultException e) {
            System.out.println("Aucun médecin trouvé pour l'ID utilisateur : " + utilisateurId);
            return null;
        } catch (Exception e) {

            System.err.println("Erreur récupération médecin avec collections : " + e.getMessage());
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Medecin> trouverParMotCle(String motCle) {
        EntityManager em = FactoryJPA.getEntityManager();
        try {
            String pattern = "%" + motCle.toLowerCase() + "%";
            return em.createQuery(
                    "SELECT m FROM Medecin m WHERE " +
                            "LOWER(m.nom)        LIKE :pattern OR " +
                            "LOWER(m.prenom)     LIKE :pattern OR " +
                            "LOWER(m.specialite) LIKE :pattern OR " +
                            "m.telephone         LIKE :pattern",
                    Medecin.class
            ).setParameter("pattern", pattern).getResultList();
        } catch (Exception e) {
            System.err.println("Erreur recherche médecin : " + e.getMessage());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }
}