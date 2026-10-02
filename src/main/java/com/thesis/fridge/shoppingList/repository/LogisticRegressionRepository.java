package com.thesis.fridge.shoppingList.repository;

import com.thesis.fridge.auth.entities.User;
import com.thesis.fridge.shoppingList.entity.LogisticRegressionWeights;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LogisticRegressionRepository extends JpaRepository<LogisticRegressionWeights, Integer> {
    Optional<LogisticRegressionWeights> findByUser_Id(UUID userId);
}
