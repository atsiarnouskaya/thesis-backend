package com.thesis.fridge.ingredient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProductAliasNormalizerTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Mleko | mleko",
            "MLEKO 3,2% 1L | mleko",
            "Masło Extra 82% 200g | maslo extra",
            "ŻÓŁĆ gęślą jaźń | zolc gesla jazn",
            "Jajka 10 szt. | jajka",
            "Woda 6x1,5l | woda",
            "Coca-Cola 0.5 L | coca cola",
            "Ser żółty 0,25kg | ser zolty",
            "Galaretka | galaretka",
            "maslo extra | maslo extra",
            "Молоко | молоко",
            "100% | 100%"
    })
    void normalize_keepsOnlyLatinWordsWithoutUnits(String name, String expected) {
        assertEquals(expected, ProductAliasNormalizer.normalize(name));
    }

    @Test
    void normalize_returnsNullForMissingName() {
        assertNull(ProductAliasNormalizer.normalize(null));
    }
}
