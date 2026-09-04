package com.thesis.fridge.ingredient.dto;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;

@Builder
@ToString
@Data
public class InterPurchaseIntervalDto {
    private String ingredientName;
    private double interval;
    private LocalDate firstPurchaseDate;
    private LocalDate lastPurchaseDate;
}
