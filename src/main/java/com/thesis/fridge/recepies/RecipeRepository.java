package com.thesis.fridge.recepies;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.UUID;

public interface RecipeRepository extends MongoRepository<RecipeDocument, String> {
    Page<RecipeDocument> findAllByHouseholdId(UUID householdId, Pageable pageable);

    @Nullable Page<RecipeDocument> findByHouseholdIdIn(List<UUID> householdIds, Pageable pageable);
}
