package com.incomer.budget.repositories.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.incomer.budget.models.user.UserModel;

public interface UserRepository extends JpaRepository<UserModel, Long>{
    public Optional<UserModel> findByEmail(String email);
    public boolean existsByEmail(String email);
}
