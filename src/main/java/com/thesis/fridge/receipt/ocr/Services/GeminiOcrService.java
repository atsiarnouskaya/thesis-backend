package com.thesis.fridge.receipt.ocr.Services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.Part;
import com.thesis.fridge.AI.AIClient;
import com.thesis.fridge.core.ApiException;
import com.thesis.fridge.receipt.ShopParsing.Shop;
import com.thesis.fridge.receipt.ShopParsing.ShopParserFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class GeminiOcrService implements OcrService {

    private static final String OCR_PROMPT = """
            Act as a plain OCR engine. Transcribe all text printed on this receipt.
            Return one array element per printed line, from top to bottom.
            Put everything printed in the same row into one element, from left to right, separated by single spaces.
            Never merge two printed rows into one element.
            Copy the characters exactly as printed, including prices, codes, single letters and the multiplication sign.
            Do not interpret, correct, translate, summarize, reorder or skip anything, and do not add any text.
            """;

    private static final Map<String, Object> LINES_SCHEMA = Map.of(
            "type", "array",
            "items", Map.of("type", "string"));

    private final AIClient client;
    private final ShopParserFactory shopParserFactory;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String doOcr(MultipartFile file, Shop shop) throws IOException {
        List<String> lines = readLines(file);
        return mapper.writeValueAsString(shopParserFactory.getShopParser(shop).parseTheReceipt(lines));
    }

    private List<String> readLines(MultipartFile file) throws IOException {
        GenerateContentConfig config = GenerateContentConfig.builder()
                .responseMimeType("application/json")
                .responseJsonSchema(LINES_SCHEMA)
                .temperature(0f)
                .build();
        Content content = Content.fromParts(
                Part.fromBytes(file.getBytes(), file.getContentType()),
                Part.fromText(OCR_PROMPT));

        String response = client.parseReceipt(config, content);
        if (response == null) {
            throw new ApiException("Gemini returned no text for this receipt", HttpStatus.BAD_GATEWAY);
        }
        try {
            return List.of(mapper.readValue(response, String[].class));
        } catch (JsonProcessingException e) {
            throw new ApiException("Gemini returned an invalid OCR response", HttpStatus.BAD_GATEWAY);
        }
    }
}
