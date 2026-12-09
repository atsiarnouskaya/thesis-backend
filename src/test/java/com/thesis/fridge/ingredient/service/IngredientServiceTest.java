package com.thesis.fridge.ingredient.service;

import com.thesis.fridge.barcode.BarcodeImageDecoder;
import com.thesis.fridge.core.MinioService;
import com.thesis.fridge.household.service.HouseholdService;
import com.thesis.fridge.ingredient.dto.IngredientActionRequest;
import com.thesis.fridge.ingredient.dto.IngredientBatchCreateRequest;
import com.thesis.fridge.ingredient.dto.IngredientCreateItemRequest;
import com.thesis.fridge.ingredient.dto.IngredientResponse;
import com.thesis.fridge.ingredient.entity.Ingredient;
import com.thesis.fridge.ingredient.repository.IngredientRepository;
import com.thesis.fridge.openfoodfacts.OpenFoodFactsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngredientServiceTest {

    @Mock
    private IngredientRepository ingredientRepository;
    @Mock
    private HouseholdService householdService;
    @Mock
    private OpenFoodFactsService openFoodFactsService;
    @Mock
    private BarcodeImageDecoder barcodeImageDecoder;
    @Mock
    private MinioService minioService;

    @InjectMocks
    private IngredientService ingredientService;

    private final UUID householdId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        doNothing().when(householdService).assertMembership(householdId);
        when(ingredientRepository.save(any(Ingredient.class))).thenAnswer(invocation -> {
            Ingredient ingredient = invocation.getArgument(0);
            if (ingredient.getId() == null) {
                ingredient.setId(UUID.randomUUID());
            }
            return ingredient;
        });
    }

    @Test
    void create_usesDefaultExpiryWhenMissing() {
        IngredientActionRequest request = new IngredientActionRequest(
                "Mleko",
                null,
                1,
                LocalDate.now(),
                null,
                null
        );

        IngredientResponse response = ingredientService.create(householdId, request);

        ArgumentCaptor<Ingredient> captor = ArgumentCaptor.forClass(Ingredient.class);
        verify(ingredientRepository).save(captor.capture());
        assertEquals(LocalDate.now().plusDays(7), captor.getValue().getExpiresAt());
        assertEquals(LocalDate.now().plusDays(7), response.expiresAt());
    }

    @Test
    void createBatch_createsAllItemsWithDefaultExpiry() {
        IngredientBatchCreateRequest request = new IngredientBatchCreateRequest(List.of(
                new IngredientCreateItemRequest("Chleb", null, LocalDate.now(), null, null),
                new IngredientCreateItemRequest("Masło", 2, LocalDate.now(), LocalDate.now().plusDays(14), null)
        ));

        List<IngredientResponse> responses = ingredientService.createBatch(householdId, request);

        ArgumentCaptor<Ingredient> captor = ArgumentCaptor.forClass(Ingredient.class);
        verify(ingredientRepository, times(2)).save(captor.capture());
        List<Ingredient> saved = captor.getAllValues();
        assertEquals(2, responses.size());
        assertEquals(LocalDate.now().plusDays(7), saved.get(0).getExpiresAt());
        assertEquals(LocalDate.now().plusDays(14), saved.get(1).getExpiresAt());
    }
}
