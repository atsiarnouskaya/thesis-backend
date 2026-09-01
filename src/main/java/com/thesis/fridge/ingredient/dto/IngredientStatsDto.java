package com.thesis.fridge.ingredient.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngredientStatsDto {
    private List<IngredientStatsRow> data;
    private LocalDate firstProductDate;

    @Data
    public static class IngredientStatsRow {
        private String ingredientName;
        private long count;
        private LocalDate periodStart;
        private LocalDate periodEnd;

        public IngredientStatsRow(String ingredientName, long count, LocalDate periodStart) {
            this.ingredientName = ingredientName;
            this.count = count;
            this.periodStart = periodStart;
        }

        public IngredientStatsRow(String ingredientName, LocalDate periodStart) {
            this.ingredientName = ingredientName;
            this.periodStart = periodStart;
        }
    }

}

