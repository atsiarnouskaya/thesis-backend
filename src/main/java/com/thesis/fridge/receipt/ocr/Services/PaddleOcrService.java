package com.thesis.fridge.receipt.ocr.Services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thesis.fridge.core.ApiException;
import com.thesis.fridge.receipt.ShopParsing.Shop;
import com.thesis.fridge.receipt.ShopParsing.ShopParser;
import com.thesis.fridge.receipt.ShopParsing.ShopParserFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.net.http.HttpClient;
import java.util.List;

public class PaddleOcrService implements OcrService {

    private final String PYTHON_SERVICE_URL = "http://localhost:8000";
    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    private final JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
    private final RestClient restClient = RestClient.builder()
            .baseUrl(PYTHON_SERVICE_URL)
            .requestFactory(factory)
            .build();


    @Override
    public String doOcr(MultipartFile file, Shop shop) {
        LinkedMultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        HttpHeaders partHeaders = new HttpHeaders();
        partHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        partHeaders.setContentDispositionFormData("file", file.getOriginalFilename());

        body.add("file", new HttpEntity<>(file.getResource(), partHeaders));

        try {
            String response = restClient.post()
                    .uri("/ocr")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(String.class);
            return processResponse(response, shop);
        } catch (Exception e) {
            throw new ApiException(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public String processResponse(String response, Shop shop) {
        ShopParserFactory shopParserFactory = new ShopParserFactory();
        ShopParser shopParser = shopParserFactory.getShopParser(shop);

        ObjectMapper mapper = new ObjectMapper();
        try {
            OcrResponse ocrResponseMapped = mapper.readValue(response, OcrResponse.class);
            return mapper.writeValueAsString(shopParser.parseTheReceipt(ocrResponseMapped.rec_texts));
        } catch (Exception e) {
            throw new ApiException(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    public record OcrResponse(List<String> rec_texts) {}
}
