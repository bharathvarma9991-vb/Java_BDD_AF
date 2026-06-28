package config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Single Responsibility: Load and serve configuration from YAML files.
 * Open/Closed: Supports environment-specific overrides without modification.
 * DRY: Single source of truth for all config access across framework.
 *
 * Reads config.yaml as base, then merges config-{env}.yaml overrides.
 * System properties (-Dkey=value) take highest priority.
 *
 * YAML nested keys are flattened with dots:
 *   api.base-url  →  api: { base-url: value }
 */
public final class Configuration {

    private static final Logger log = LoggerFactory.getLogger(Configuration.class);
    private static final ObjectMapper YAML_MAPPER = new ObjectMapper(new YAMLFactory());
    private static final Map<String, String> config = new LinkedHashMap<>();
    private static Configuration instance;

    private Configuration() {
        loadYaml("config.yaml");
        String env = get("environment", "qa");
        loadYaml("config-" + env + ".yaml");
        log.info("Configuration loaded for environment: {}", env);
    }

    public static synchronized Configuration getInstance() {
        if (instance == null) {
            instance = new Configuration();
        }
        return instance;
    }

    /**
     * Get a config value. Priority: System property > YAML config.
     * Key format uses dots for nesting: "api.base-url", "auth.client-id"
     */
    public String get(String key) {
        String sysVal = System.getProperty(key);
        return sysVal != null ? sysVal : config.get(key);
    }

    public String get(String key, String defaultValue) {
        String val = get(key);
        return val != null ? val : defaultValue;
    }

    public int getInt(String key, int defaultValue) {
        String val = get(key);
        return val != null ? Integer.parseInt(val.trim()) : defaultValue;
    }

    public long getLong(String key, long defaultValue) {
        String val = get(key);
        return val != null ? Long.parseLong(val.trim()) : defaultValue;
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String val = get(key);
        return val != null ? Boolean.parseBoolean(val.trim()) : defaultValue;
    }

    // ─── Private: YAML loading ───

    private void loadYaml(String fileName) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) {
                log.debug("YAML file not found on classpath: {}", fileName);
                return;
            }
            JsonNode root = YAML_MAPPER.readTree(is);
            flattenNode("", root);
            log.info("Loaded YAML: {}", fileName);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to parse YAML: " + fileName, e);
        }
    }

    /**
     * Recursively flatten nested YAML into dot-separated key-value pairs.
     * Example: { api: { base-url: "x" } } → "api.base-url" = "x"
     */
    private void flattenNode(String prefix, JsonNode node) {
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
                flattenNode(key, entry.getValue());
            }
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                flattenNode(prefix + "[" + i + "]", node.get(i));
            }
        } else if (!node.isNull()) {
            // Leaf value — store as string (skip nulls to preserve base config)
            config.put(prefix, node.asText());
        }
    }
}

