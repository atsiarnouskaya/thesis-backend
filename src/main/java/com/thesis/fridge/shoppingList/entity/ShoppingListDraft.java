package com.thesis.fridge.shoppingList.entity;

import com.thesis.fridge.shoppingList.dto.IngredientRowForRegression;
import jakarta.persistence.Id;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Document
@Data
public class ShoppingListDraft {
    @Id
    private String id;

    @CreationTimestamp
    private LocalDateTime createdAt;

    private Set<IngredientRowForRegression> products;
}
