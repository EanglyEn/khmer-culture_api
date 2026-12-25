package com.khmerculture.api.item.service;

import com.khmerculture.api.item.model.DetailsType;
import com.khmerculture.api.item.model.ItemCategory;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
public class ItemValidator {

    static final Pattern ID = Pattern.compile("^[a-z0-9]+(_[a-z0-9]+)*$");
    static final int ID_MAX_LENGTH = 64;

    private static final List<String> REQUIRED_TEXT = List.of(
            "title", "khmerTitle", "shortDescription", "description", "historicalEra", "imageUrl", "significance");
    private static final List<String> KHMER_REQUIRED_TEXT = List.of("shortDescription", "description", "significance");
    private static final List<String> TEXT_LISTS = List.of("tags", "funFacts");
    private static final List<String> CREDITS = List.of("imageCredit", "audioCredit");
    private static final List<String> CREDIT_TEXT = List.of("author", "license", "sourceUrl");

    public List<String> problems(JsonNode item) {
        List<String> problems = new ArrayList<>();
        if (item == null || !item.isObject()) {
            problems.add("item: must be a JSON object");
            return problems;
        }

        String id = text(item, "id");
        if (id == null) {
            problems.add("id: is required");
        } else if (id.length() > ID_MAX_LENGTH || !ID.matcher(id).matches()) {
            problems.add("id: use lowercase letters, digits and single underscores, e.g. kuy_teav");
        }
        requireText(item, REQUIRED_TEXT, "", problems);

        Optional<ItemCategory> category = ItemCategory.find(text(item, "category"));
        if (category.isEmpty()) {
            problems.add("category: must be one of " + List.of(ItemCategory.values()));
        }

        for (String field : TEXT_LISTS) {
            checkTextList(item, field, "", problems);
        }
        if (item.has("isFeatured") && !item.get("isFeatured").isBoolean()) {
            problems.add("isFeatured: must be true or false");
        }
        if (item.has("rating") && !item.get("rating").isNumber()) {
            problems.add("rating: must be a number");
        }
        checkLocation(item, problems);
        for (String credit : CREDITS) {
            checkObject(item, credit, CREDIT_TEXT, problems);
        }

        DetailsType type = category.map(ItemCategory::detailsType).orElse(null);
        JsonNode details = item.get("details");
        if (details == null || !details.isObject()) {
            problems.add("details: is required and must be an object");
        } else {
            checkDetails(details, type, "details", problems);
        }

        JsonNode khmer = item.get("khmer");
        if (khmer != null && !khmer.isNull()) {
            if (!khmer.isObject()) {
                problems.add("khmer: must be an object");
            } else {
                requireText(khmer, KHMER_REQUIRED_TEXT, "khmer.", problems);
                checkTextList(khmer, "funFacts", "khmer.", problems);
                JsonNode khmerDetails = khmer.get("details");
                if (khmerDetails != null && !khmerDetails.isNull()) {
                    if (!khmerDetails.isObject()) {
                        problems.add("khmer.details: must be an object");
                    } else {
                        checkDetails(khmerDetails, type, "khmer.details", problems);
                    }
                }
            }
        }
        return problems;
    }

    private void checkDetails(JsonNode details, DetailsType type, String path, List<String> problems) {
        if (type == null) {
            return;
        }
        if (!type.jsonName().equals(text(details, "type"))) {
            problems.add(path + ".type: must be \"" + type.jsonName() + "\" for this category");
            return;
        }
        requireText(details, type.requiredText(), path + ".", problems);
        for (String field : type.requiredNumbers()) {
            JsonNode value = details.get(field);
            if (value == null || !value.isIntegralNumber()) {
                problems.add(path + "." + field + ": is required and must be a whole number");
            }
        }
    }

    private void checkLocation(JsonNode item, List<String> problems) {
        JsonNode location = item.get("location");
        if (location == null || location.isNull()) {
            return;
        }
        if (!location.isObject()) {
            problems.add("location: must be an object");
            return;
        }
        requireText(location, List.of("name", "province"), "location.", problems);
        for (String field : List.of("latitude", "longitude")) {
            if (!location.has(field) || !location.get(field).isNumber()) {
                problems.add("location." + field + ": is required and must be a number");
            }
        }
    }

    private void checkObject(JsonNode item, String field, List<String> requiredText, List<String> problems) {
        JsonNode value = item.get(field);
        if (value == null || value.isNull()) {
            return;
        }
        if (!value.isObject()) {
            problems.add(field + ": must be an object");
            return;
        }
        requireText(value, requiredText, field + ".", problems);
    }

    private void checkTextList(JsonNode node, String field, String path, List<String> problems) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return;
        }
        if (!value.isArray()) {
            problems.add(path + field + ": must be a list of text");
            return;
        }
        for (JsonNode element : value.values()) {
            if (!element.isString()) {
                problems.add(path + field + ": must be a list of text");
                return;
            }
        }
    }

    private void requireText(JsonNode node, List<String> fields, String path, List<String> problems) {
        for (String field : fields) {
            if (text(node, field) == null) {
                problems.add(path + field + ": is required");
            }
        }
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || !value.isString()) {
            return null;
        }
        String text = value.asString().trim();
        return text.isEmpty() ? null : text;
    }
}
