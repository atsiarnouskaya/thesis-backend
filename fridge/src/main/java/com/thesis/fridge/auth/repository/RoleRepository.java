package com.thesis.fridge.auth.repository;

import com.thesis.fridge.auth.RoleEnum;
import com.thesis.fridge.auth.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByRole(RoleEnum role);
}
