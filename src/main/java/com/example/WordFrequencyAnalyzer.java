package com.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WordFrequencyAnalyzer {

    private static final String INPUT_RESOURCE = "/input.txt";
    private static final Path OUTPUT_DIR = Paths.get("target", "output");
    private static final Path OUTPUT_FILE = OUTPUT_DIR.resolve("output.txt");

    // Matches any punctuation and symbol characters. Keeps letters, digits, and whitespace.
    private static final Pattern NON_WORD_CHARS = Pattern.compile("[\\p{Punct}\\p{IsPunctuation}\\p{Sm}\\p{So}]+");

    public static void main(String[] args) {
        try {
            String text = readResource(INPUT_RESOURCE);
            Map<String, Long> frequency = analyzeFrequencies(text);
            writeFrequencies(frequency, OUTPUT_FILE);
            System.out.println("Word frequencies written to: " + OUTPUT_FILE.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
            System.exit(1);
        } catch (IllegalStateException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
        }
    }

    private static String readResource(String resourcePath) throws IOException {
        InputStream is = WordFrequencyAnalyzer.class.getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalStateException("Resource not found: " + resourcePath + ". Ensure src/main/resources/input.txt exists.");
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[4096];
            int n;
            while ((n = reader.read(buf)) != -1) {
                sb.append(buf, 0, n);
            }
            return sb.toString();
        }
    }

    private static Map<String, Long> analyzeFrequencies(String text) {
        if (text == null || text.isBlank()) {
            return Map.of();
        }

        // Normalize: lower-case and remove punctuation/symbols
        String normalized = NON_WORD_CHARS.matcher(text).replaceAll(" ").toLowerCase(Locale.ROOT);

        // Split on any whitespace
        String[] tokens = normalized.trim().split("\\s+");

        // Count
        Map<String, Long> counts;
        try (Stream<String> stream = Stream.of(tokens)) {
            counts = stream
                .filter(w -> !w.isBlank())
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()));
        }

        // Sort by frequency desc, then word asc; preserve order with LinkedHashMap
        return counts.entrySet().stream()
            .sorted(Comparator
                .comparing(Map.Entry<String, Long>::getValue, Comparator.reverseOrder())
                .thenComparing(Map.Entry::getKey))
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (a, b) -> a,
                LinkedHashMap::new
            ));
    }

    private static void writeFrequencies(Map<String, Long> frequency, Path outputFile) throws IOException {
        if (!Files.exists(OUTPUT_DIR)) {
            Files.createDirectories(OUTPUT_DIR);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, Long> e : frequency.entrySet()) {
                writer.write(e.getKey() + " " + e.getValue());
                writer.newLine();
            }
        }
    }
}
