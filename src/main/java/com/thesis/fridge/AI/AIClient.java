package com.thesis.fridge.AI;

import com.google.genai.Client;
import com.google.genai.gaos.models.interactions.*;
import com.google.genai.gaos.models.operations.CreateInteractionRequestBody;
import com.google.genai.gaos.models.operations.CreateInteractionResponse;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import com.google.genai.types.GenerateContentResponse;

@Component
@RequiredArgsConstructor
public class AIClient {

    @Value("${spring.gemini.api-key}")
    private String apiKey;

    public String sendRequest(String prompt, GenerateContentConfig config) {
        Client client = Client.builder().apiKey(apiKey).build();
        GenerateContentResponse response = client.models.generateContent(
                "gemini-2.5-flash",
                prompt,
                config
        );

        return response.text();
    }

   public String parseReceipt(GenerateContentConfig config, Content content) {
       Client client = Client.builder().apiKey(apiKey).build();
       GenerateContentResponse response =
               client.models.generateContent("gemini-2.5-flash", content, config);

       return response.text();
   }
}
