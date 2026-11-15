package com.thesis.fridge.recepies;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface RecipeRepository extends MongoRepository<RecipeDocument, String> {
    Page<RecipeDocument> findAllByHouseholdId(UUID householdId, Pageable pageable);

}
