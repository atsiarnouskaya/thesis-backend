package com.thesis.fridge.receipt.ShopParsing;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LidlParser implements ShopParser {

    @Override
    public List<String> parseTheReceipt(String receiptText) {
        Pattern lidlPattern = Pattern.compile(
                "^(\\S[^\\n\\r]*?)[ \\t]*\\r?\\n" +
                        "[ \\t]*\\d+(?:[.,]\\d+)?[ \\t]*(?:kg[ \\t]*x|\\*)" +
                        "[ \\t]*\\d+[.,]\\d+[ \\t]+\\d+[.,]\\d+[ \\t]+[A-D]\\b",
                Pattern.MULTILINE | Pattern.CASE_INSENSITIVE);

        Matcher matcher = lidlPattern.matcher(receiptText);

        List<String> names = new ArrayList<>();
        while (matcher.find()) {
            names.add(matcher.group(1).replaceAll("\\s+", " ").trim());
        }
        return names;
    }
}
