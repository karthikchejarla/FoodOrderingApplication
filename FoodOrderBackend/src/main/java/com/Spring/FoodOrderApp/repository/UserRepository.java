package com.Spring.FoodOrderApp.repository;

import com.Spring.FoodOrderApp.model.Role;
import com.Spring.FoodOrderApp.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
    List<UserEntity> findByRoleAndApproved(Role role, boolean approved);
}
