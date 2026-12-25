package com.khmerculture.api.record.controller;

import com.khmerculture.api.record.model.Category;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

@Component
public class StringToCategoryConverter implements Converter<String, Category> {

    @Override
    public Category convert(@NonNull String source) {
        return Category.fromValue(source);
    }
}
