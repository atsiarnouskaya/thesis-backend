package com.thesis.fridge.receipt.ShopParsing;

import java.util.List;
import java.util.regex.Pattern;

public class AuchanParser implements ShopParser {
    // Line 1: "SER GOUDA 700361C"  (name + article code + VAT letter)
    // Line 2: "0,896 x4,99 4,47C"  (qty x unit price total)
    private static final Pattern PATTERN = Pattern.compile(
            "^[^\\p{L}\\r\\n]*" +                                         // leading OCR junk like ")"
                    "(?!SUMA|PTU|SPRZEDA|ReWtym|[^\\r\\n]*KAUCJA)" +      // skip summaries, recycling fee, deposits
                    "(?<name>[^\\r\\n]+?)" +
                    "(?:[ \\t]+\\d{3,}[A-F]?)?[ \\t]*\\R[ \\t]*" +       // optional article code, line break
                    "(?<qty>\\d+(?:[.,]\\d+)?)[ \\t]*[xX\\u00D7*][ \\t]*\\d+[.,]\\d{2}",
            Pattern.MULTILINE | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    @Override
    public List<Product> parseTheReceipt(List<String> receiptText) {
        return extract(PATTERN, receiptText);
    }
}
