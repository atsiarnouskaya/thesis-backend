package com.thesis.fridge.shoppingList.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Document
@Data
public class ShoppingList {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String shoppingListName;
    private String shoppingListDescription;
    private UUID householdId;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime modifiedAt;
    private List<ShoppingListItem> products;

    @Data
    public static class ShoppingListItem {
        private String name;
        private long quantity;
        private boolean checked;
    }
}
