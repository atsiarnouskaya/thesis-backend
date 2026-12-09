package com.thesis.fridge.receipt.ShopParsing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AuchanParser implements ShopParser{
    @Override
    public List<Product> parseTheReceipt(List<String> receiptText) {
        Pattern auchanPattern = Pattern.compile(
                "^[^\\p{L}\\r\\n]*(?!SUMA|PTU|SPRZEDA)" +                 // мусор вроде ")"
                        "(?<name>[^\\r\\n]+?)" +                                   // название
                        "(?:[ \\t]*(?<code>\\d{5,6})(?<codeVat>[A-F])?)?" +        // код + буква НДС (опц.)
                        "\\s+" +                                                   // <-- допускаем перевод строки
                        "(?<qty>\\d+(?:[.,]\\d+)?)[ \\t]*[xX\\u00D7*][ \\t]*" +    // количество
                        "(?<unit>\\d+[.,]\\d{2})" +                                // цена за ед.
                        "(?:[ \\t]+(?<total>\\d+[.,]\\d{2})[ \\t]*(?<vat>[A-F])" + // нормальная сумма + НДС
                        "|[ \\t]+\\S*)?" +                                         // ...или обрезанный мусор
                        "[ \\t]*$",
                Pattern.MULTILINE | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);


        String text = String.join("\n", receiptText);
        Matcher m = auchanPattern.matcher(text);

        List<Product> results = new ArrayList<>();
        while (m.find()) {
                results.add(
                        new Product(
                                m.group(1) == null ? null : m.group(1).trim(),
                                m.group(4) == null ? null : Double.parseDouble(m.group(4).replace(',', '.'))));
        }
        return results;
    }
}
