package com.thesis.fridge.receipt.ShopParsing;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public interface ShopParser {

    Pattern DATE_PATTERN = Pattern.compile(
            "(?<!\\d)(?:(?<y1>\\d{4})[-./](?<m1>\\d{2})[-./](?<d1>\\d{2})" +
                    "|(?<d2>\\d{2})[-./](?<m2>\\d{2})[-./](?<y2>\\d{4}))(?!\\d)");

    List<Product> parseTheReceipt(List<String> receiptText);

    default String findPurchaseDate(String text) {
        Matcher m = DATE_PATTERN.matcher(text);
        if (!m.find()) return null;
        if (m.group("y1") != null) return m.group("y1") + "-" + m.group("m1") + "-" + m.group("d1");
        return m.group("y2") + "-" + m.group("m2") + "-" + m.group("d2");
    }

    default List<Product> extract(Pattern productPattern, List<String> receiptText) {
        String text = String.join("\n", receiptText)
                .replace("\\r\\n", "\n")
                .replace("\\n", "\n");
        String date = findPurchaseDate(text);
        Matcher m = productPattern.matcher(text);
        List<Product> results = new ArrayList<>();
        while (m.find()) {
            results.add(new Product(
                    m.group("name").trim(),
                    Double.parseDouble(m.group("qty").replace(',', '.')),
                    date));
        }
        return results;
    }
}
