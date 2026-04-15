package com.demo.framework.utils;

import com.demo.framework.constants.FrameworkConstants;
import com.demo.framework.exceptions.FrameworkException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CsvUtils {

    private CsvUtils() {
    }

    public static List<Map<String, String>> readRows(String fileName) {
        Path filePath = FrameworkConstants.TEST_DATA_DIR.resolve(fileName);
        try {
            List<String> lines = Files.readAllLines(filePath);
            if (lines.size() < 2) {
                return List.of();
            }

            String[] headers = splitCsvLine(lines.getFirst());
            List<Map<String, String>> rows = new ArrayList<>();

            for (int rowIndex = 1; rowIndex < lines.size(); rowIndex++) {
                String line = lines.get(rowIndex).trim();
                if (line.isBlank()) {
                    continue;
                }

                String[] values = splitCsvLine(line);
                Map<String, String> row = new LinkedHashMap<>();
                for (int columnIndex = 0; columnIndex < headers.length; columnIndex++) {
                    String value = columnIndex < values.length ? values[columnIndex].trim() : "";
                    row.put(headers[columnIndex].trim(), value);
                }
                rows.add(row);
            }
            return rows;
        } catch (IOException exception) {
            throw new FrameworkException("Unable to read test data from " + fileName, exception);
        }
    }

    private static String[] splitCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder currentValue = new StringBuilder();
        boolean insideQuotes = false;

        for (int index = 0; index < line.length(); index++) {
            char currentCharacter = line.charAt(index);

            if (currentCharacter == '"') {
                insideQuotes = !insideQuotes;
                continue;
            }

            if (currentCharacter == ',' && !insideQuotes) {
                values.add(currentValue.toString());
                currentValue.setLength(0);
                continue;
            }

            currentValue.append(currentCharacter);
        }

        values.add(currentValue.toString());
        return values.toArray(String[]::new);
    }
}
