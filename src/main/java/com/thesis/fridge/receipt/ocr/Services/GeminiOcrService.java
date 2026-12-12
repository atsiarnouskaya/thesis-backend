package com.thesis.fridge.receipt.ocr.Services;

import com.google.genai.types.GenerateContentConfig;
import com.thesis.fridge.AI.AIClient;
import com.thesis.fridge.receipt.ShopParsing.Shop;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.google.genai.types.Content;
import com.google.genai.types.Part;

import java.io.IOException;
import java.util.Map;

@RequiredArgsConstructor
public class GeminiOcrService implements  OcrService {

    private final AIClient client;
    @Override
    public String doOcr(MultipartFile file, Shop shop) throws IOException {
        Map<String, Object> schema = Map.of(
                "type", "ARRAY",
                "items", Map.of(
                        "type", "OBJECT",
                        "properties", Map.of(
                                "productName", Map.of("type", "STRING"),
                                "productQuantity", Map.of("type", "STRING"),
                                "purchasedAt", Map.of("type", "STRING")))
        );

        GenerateContentConfig config = GenerateContentConfig.builder()
                .responseMimeType("application/json")
                .responseJsonSchema(schema)
                .build();
        Content content = Content.fromParts(
                Part.fromBytes(file.getBytes(), file.getContentType()),
                Part.fromText("Find products in this receipt. Parse it to obtain products with its amount. Find a date of purchasing.")
        );
        return client.parseReceipt(config, content);
    }
}
