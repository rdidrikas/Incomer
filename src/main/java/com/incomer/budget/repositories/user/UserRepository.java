package com.incomer.budget.repositories.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.incomer.budget.models.User;

public interface UserRepository extends JpaRepository<User, Long>{
    public Optional<User> findByEmail(String email);
}
