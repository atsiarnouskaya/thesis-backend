package com.thesis.fridge.receipt.ShopParsing;

import java.util.List;
import java.util.regex.Pattern;

public class PoloParser implements ShopParser {
    private static final Pattern PATTERN = Pattern.compile(
            "^(?!SPRZEDA|PTU|SUMA|RABAT|OPUST|[^\\r\\n]*KAUCJA)" +
                    "(?<name>[^\\r\\n]+?)\\.?\\s*(?-i:[A-D])\\s+" +
                    "(?<qty>\\d+(?:[.,]\\d+)?)\\s*[xX\\u00D7*]\\s*" +
                    "\\d+[.,]\\d{2}\\s+\\d+[.,]\\d{2}[ \\t]*(?-i:[A-D])?[ \\t]*$",
            Pattern.MULTILINE | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    @Override
    public List<Product> parseTheReceipt(List<String> receiptText) {
        return extract(PATTERN, receiptText);
    }
}
