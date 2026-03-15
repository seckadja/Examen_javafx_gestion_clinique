package com.example.gestion_clinique_medical.Service;

import com.example.gestion_clinique_medical.Models.Medecin;
import com.example.gestion_clinique_medical.Models.Patient;
import com.example.gestion_clinique_medical.Models.RendezVous;
import com.example.gestion_clinique_medical.Repository.IMedecinRepository;
import com.example.gestion_clinique_medical.Repository.Implementation.MedecinRepository;
import com.example.gestion_clinique_medical.Utils.JPAUtil;

import javax.persistence.EntityManager;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Dashboardservice {
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM");
    private final IMedecinRepository medecinRepository;

    public Dashboardservice() {
        this.medecinRepository = new MedecinRepository();
    }

    public int getTotalPatients(){
        return compterEntites("SELECT COUNT(p) FROM Patient p");
    }

    public long getRdvAujourdhui() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Object result = em.createQuery(
                    "SELECT COUNT(r) FROM RendezVous r WHERE r.date = :today"
            ).setParameter("today", LocalDate.now()).getSingleResult();
            return ((Number) result).longValue();
        } catch (Exception e) {
            System.err.println("Erreur RDV aujourd'hui : " + e.getMessage());
            return 0;
        } finally {
            em.close();
        }
    }

    public int getTotalConsultations() {
        return compterEntites("SELECT COUNT(c) FROM Consultation c");
    }

    public int getFacturesNonPayees() {
        return compterEntites("SELECT COUNT(f) FROM Facture f WHERE f.statut = 'NON_PAYE'");
    }


    public Medecin getMedecinParUtilisateur(int utilisateurId) {
        return medecinRepository.trouverParUtilisateurId(utilisateurId);
    }

    public List<RendezVous> getRendezVousDuMedecin(int utilisateurId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<RendezVous> rdvListe = em.createQuery(
                            "SELECT r FROM RendezVous r JOIN FETCH r.patient JOIN r.medecin m " +
                                    "WHERE m.utilisateur.id = :uid AND r.date = :today", RendezVous.class)
                    .setParameter("uid", utilisateurId)
                    .setParameter("today", LocalDate.now())
                    .getResultList();

            java.time.LocalTime maintenant = java.time.LocalTime.now();


            for (RendezVous r : rdvListe) {
                if ("PROGRAMME".equals(r.getStatut().toString()) && r.getHeure().isBefore(maintenant)) {
                    r.setStatut(com.example.gestion_clinique_medical.Models.enums.StatutRendezVous.TERMINE);
                }
            }
            return rdvListe;
        } finally {
            em.close();
        }
    }

    public List<Patient> getPatientsParMedecin(int medecinId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT DISTINCT p FROM Patient p " +
                                    "JOIN p.consultations c " +
                                    "WHERE c.medecin.id = :medecinId", Patient.class)
                    .setParameter("medecinId", medecinId)
                    .getResultList();
        } catch (Exception e) {
            System.err.println("Erreur récupération patients : " + e.getMessage());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }



    private int compterEntites(String requeteJpql) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Object result = em.createQuery(requeteJpql).getSingleResult();
            return (result instanceof Number) ? ((Number) result).intValue() : 0;
        } catch (Exception e) {
            System.err.println("Erreur comptage : " + e.getMessage());
            return 0;
        } finally {
            em.close();
        }
    }

    public Map<String, Integer> getRdvParJour() {
        Map<String, Integer> donnees = initialiserSeptJours();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            for (int i = 6; i >= 0; i--) {
                LocalDate jour = LocalDate.now().minusDays(i);
                String label = jour.format(FORMAT_DATE);
                Object result = em.createQuery(
                        "SELECT COUNT(r) FROM RendezVous r WHERE r.date = :jour"
                ).setParameter("jour", jour).getSingleResult();
                donnees.put(label, ((Number) result).intValue());
            }
        } catch (Exception e) {
            System.err.println("Erreur graphique RDV : " + e.getMessage());
        } finally {
            em.close();
        }
        return donnees;
    }

    private Map<String, Integer> initialiserSeptJours() {
        Map<String, Integer> donnees = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            String label = LocalDate.now().minusDays(i).format(FORMAT_DATE);
            donnees.put(label, 0);
        }
        return donnees;
    }

    public List<RendezVous> getRdvDuJour() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<RendezVous> rdvs = em.createQuery(
                    "SELECT r FROM RendezVous r " +
                            "LEFT JOIN FETCH r.patient " +
                            "LEFT JOIN FETCH r.medecin " +
                            "WHERE r.date = :today " +
                            "AND r.motif != 'Ouverture de dossier' " +
                            "ORDER BY r.heure",
                    RendezVous.class
            ).setParameter("today", LocalDate.now()).getResultList();

            java.time.LocalTime maintenant = java.time.LocalTime.now();

            for (RendezVous r : rdvs) {
                if ("PROGRAMME".equals(r.getStatut().toString()) && r.getHeure().isBefore(maintenant)) {
                    r.setStatut(com.example.gestion_clinique_medical.Models.enums.StatutRendezVous.TERMINE);
                }
            }

            return rdvs;
        } catch (Exception e) {
            System.err.println("Erreur de chargement du RDV du jour : " + e.getMessage());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public Map<String, Integer> getPatientsParJour() {
        Map<String, Integer> donnees = initialiserSeptJours();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Object result = em.createQuery(
                    "SELECT COUNT(DISTINCT r.patient) FROM RendezVous r WHERE r.date = :today"
            ).setParameter("today", LocalDate.now()).getSingleResult();

            int totalAujourdhui = ((Number) result).intValue();
            String aujourdhui = LocalDate.now().format(FORMAT_DATE);
            donnees.put(aujourdhui, totalAujourdhui);

        } catch (Exception e) {
            System.err.println("Erreur graphique patients : " + e.getMessage());
        } finally {
            em.close();
        }
        return donnees;
    }

}