package com.thesis.fridge.receipt.ShopParsing;

public record Product(
        String name,
        Double quantity,
        String purchaseDate) {}
