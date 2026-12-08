package com.khmerculture.api.common;

import java.util.List;

/** JSON body returned for every error response. */
public record ApiError(String error, List<String> details) {

    public ApiError {
        details = details == null ? List.of() : List.copyOf(details);
    }

    public static ApiError of(String error) {
        return new ApiError(error, List.of());
    }
}
