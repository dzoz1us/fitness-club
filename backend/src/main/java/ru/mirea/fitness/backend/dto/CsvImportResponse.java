package ru.mirea.fitness.backend.dto;

import java.util.List;

public record CsvImportResponse(
        int totalRows,
        int importedRows,
        int skippedRows,
        List<String> errors
) {
}