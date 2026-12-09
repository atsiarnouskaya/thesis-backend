package com.thesis.fridge.receipt.ShopParsing;

import java.util.List;

public interface ShopParser {
    List<Product> parseTheReceipt(List<String> receiptText);
}
