package com.example.gestion_clinique_medical.Config;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class FactoryJPA {
    private static EntityManagerFactory emf;
    private FactoryJPA(){}
    public static EntityManagerFactory getEmf() {
        if (emf == null) emf = Persistence.createEntityManagerFactory("GestionUnit");
        {
            return emf;
        }
    }
    public static EntityManager getManager(){
        return getEmf().createEntityManager();
    }

    public static EntityManager getEntityManager() {
        return getEmf().createEntityManager();
    }
}



