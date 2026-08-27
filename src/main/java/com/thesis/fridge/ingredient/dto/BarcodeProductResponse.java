package com.thesis.fridge.ingredient.dto;

public record BarcodeProductResponse(
        String barcode,
        String name,
        String brand,
        String quantity,
        String imageUrl,
        String categories
) {
}
