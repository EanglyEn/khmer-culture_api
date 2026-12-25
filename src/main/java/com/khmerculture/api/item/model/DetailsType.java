package com.khmerculture.api.item.model;

import java.util.List;

public enum DetailsType {
    ARCHITECTURE("Architecture", List.of("builtBy", "architecturalStyle", "constructionPeriod")),
    DANCE("Dance", List.of("danceType", "costumeDetails")),
    FINE_ARTS("FineArts", List.of("artMedium", "historicalOrigin")),
    CLOTHING("Clothing", List.of("garmentType", "material", "wearingOccasion")),
    FESTIVALS("Festivals", List.of("seasonOrDate")),
    CUISINE("Cuisine", List.of("flavorProfile")),
    INSTRUMENTS("Instruments", List.of("instrumentFamily", "ensembleType", "playingMethod")),
    MARTIAL_ARTS("MartialArts", List.of("discipline", "origin")),
    LITERATURE("Literature", List.of("literaryForm", "writtenIn")),
    CUSTOMS("Customs", List.of("practiceType", "whenPracticed", "meaning"));

    private final String jsonName;
    private final List<String> requiredText;

    DetailsType(String jsonName, List<String> requiredText) {
        this.jsonName = jsonName;
        this.requiredText = requiredText;
    }

    public String jsonName() {
        return jsonName;
    }

    public List<String> requiredText() {
        return requiredText;
    }

    public List<String> requiredNumbers() {
        return this == FESTIVALS ? List.of("durationDays") : List.of();
    }
}
