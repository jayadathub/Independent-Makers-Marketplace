package edu.sst.independentmakersmarketplace.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

final class ServiceSupport {

    private ServiceSupport() {
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        return value.trim();
    }

    static List<String> normalizeNonEmptyList(List<String> values, String fieldName) {
        List<String> normalized = new ArrayList<>(
                values.stream()
                        .map(String::trim)
                        .filter(item -> !item.isEmpty())
                        .distinct()
                        .toList()
        );
        if (normalized.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one " + fieldName + " is required"
            );
        }
        return normalized;
    }
}
