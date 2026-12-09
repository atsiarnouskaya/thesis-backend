package com.thesis.fridge.receipt.ShopParsing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LidlParser implements ShopParser {

    @Override
    public List<Product> parseTheReceipt(List<String> receiptText) {
        Pattern lidlPattern = Pattern.compile(
                "^(?!PTU|KWOTA|SUMA|OPAKOWANIA|KAUCJA|P\\u0141ATNO)" +
                        "([^\\r\\n]+?)\\s+" +                                // 1 name
                        "(\\d+(?:[.,]\\d+)?)\\s*(kg|szt)?\\s*[*xX\\u00D7]\\s*" + // 2 qty, 3 unit
                        "(\\d+[.,]\\d{2})\\s+" +                             // 4 unit price
                        "(\\d+[.,]\\d{2})\\s*([A-D])",
                Pattern.MULTILINE | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

        String text = String.join("\n", receiptText);
        Matcher m = lidlPattern.matcher(text);

        List<Product> results = new ArrayList<>();
        while (m.find()) {
            results.add(
                    new Product(
                            m.group(1) == null ? null : m.group(1).trim(),
                            m.group(2) == null ? null : Double.parseDouble(m.group(2).replace(',', '.'))));
        }
        return results;
    }
}
