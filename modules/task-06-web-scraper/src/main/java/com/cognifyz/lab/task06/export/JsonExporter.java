package com.cognifyz.lab.task06.export;

import com.cognifyz.lab.task06.model.ScrapeResult;
import com.cognifyz.lab.task06.model.ScrapeTable;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Jackson-backed RFC 8259 JSON exporter for {@link ScrapeResult} records.
 */
public final class JsonExporter {
    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    private JsonExporter() {
    }

    public static String toJson(ScrapeResult result) throws IOException {
        Objects.requireNonNull(result, "result must not be null");
        ScrapeTable table = result.table();
        List<String> headers = table.headers();
        List<List<String>> rows = table.rows();

        List<Map<String, String>> records = new ArrayList<>(rows.size());
        for (List<String> row : rows) {
            Map<String, String> entry = new LinkedHashMap<>();
            for (int c = 0; c < headers.size(); c++) {
                String value = (c < row.size() && row.get(c) != null) ? row.get(c) : "";
                entry.put(headers.get(c), value);
            }
            records.add(entry);
        }

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("sourceUrl", result.sourceUrl());
        root.put("mode", result.modeLabel());
        root.put("extractionRule", result.extractionRule());
        root.put("pagesFetched", result.pagesFetched());
        root.put("rowCount", rows.size());
        root.put("records", records);
        return MAPPER.writeValueAsString(root) + System.lineSeparator();
    }

    public static Path export(ScrapeResult result, Path outputPath) throws IOException {
        Objects.requireNonNull(outputPath, "outputPath must not be null");
        Path absolute = outputPath.toAbsolutePath().normalize();
        if (absolute.getParent() != null) {
            Files.createDirectories(absolute.getParent());
        }
        Files.writeString(absolute, toJson(result), StandardCharsets.UTF_8);
        return absolute;
    }
}
