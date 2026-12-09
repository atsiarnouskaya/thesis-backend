package com.thesis.fridge.receipt.ShopParsing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class KauflandParser implements ShopParser {

  @Override
  public List<Product> parseTheReceipt(List<String> receiptText) {

    Pattern kauflandPattern =
        Pattern.compile(
            "^(?!SUMA|PTU|SPRZEDA)"
                + // skip summary lines
                "([^\\r\\n]+?)"
                + // 1: name (single line, lazy)
                "\\s*[tHiI]\\s*"
                + // tax flag: separate line, spaced, or glued ("kgt")
                "(\\d+(?:[.,]\\d+)?)[ \\t]*(SZT|KG)"
                + // 2: quantity, 3: unit
                "[ \\t]*[\\u00D7xX*][ \\t]*"
                + // ×  (OCR sometimes gives x)
                "(\\d+[.,]\\d{2})[ \\t]+"
                + // 4: unit price
                "(\\d+[.,]\\d{2})[ \\t]*([A-D])", // 5: total, 6: VAT class
            Pattern.MULTILINE | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    String text = String.join("\n", receiptText);
    Matcher m = kauflandPattern.matcher(text);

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
