package com.thesis.fridge.ingredient.service;

import org.springframework.stereotype.Service;

@Service
public class IngredientShoppingListService {
    //create a shopping list using statistics
    //create an empty shopping list
    //update, read, delete

    /*
    to create a shopping list use last year statistics
    if the max count per one product < 10, return everything count > 3
    10 < x < 100 -> return > 10
    100+ -> return > 100

    get the actual fridge state and check whether some products are almost expired and statistically ok (>10) return it for a list
     */
}
