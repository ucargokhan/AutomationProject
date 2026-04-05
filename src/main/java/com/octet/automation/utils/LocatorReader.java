package com.octet.automation.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.octet.automation.config.ConfigReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Iterator;
import java.util.Map;

/**
 * Reads locators from a JSON file.
 *
 * <p>Locator references follow the pattern:  jsonFile@section.locatorKey
 * <br>Example:  locators@login.usernameInput
 *
 * <p>The JSON file is loaded once and cached.
 */
public class LocatorReader {

    private static final Logger log = LoggerFactory.getLogger(LocatorReader.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Cache: filename -> root JsonNode
     */
    private static final java.util.concurrent.ConcurrentHashMap<String, JsonNode> cache =
            new java.util.concurrent.ConcurrentHashMap<>();

    private LocatorReader() {}

    /**
     * Resolves a locator reference.
     *
     * @param reference  format:  jsonFileName@section.locatorKey
     *                   e.g.   "locators@login.usernameInput"
     * @return XPath string
     */
    public static String resolve(String reference) {
        if (reference == null || !reference.contains("@")) {
            throw new IllegalArgumentException(
                    "Invalid locator reference: '" + reference
                            + "'. Expected format: jsonFileName@section.locatorKey");
        }

        String[] atParts = reference.split("@", 2);
        String jsonFile = atParts[0].trim();          // e.g. "locators"
        String path     = atParts[1].trim();           // e.g. "login.usernameInput"

        JsonNode root = loadJson(jsonFile);

        String[] keys = path.split("\\.", 2);
        if (keys.length != 2) {
            throw new IllegalArgumentException(
                    "Locator path must be  section.key  — got: '" + path + "'");
        }

        JsonNode section = root.get(keys[0]);
        if (section == null) {
            throw new RuntimeException(
                    "Section '" + keys[0] + "' not found in " + jsonFile + ".json");
        }

        JsonNode locatorNode = section.get(keys[1]);
        if (locatorNode == null) {
            throw new RuntimeException(
                    "Locator '" + keys[1] + "' not found in section '" + keys[0]
                            + "' of " + jsonFile + ".json");
        }

        String xpath = locatorNode.asText();
        log.debug("Resolved [{}] -> [{}]", reference, xpath);
        return xpath;
    }

    /**
     * Loads and caches the JSON file from classpath.
     * The configReader's locator.file property is used as the base directory.
     */
    private static JsonNode loadJson(String fileName) {
        return cache.computeIfAbsent(fileName, fn -> {
            // Derive classpath path from config (e.g. "locators/locators.json")
            // and allow shorthand: "locators" -> "locators/locators.json"
            String resourcePath;
            String configuredFile = ConfigReader.getInstance().getLocatorFile();
            if (configuredFile.contains("/")) {
                // Base directory is everything before last "/"
                String baseDir = configuredFile.substring(0, configuredFile.lastIndexOf('/') + 1);
                resourcePath = baseDir + fn + ".json";
            } else {
                resourcePath = fn + ".json";
            }

            log.info("Loading locator file from classpath: {}", resourcePath);
            try (InputStream is = LocatorReader.class.getClassLoader()
                    .getResourceAsStream(resourcePath)) {
                if (is == null) {
                    throw new RuntimeException(
                            "Locator JSON not found on classpath: " + resourcePath);
                }
                return mapper.readTree(is);
            } catch (Exception e) {
                throw new RuntimeException("Failed to parse locator JSON: " + resourcePath, e);
            }
        });
    }

    /** Clears the in-memory cache (useful for tests). */
    public static void clearCache() {
        cache.clear();
    }
}
