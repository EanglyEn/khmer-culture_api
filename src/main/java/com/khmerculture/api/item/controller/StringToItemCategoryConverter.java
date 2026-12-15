package com.khmerculture.api.item.controller;

import com.khmerculture.api.item.model.ItemCategory;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/** Lets {@code ?category=cuisine} or {@code ?category=CUISINE} bind to {@link ItemCategory}. */
@Component
public class StringToItemCategoryConverter implements Converter<String, ItemCategory> {

    @Override
    public ItemCategory convert(String source) {
        return ItemCategory.find(source).orElseThrow(() -> new IllegalArgumentException("Unknown category"));
    }
}
