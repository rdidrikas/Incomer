package com.incomer.budget.repositories.user;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.incomer.budget.models.User;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


@Repository
public class UserRepositoryImpl{
    @PersistenceContext
    private EntityManager em;

    public Optional<User> findByEmail(String email) {
       String q = "SELECT u FROM User u WHERE u.email = :email";
        List<User> list = em.createQuery(q, User.class)
                        .setParameter("email", email)
                        .setMaxResults(1)
                        .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }     
}