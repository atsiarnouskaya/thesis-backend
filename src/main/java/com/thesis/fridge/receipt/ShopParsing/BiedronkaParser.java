package com.thesis.fridge.receipt.ShopParsing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BiedronkaParser implements ShopParser {

    @Override
    public List<Product> parseTheReceipt(List<String> receiptText) {
        Pattern biedronkaPattern = Pattern.compile(
                "^(?!SPRZEDA|PTU|SUMA|RABAT)" +
                        "(?<name>[^\\r\\n]+?)\\s+(?<vat>(?-i:[A-D]))\\s+" +                 // название, НДС
                        "(?<qty>\\d+(?:[.,]\\d+)?)\\s*[xX\\u00D7]\\s*" +                     // 1x / 1.0 x / 0.53 x
                        "(?<unit>\\d+[.,]\\d{2})\\s+" +                                      // цена за ед.
                        "(?<total>\\d+[.,]\\d{2})[ \\t]*(?-i:[A-D])?[ \\t]*$" +              // итог, буква опц.
                        "(?:\\s+Rabat\\s+[-\\u2212\\u2013](?<discount>\\d+[.,]\\d{2})" +
                        "\\s+(?<final>\\d+[.,]\\d{1,2})[ \\t]*(?-i:[A-D])?[ \\t]*$)?",
                Pattern.MULTILINE | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

        String text = String.join("\n", receiptText);
        Matcher m = biedronkaPattern.matcher(text);

        List<Product> results = new ArrayList<>();
        while (m.find()) {
            results.add(
                    new Product(
                            m.group(1) == null ? null : m.group(1).trim(),
                            m.group(3) == null ? null : Double.parseDouble(m.group(3).replace(',', '.'))));
        }
        return results;
    }
}
