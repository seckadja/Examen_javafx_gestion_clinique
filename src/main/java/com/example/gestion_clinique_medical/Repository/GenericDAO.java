package com.example.gestion_clinique_medical.Repository;



import java.util.List;
import java.util.Optional;


public interface GenericDAO<T, ID> {

    void sauvegarder(T entity);

    void mettrAJour(T entity);

    void supprimer(T entity);

    List<T> trouverTous();

    Optional<T> trouverParId(ID id);
}
