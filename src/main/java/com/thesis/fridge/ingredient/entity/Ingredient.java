package com.thesis.fridge.ingredient.entity;

import com.thesis.fridge.ingredient.IngredientStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "ingredients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "household_id", nullable = false)
    private UUID householdId;

    @Column(nullable = false)
    private String name;

    // normalized name, used to group products in statistics
    @Column(nullable = false)
    private String alias;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "purchased_at", nullable = false)
    private LocalDate purchasedAt;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private IngredientStatus status;

    @Column(name = "status_changed_date")
    private LocalDate statusChangedDate;

    @Column(name = "expires_at", nullable = false)
    private LocalDate expiresAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    @Column(name = "ingredient_picture")
    private String ingredientPicture;
}
