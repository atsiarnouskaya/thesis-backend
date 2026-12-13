package com.thesis.fridge.ingredient.service;

import com.thesis.fridge.barcode.BarcodeImageDecoder;
import com.thesis.fridge.core.ApiException;
import com.thesis.fridge.core.MinioService;
import com.thesis.fridge.household.service.HouseholdService;
import com.thesis.fridge.ingredient.IngredientStatus;
import com.thesis.fridge.ingredient.ProductAliasNormalizer;
import com.thesis.fridge.ingredient.dto.BarcodeProductResponse;
import com.thesis.fridge.ingredient.dto.IngredientBatchCreateRequest;
import com.thesis.fridge.ingredient.dto.IngredientCreateItemRequest;
import com.thesis.fridge.ingredient.dto.IngredientResponse;
import com.thesis.fridge.ingredient.dto.IngredientActionRequest;
import com.thesis.fridge.ingredient.entity.Ingredient;
import com.thesis.fridge.ingredient.repository.IngredientRepository;
import com.thesis.fridge.openfoodfacts.OpenFoodFactsService;
import io.minio.errors.ErrorResponseException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final HouseholdService householdService;
    private final OpenFoodFactsService openFoodFactsService;
    private final BarcodeImageDecoder barcodeImageDecoder;
    private final MinioService minioService;

    @Value("${spring.application.s3_user_bucket_name}")
    private String bucketName;

    private static final int DEFAULT_EXPIRY_DAYS = 7;

    public BarcodeProductResponse lookupByBarcode(UUID householdId, String barcode) {
        householdService.assertMembership(householdId);
        return openFoodFactsService.lookupByBarcode(barcode);
    }

    public BarcodeProductResponse scanBarcodeFromImage(UUID householdId, MultipartFile file) {
        householdService.assertMembership(householdId);
        if (file == null || file.isEmpty()) {
            throw new ApiException("Photo file is required", HttpStatus.BAD_REQUEST);
        }

        byte[] imageBytes;
        try {
            imageBytes = file.getBytes();
        } catch (IOException ex) {
            throw new ApiException("Could not read image file", HttpStatus.BAD_REQUEST);
        }

        String barcode = barcodeImageDecoder.decode(imageBytes);
        return openFoodFactsService.lookupByBarcode(barcode);
    }

    public List<IngredientResponse> list(UUID householdId) {
        householdService.assertMembership(householdId);
        return ingredientRepository.findByHouseholdIdOrderByExpiresAtAscNameAsc(householdId).stream()
                .map(this::toResponse)
                .toList();
    }

    public IngredientResponse get(UUID householdId, UUID ingredientId) {
        householdService.assertMembership(householdId);
        return toResponse(findIngredient(householdId, ingredientId));
    }

    @Transactional
    public IngredientResponse create(UUID householdId, IngredientActionRequest request) {
        householdService.assertMembership(householdId);
        LocalDate expiresAt = resolveExpiresAt(request.expiresAt());
        validateDates(request.purchasedAt(), expiresAt);
        MultipartFile image = request.image();
        String pictureFilename = null;
        if (image != null && !image.isEmpty()) {
            uploadIngredientImage(image);
            pictureFilename = image.getOriginalFilename();
        }

        Ingredient ingredient = Ingredient.builder()
                .householdId(householdId)
                .name(request.name().trim())
                .alias(ProductAliasNormalizer.normalize(request.name()))
                .quantity(request.quantity())
                .purchasedAt(request.purchasedAt())
                .expiresAt(expiresAt)
                .notes(normalizeNotes(request.notes()))
                .ingredientPicture(pictureFilename)
                .status(IngredientStatus.PURCHASED)
                .build();
        checkExpiresAtAndSetStatus(ingredient);
        return toResponse(ingredientRepository.save(ingredient));
    }

    @Transactional
    public List<IngredientResponse> createBatch(UUID householdId, IngredientBatchCreateRequest request) {
        householdService.assertMembership(householdId);
        return request.items().stream()
                .map(item -> createFromItem(householdId, item))
                .toList();
    }

    @Transactional
    public IngredientResponse update(UUID householdId, UUID ingredientId, IngredientActionRequest request) {
        householdService.assertMembership(householdId);
        if (request.expiresAt() == null) {
            throw new ApiException("Expiration date is required", HttpStatus.BAD_REQUEST);
        }
        validateDates(request.purchasedAt(), request.expiresAt());

        Ingredient ingredient = findIngredient(householdId, ingredientId);
        MultipartFile image = request.image();
        if (image != null && !image.isEmpty()) {
            uploadIngredientImage(image);
            ingredient.setIngredientPicture(image.getOriginalFilename());
        }

        ingredient.setName(request.name().trim());
        ingredient.setAlias(ProductAliasNormalizer.normalize(request.name()));
        ingredient.setPurchasedAt(request.purchasedAt());
        ingredient.setExpiresAt(request.expiresAt());
        ingredient.setQuantity(request.quantity());
        checkExpiresAtAndSetStatus(ingredient);
        ingredient.setNotes(normalizeNotes(request.notes()));

        return toResponse(ingredientRepository.save(ingredient));
    }

    private IngredientResponse createFromItem(UUID householdId, IngredientCreateItemRequest request) {
        LocalDate expiresAt = resolveExpiresAt(request.expiresAt());
        validateDates(request.purchasedAt(), expiresAt);

        Ingredient ingredient = Ingredient.builder()
                .householdId(householdId)
                .name(request.name().trim())
                .alias(ProductAliasNormalizer.normalize(request.name()))
                .quantity(request.quantity())
                .purchasedAt(request.purchasedAt())
                .expiresAt(expiresAt)
                .notes(normalizeNotes(request.notes()))
                .status(IngredientStatus.PURCHASED)
                .build();
        checkExpiresAtAndSetStatus(ingredient);
        return toResponse(ingredientRepository.save(ingredient));
    }

    private LocalDate resolveExpiresAt(LocalDate expiresAt) {
        return expiresAt != null ? expiresAt : LocalDate.now().plusDays(DEFAULT_EXPIRY_DAYS);
    }

    private void checkExpiresAtAndSetStatus(Ingredient ingredient) {
        if (ingredient.getExpiresAt().isBefore(LocalDate.now()) && ingredient.getStatus().equals(IngredientStatus.PURCHASED)) {
            ingredient.setStatus(IngredientStatus.EXPIRED);
        }
    }

    private void uploadIngredientImage(MultipartFile image) {
        try {
            byte[] imgByte = image.getBytes();
            minioService.uploadFile(image.getOriginalFilename(), imgByte, bucketName);
        } catch (IOException ex) {
            throw new ApiException("Could not read image file", HttpStatus.BAD_REQUEST);
        }
    }

    @Transactional
    public void delete(UUID householdId, UUID ingredientId) {
        householdService.assertMembership(householdId);
        Ingredient ingredient = findIngredient(householdId, ingredientId);
        ingredientRepository.delete(ingredient);
    }

    public IngredientResponse consumeIngredient(LocalDate consumeDate, UUID householdId, UUID ingredientId) {
        householdService.assertMembership(householdId);
        Ingredient ingredient = findIngredient(householdId, ingredientId);
        if (ingredient.getStatus().equals(IngredientStatus.CONSUMED) || ingredient.getStatus().equals(IngredientStatus.DISCARD)) {
            throw new ApiException("Ingredient already consumed or discarded", HttpStatus.BAD_REQUEST);
        }
        ingredient.setStatus(IngredientStatus.CONSUMED);
        ingredient.setStatusChangedDate(consumeDate);
        ingredientRepository.save(ingredient);
        return toResponse(ingredient);
    }

    public IngredientResponse discardIngredient(LocalDate discardDate, UUID householdId, UUID ingredientId) {
        householdService.assertMembership(householdId);
        Ingredient ingredient = findIngredient(householdId, ingredientId);
        if (ingredient.getStatus().equals(IngredientStatus.CONSUMED) || ingredient.getStatus().equals(IngredientStatus.DISCARD)) {
            throw new ApiException("Ingredient already consumed or discarded", HttpStatus.BAD_REQUEST);
        }
        ingredient.setStatus(IngredientStatus.DISCARD);
        ingredient.setStatusChangedDate(discardDate);
        ingredientRepository.save(ingredient);
        return toResponse(ingredient);
    }

    public List<Ingredient> getIngredientListForRegression(UUID householdId) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(6);

        return ingredientRepository.getByHouseholdIdOptionalIngredientNameBetweenDates(startDate, endDate, householdId, null);
    }

    public Page<IngredientResponse> getIngredientsFiltered(UUID householdId, IngredientStatus status, Pageable pageable) {
        householdService.assertMembership(householdId);
        Page<Ingredient> ingredients = ingredientRepository.findAllByStatusAndHouseholdIdOrderByExpiresAtAsc(status, householdId, pageable);

        return ingredients.map(this::toResponse);
    }

    private Ingredient findIngredient(UUID householdId, UUID ingredientId) {
        return ingredientRepository.findByIdAndHouseholdId(ingredientId, householdId)
                .orElseThrow(() -> new ApiException("Ingredient not found", HttpStatus.NOT_FOUND));
    }

    private void validateDates(java.time.LocalDate purchasedAt, java.time.LocalDate expiresAt) {
        if (expiresAt.isBefore(purchasedAt)) {
            throw new ApiException("Expiration date cannot be before purchase date", HttpStatus.BAD_REQUEST);
        }
    }

    private String normalizeNotes(String notes) {
        if (notes == null) {
            return null;
        }
        String trimmed = notes.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public List<Ingredient> getPurchasedIngredientWithExpDateLessThen(LocalDate expDate, UUID houseHoldId) {
        return ingredientRepository.findAllByHouseholdIdAndExpiresAtBeforeAndStatus(houseHoldId, expDate, IngredientStatus.PURCHASED);
    }

    private IngredientResponse toResponse(Ingredient ingredient) {
        byte[] ingredientImage = null;
        if (ingredient.getIngredientPicture() != null) {
            try {
                ingredientImage = minioService.obtainFile(ingredient.getIngredientPicture(), bucketName);
            } catch (ErrorResponseException ignored) {
            }
        }
        return new IngredientResponse(
                ingredient.getId(),
                ingredient.getHouseholdId(),
                ingredient.getName(),
                ingredient.getQuantity(),
                ingredient.getPurchasedAt(),
                ingredient.getExpiresAt(),
                ingredient.getNotes(),
                ingredient.getCreatedAt(),
                ingredient.getUpdatedAt(),
                ingredientImage
                );
    }
}
