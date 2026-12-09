package com.thesis.fridge.receipt.ocr.configuration;

import com.google.genai.Client;
import com.thesis.fridge.AI.AIClient;
import com.thesis.fridge.receipt.ocr.Services.GeminiOcrService;
import com.thesis.fridge.receipt.ocr.Services.OcrService;
import com.thesis.fridge.receipt.ocr.Services.PaddleOcrService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OcrConfiguration {

    @Bean
    @ConditionalOnProperty(name="ocr.provider", havingValue = "gemini")
    public OcrService geminiOcrService(AIClient client) {
        return new GeminiOcrService(client);
    }

  @Bean
  @ConditionalOnProperty(name="ocr.provider", havingValue = "paddle", matchIfMissing = true)
  public OcrService paddleOcrService() {
        return new PaddleOcrService();
    }
}
