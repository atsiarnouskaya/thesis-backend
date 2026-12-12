package com.thesis.fridge.receipt.ShopParsing;

import java.util.List;
import java.util.regex.Pattern;

public class LidlParser implements ShopParser {
    private static final Pattern PATTERN = Pattern.compile(
            "^(?!PTU|KWOTA|SUMA|OPAKOWANIA|KAUCJA|P\\u0141ATNO)" +
                    "(?<name>[^\\r\\n]+?)\\s+" +
                    "(?<qty>\\d+(?:[.,]\\d+)?)\\s*(?:kg|szt)?\\s*[*xX\\u00D7]\\s*" +
                    "\\d+[.,]\\d{2}\\s+\\d+[.,]\\d{2}\\s*[A-D]",
            Pattern.MULTILINE | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    @Override
    public List<Product> parseTheReceipt(List<String> receiptText) {
        return extract(PATTERN, receiptText);
    }
}
