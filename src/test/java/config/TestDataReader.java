package config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Single Responsibility: Read test data from YAML files.
 * DRY: One utility for all test data access — no scattered file reads.
 *
 * Usage:
 *   TestDataReader.get("users.yaml", "users.valid.name")       → "John Doe"
 *   TestDataReader.getAs("users.yaml", "users.valid", Map.class) → {name=..., job=...}
 *   TestDataReader.getList("users.yaml", "users.invalid")      → [{...}, {...}]
 */
public final class TestDataReader {

    private static final Logger log = LoggerFactory.getLogger(TestDataReader.class);
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory());
    private static final String DATA_DIR = "testdata/";

    private TestDataReader() {
    }

    /**
     * Read a scalar value from a YAML file using dot-notation path.
     * Path example: "users.valid.name" reads yaml → users → valid → name
     */
    public static String get(String yamlFile, String path) {
        JsonNode node = navigateTo(yamlFile, path);
        return node != null ? node.asText() : null;
    }

    /**
     * Read a node and deserialize it to a target type.
     * Useful for reading complex objects or maps.
     */
    public static <T> T getAs(String yamlFile, String path, Class<T> type) {
        JsonNode node = navigateTo(yamlFile, path);
        if (node == null) return null;
        try {
            return YAML.treeToValue(node, type);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot convert YAML node at '" + path + "' to " + type.getSimpleName(), e);
        }
    }

    /**
     * Read a YAML array node as a List of maps.
     */
    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> getList(String yamlFile, String path) {
        JsonNode node = navigateTo(yamlFile, path);
        if (node == null || !node.isArray()) return List.of();
        try {
            return YAML.treeToValue(node, List.class);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot read list at '" + path + "' from " + yamlFile, e);
        }
    }

    /**
     * Read entire YAML file as a Map.
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> loadAll(String yamlFile) {
        try (InputStream is = getStream(yamlFile)) {
            return YAML.readValue(is, Map.class);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load YAML: " + yamlFile, e);
        }
    }

    // ─── Private ───

    private static JsonNode navigateTo(String yamlFile, String path) {
        try (InputStream is = getStream(yamlFile)) {
            JsonNode root = YAML.readTree(is);
            String[] parts = path.split("\\.");
            JsonNode current = root;
            for (String part : parts) {
                if (current == null) return null;
                // Support array index: items[0]
                if (part.contains("[")) {
                    String field = part.substring(0, part.indexOf('['));
                    int index = Integer.parseInt(part.substring(part.indexOf('[') + 1, part.indexOf(']')));
                    current = current.get(field);
                    if (current != null && current.isArray()) {
                        current = current.get(index);
                    }
                } else {
                    current = current.get(part);
                }
            }
            return current;
        } catch (IOException e) {
            log.error("Failed to read YAML '{}' at path '{}'", yamlFile, path, e);
            return null;
        }
    }

    private static InputStream getStream(String yamlFile) {
        String fullPath = DATA_DIR + yamlFile;
        InputStream is = TestDataReader.class.getClassLoader().getResourceAsStream(fullPath);
        if (is == null) {
            throw new IllegalArgumentException("Test data file not found: " + fullPath);
        }
        return is;
    }
}

