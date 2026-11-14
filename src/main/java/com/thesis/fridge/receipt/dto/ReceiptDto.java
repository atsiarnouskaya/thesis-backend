package com.thesis.fridge.receipt.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ReceiptDto {
    private List<ReceiptResponseRow> items;

    @Data
    @AllArgsConstructor
    public static class ReceiptResponseRow {
        private String productNameFromReceipt;
        private String userProvidedProductName;
    }
}
