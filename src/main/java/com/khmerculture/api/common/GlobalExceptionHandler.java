package com.khmerculture.api.common;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Turns exceptions into {@link ApiError} JSON so every error response has the same shape. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(NotFoundException ex) {
        return respond(HttpStatus.NOT_FOUND, ApiError.of(ex.getMessage()));
    }

    /** Invalid JSON body fields, for example a blank title. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleInvalidBody(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        return badRequest("Validation failed", details);
    }

    /** Invalid query parameters, for example {@code limit=500}. */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiError> handleInvalidParams(HandlerMethodValidationException ex) {
        List<String> details = ex.getAllValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> result.getMethodParameter().getParameterName() + ": "
                                + error.getDefaultMessage()))
                .toList();
        return badRequest("Validation failed", details);
    }

    /** A parameter of the wrong type, for example {@code category=sport} or a non-numeric id. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String detail = ex.getName() + ": invalid value '" + ex.getValue() + "'";
        Class<?> type = ex.getRequiredType();
        if (type != null && type.isEnum()) {
            detail += ". Allowed: " + Arrays.stream(type.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
        }
        return badRequest("Invalid request parameter", List.of(detail));
    }

    /** A body that is not valid JSON, or holds a value such as an unknown category. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex) {
        String detail = ex.getMostSpecificCause() instanceof IllegalArgumentException cause
                ? cause.getMessage()
                : "Malformed JSON body";
        return badRequest("Invalid request body", List.of(detail));
    }

    /** Everything else: Spring's own errors (unknown route, wrong method) keep their status; the rest are 500. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception ex) {
        if (ex instanceof ErrorResponse response) {
            HttpStatusCode status = response.getStatusCode();
            String message = response.getBody().getDetail();
            return respond(status, ApiError.of(message != null ? message : status.toString()));
        }
        log.error("Unexpected error", ex);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, ApiError.of("Internal server error"));
    }

    private static ResponseEntity<ApiError> badRequest(String error, List<String> details) {
        return respond(HttpStatus.BAD_REQUEST, new ApiError(error, details));
    }

    private static ResponseEntity<ApiError> respond(HttpStatusCode status, ApiError body) {
        return ResponseEntity.status(status).body(body);
    }
}
