package com.thesis.fridge.ingredient;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class ProductAliasNormalizer {

    private static final Set<String> UNITS = Set.of(
            "kg", "g", "gr", "dag", "dkg", "mg",
            "l", "ml", "cl", "dl", "litr", "litry",
            "szt", "sztuka", "sztuki", "sztuk",
            "op", "opak", "opakowanie", "opakowania",
            "x"
    );

    private ProductAliasNormalizer() {
    }

    public static String normalize(String name) {
        if (name == null) {
            return null;
        }
        String lowerCase = name.trim().toLowerCase(Locale.ROOT);
        String latin = Normalizer.normalize(lowerCase.replace('ł', 'l'), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        String alias = Arrays.stream(latin.split("[^a-z]+"))
                .filter(word -> !word.isEmpty() && !UNITS.contains(word))
                .collect(Collectors.joining(" "));

        return alias.isEmpty() ? lowerCase : alias;
    }
}
