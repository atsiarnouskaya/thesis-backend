package com.thesis.fridge.receipt.ShopParsing;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BiedronkaParser implements ShopParser {

    @Override
    public List<String> parseTheReceipt(String receiptText) {
        Pattern productPattern = Pattern.compile(
                "^(.+?)[ \\t]+\\S{1,2}[ \\t]+\\d+[.,]\\d+[ \\t]+[x\u0445][ \\t]+\\d+[.,]?\\d+", Pattern.MULTILINE);

        Matcher matcher = productPattern.matcher(receiptText);

        List<String> names = new ArrayList<>();
        while (matcher.find()) {
            names.add(matcher.group(1).replaceAll("\\s+", " ").trim());
        }
        return names;
    }
}
