package com.thesis.fridge.receipt.ShopParsing;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class KauflandParser implements ShopParser {

    @Override
    public List<String> parseTheReceipt(String receiptText) {

        Pattern kauflandPattern = Pattern.compile(
                "^(?!Suma|Cena)([^\\s\\d][^\\n\\r]*?)" +
                        "(?:[ \\t]+\\d+[.,]\\d+[ \\t]*KG)?" +
                        "(?:[ \\t]+\\d+[.,]\\d{2}[ \\t]+[A-D][ \\t]*$" +
                        "|[ \\t]*\\r?\\n[ \\t]*\\d+[.,]?\\d*[ \\t]*(?:\\*|KG))",
                Pattern.MULTILINE | Pattern.CASE_INSENSITIVE);

        Matcher matcher = kauflandPattern.matcher(receiptText);

        List<String> names = new ArrayList<>();
        while (matcher.find()) {
            names.add(matcher.group(1).replaceAll("\\s+", " ").trim());
        }
        return names;
    }
}
