package com.thesis.fridge.receipt.ShopParsing;

import java.util.List;
import java.util.regex.Pattern;

public class KauflandParser implements ShopParser {
    private static final Pattern PATTERN = Pattern.compile(
            "^(?!SUMA|PTU|SPRZEDA)" +
                    "(?<name>[^\\r\\n]+?)\\s*[tHiI]\\s*" +
                    "(?<qty>\\d+(?:[.,]\\d+)?)[ \\t]*(?:SZT|KG)" +
                    "[ \\t]*[\\u00D7xX*][ \\t]*" +
                    "\\d+[.,]\\d{2}[ \\t]+\\d+[.,]\\d{2}[ \\t]*[A-D]",
            Pattern.MULTILINE | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    @Override
    public List<Product> parseTheReceipt(List<String> receiptText) {
        return extract(PATTERN, receiptText);
    }
}
