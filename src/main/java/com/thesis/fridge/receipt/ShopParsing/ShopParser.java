package com.thesis.fridge.receipt.ShopParsing;

import java.util.List;

public interface ShopParser {
    List<String> parseTheReceipt(String receiptText);
}
