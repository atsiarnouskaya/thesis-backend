package com.thesis.fridge.receipt.entity;

import com.thesis.fridge.auth.entities.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "receipt_map")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ReceiptMap {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    private User user;

    @Column(name = "product_name_from_receipt")
    private String productNameFromRecipe;

    @Column(name = "product_provided_by_user")
    private String productNameProvidedByUser;

    public ReceiptMap(User user, String productNameFromRecipe, String productNameProvidedByUser) {
        this.user = user;
        this.productNameFromRecipe = productNameFromRecipe;
        this.productNameProvidedByUser = productNameProvidedByUser;
    }
}
