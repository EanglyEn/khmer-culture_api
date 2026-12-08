package com.khmerculture.api.record.controller;

import com.khmerculture.api.record.model.Category;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/** Lets query parameters such as {@code ?category=festival} bind to {@link Category}. */
@Component
public class StringToCategoryConverter implements Converter<String, Category> {

    @Override
    public Category convert(String source) {
        return Category.fromValue(source);
    }
}
