package com.thesis.fridge.receipt.ShopParsing;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AuchanParser implements ShopParser{
    @Override
    public List<String> parseTheReceipt(String receiptText) {
        Pattern auchanPattern = Pattern.compile(
                "^[ \\t]*(.+?)[ \\t]*(?:\\d{5,6}[A-Z]?)?" +
                        "[ \\t]+\\d+(?:[.,]\\d+)?[ \\t]+[x\u0445][ \\t]*\\d+[.,]\\d+" +
                        "[ \\t]+\\d+[.,]\\d+[A-Z]",
                Pattern.MULTILINE | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

        Matcher matcher = auchanPattern.matcher(receiptText);

        List<String> names = new ArrayList<>();
        while (matcher.find()) {
            names.add(matcher.group(1).replaceAll("\\s+", " ").trim());
        }
        return names;
    }
}
