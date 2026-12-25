package com.khmerculture.api.item.model;

import java.util.Arrays;
import java.util.Optional;

public enum ItemCategory {
    ARCHITECTURE("Architectural Wonders", "ប្រាសាទ និងស្ថាបត្យកម្ម",
            "Ancient stone temples, royal palaces, and monumental Khmer architecture."),
    DANCE("Traditional Dance", "របាំប្រពៃណី",
            "Royal Apsara dance, sacred ballets, and folk dances celebrating harvests and legends."),
    FINE_ARTS("Fine Arts & Crafts", "សិល្បៈទស្សនីយភាព និងសិប្បកម្ម",
            "Shadow theater (Sbek Thom), stone carving, silver repoussé, and pottery."),
    CLOTHING("Traditional Clothing", "សម្លៀកបំពាក់ និងសូត្រខ្មែរ",
            "Golden silk Sampot, Hol & Pidau textiles, ceremonial attire, and iconic Krama."),
    FESTIVALS("Festivals & Ceremonies", "ពិធីបុណ្យ និងប្រពៃណី",
            "Choul Chnam Thmey, Phchum Ben, Bon Om Touk, and ancestral rituals."),
    CUISINE("Khmer Cuisine", "ម្ហូបអាហារខ្មែរ",
            "Authentic Khmer flavors: Fish Amok, Samlor Korko, Nom Banh Chok, and street delights."),
    INSTRUMENTS("Traditional Instruments", "ឧបករណ៍តន្ត្រីបុរាណ",
            "Pinpeat and Mahori instruments including Roneat, Chapei Dang Veng, and Tro."),
    MARTIAL_ARTS("Martial Arts & Sports", "ក្បាច់គុន និងកីឡាប្រពៃណី",
            "Kun Lbokator, Kun Khmer boxing, and the tug-of-war games of Khmer New Year."),
    LITERATURE("Language & Literature", "ភាសា និងអក្សរសិល្ប៍",
            "The Khmer script, the Reamker epic, and palm-leaf manuscripts kept in pagodas."),
    BELIEFS("Beliefs & Customs", "ជំនឿ និងទំនៀមទម្លាប់",
            "The sampeah greeting, Khmer weddings, spirit houses, and life with the monks.");

    private final String displayName;
    private final String khmerName;
    private final String description;

    ItemCategory(String displayName, String khmerName, String description) {
        this.displayName = displayName;
        this.khmerName = khmerName;
        this.description = description;
    }

    public String displayName() {
        return displayName;
    }

    public String khmerName() {
        return khmerName;
    }

    public String description() {
        return description;
    }

    public DetailsType detailsType() {
        return switch (this) {
            case ARCHITECTURE -> DetailsType.ARCHITECTURE;
            case DANCE -> DetailsType.DANCE;
            case FINE_ARTS -> DetailsType.FINE_ARTS;
            case CLOTHING -> DetailsType.CLOTHING;
            case FESTIVALS -> DetailsType.FESTIVALS;
            case CUISINE -> DetailsType.CUISINE;
            case INSTRUMENTS -> DetailsType.INSTRUMENTS;
            case MARTIAL_ARTS -> DetailsType.MARTIAL_ARTS;
            case LITERATURE -> DetailsType.LITERATURE;
            case BELIEFS -> DetailsType.CUSTOMS;
        };
    }

    public static Optional<ItemCategory> find(String key) {
        if (key == null) {
            return Optional.empty();
        }
        return Arrays.stream(values()).filter(c -> c.name().equalsIgnoreCase(key.trim())).findFirst();
    }
}
