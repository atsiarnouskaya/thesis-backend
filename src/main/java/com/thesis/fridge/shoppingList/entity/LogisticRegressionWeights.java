package com.thesis.fridge.shoppingList.entity;

import com.thesis.fridge.auth.entities.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="logistic_regression_weights")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class LogisticRegressionWeights {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @OneToOne
    private User user;

    private double weightRoutine;
    private double weightUrgency;
    private double weightExpDate;
    private double weightEfficiency;
    private double bias;

    public void setDefaultWeights() {
        this.weightRoutine = 0.30;
        this.weightUrgency = 0.30;
        this.weightExpDate = 0.15;
        this.weightEfficiency = 0.25;
        this.bias = 0.0;
    }
}
