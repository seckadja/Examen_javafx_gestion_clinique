package com.example.gestion_clinique_medical.Repository.Implementation;



import com.example.gestion_clinique_medical.Models.Utilisateur;
import com.example.gestion_clinique_medical.Repository.IUtilisateurRepository;
import com.example.gestion_clinique_medical.Utils.JPAUtil;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;


public class UtilisateurRepository implements IUtilisateurRepository {

    @Override
    public void sauvegarder(Utilisateur utilisateur) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(utilisateur);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Erreur lors de la sauvegarde de l'utilisateur : " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Utilisateur> trouverParUsername(String username) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE u.username = :username",
                    Utilisateur.class
            );
            query.setParameter("username", username);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Utilisateur> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery("SELECT u FROM Utilisateur u", Utilisateur.class);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la récupération des utilisateurs : " + e.getMessage());
        } finally {
            em.close();
        }
    }
}
