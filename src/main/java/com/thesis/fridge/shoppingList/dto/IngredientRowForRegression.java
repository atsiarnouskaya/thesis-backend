package com.thesis.fridge.shoppingList.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;

@Getter
@Setter
@AllArgsConstructor
public class IngredientRowForRegression {
    private String name;
    private double label;
    private double quantity;
    private double[] features;

    @Override
    public String toString() {
        return "IngredientRowForRegression{" +
                "name='" + name + '\'' +
                ", label=" + label +
                ", features=" + Arrays.toString(features) +
                '}';
    }
}
