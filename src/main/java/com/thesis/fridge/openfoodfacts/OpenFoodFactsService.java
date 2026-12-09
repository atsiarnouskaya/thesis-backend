package com.thesis.fridge.openfoodfacts;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thesis.fridge.core.ApiException;
import com.thesis.fridge.ingredient.dto.BarcodeProductResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class OpenFoodFactsService {

    private static final String OFF_BASE_URL = "https://world.openfoodfacts.org";

    private final RestClient restClient = RestClient.builder()
            .baseUrl(OFF_BASE_URL)
            .build();

    public BarcodeProductResponse lookupByBarcode(String rawBarcode) {
        ObjectMapper mapper = new ObjectMapper();
        String barcode = normalizeBarcode(rawBarcode);
        validateBarcode(barcode);

        String response;
        try {
            response = restClient.get()
                    .uri("/api/v2/product/{barcode}", barcode)
                    .retrieve()
                    .body(String.class);
            JsonNode product = mapper.readTree(response).get("product");
            return mapToResponse(barcode, product);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ApiException("Barcode not found", HttpStatus.NOT_FOUND);
        } catch (RestClientException ex) {
            throw new ApiException("Failed to connect to Open Food Facts", HttpStatus.BAD_GATEWAY);
        } catch (Exception ex) {
            throw new ApiException("Failed to connect to Open Food Facts", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private BarcodeProductResponse mapToResponse(String barcode, JsonNode product) {
        return new BarcodeProductResponse(
                barcode,
                extractName(product),
                readText(product, "brands"),
                readText(product, "quantity"),
                extractImageUrl(product),
                readText(product, "categories"));
    }

    private String extractName(JsonNode product) {
        String polishName = readText(product, "product_name_pl");
        if (polishName != null) {
            return polishName;
        }

        String productName = readText(product, "product_name");
        if (productName != null) {
            return productName;
        }

        String polishGeneric = readText(product, "generic_name_pl");
        if (polishGeneric != null) {
            return polishGeneric;
        }

        return readText(product, "generic_name");
    }

    private String extractImageUrl(JsonNode product) {
        String imageUrl = readText(product, "image_front_url");
        if (imageUrl != null) {
            return imageUrl;
        }
        return readText(product, "image_url");
    }

    private String readText(JsonNode node, String field) {
        if (node == null || !node.has(field) || node.get(field).isNull()) {
            return null;
        }
        String value = node.get(field).asText().trim();
        return value.isEmpty() ? null : value;
    }

    private String normalizeBarcode(String rawBarcode) {
        if (rawBarcode == null) {
            return "";
        }
        return rawBarcode.replaceAll("\\D", "");
    }

    private void validateBarcode(String barcode) {
        if (barcode.length() < 8 || barcode.length() > 14) {
            throw new ApiException("Invalid barcode format", HttpStatus.BAD_REQUEST);
        }
    }
}
