package io.tokira.optimizations.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

/**
 * Small, Java-only settings reader shared by the plugin and the early mixin
 * bootstrap. It deliberately does not use Bukkit: mixins are initialized before
 * the plugin manager is ready.
 */
public final class OptimizationSettings {
    public static final Path CONFIG_PATH = Path.of("config", "tokira-optimizations.properties");

    private static final String DEFAULT_TEXT = """
            # Tokira Optimizations for Paper 26.3.
            # Mixin settings are read at server startup. Edit this file, then restart.
            neighbor-lookup=true
            property-storage=true
            blockstate-cache-dedup=true
            data-component-empty-map=true
            compact-fast-map=false
            """;

    private static volatile OptimizationSettings current = defaults();

    private final boolean neighborLookup;
    private final boolean propertyStorage;
    private final boolean blockstateCacheDedup;
    private final boolean dataComponentEmptyMap;
    private final boolean compactFastMap;

    private OptimizationSettings(
            boolean neighborLookup,
            boolean propertyStorage,
            boolean blockstateCacheDedup,
            boolean dataComponentEmptyMap,
            boolean compactFastMap
    ) {
        this.neighborLookup = neighborLookup;
        this.propertyStorage = propertyStorage;
        this.blockstateCacheDedup = blockstateCacheDedup;
        this.dataComponentEmptyMap = dataComponentEmptyMap;
        this.compactFastMap = compactFastMap;
    }

    private static OptimizationSettings defaults() {
        return new OptimizationSettings(true, true, true, true, false);
    }

    /** Creates the default file without overwriting an administrator's edits. */
    public static synchronized void installDefault() {
        if (Files.exists(CONFIG_PATH)) {
            return;
        }
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(
                    CONFIG_PATH,
                    DEFAULT_TEXT,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE
            );
        } catch (java.nio.file.FileAlreadyExistsException ignored) {
            // Another startup process created it first; keep that file.
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create " + CONFIG_PATH, exception);
        }
    }

    /** Reloads settings from disk and optional tokira.* JVM system properties. */
    public static synchronized OptimizationSettings load() {
        Properties properties = new Properties();
        if (Files.isRegularFile(CONFIG_PATH)) {
            try (InputStream input = Files.newInputStream(CONFIG_PATH)) {
                properties.load(input);
            } catch (IOException exception) {
                throw new IllegalStateException("Could not read " + CONFIG_PATH, exception);
            }
        }

        boolean neighborLookup = readBoolean(properties, "neighbor-lookup", true);
        boolean propertyStorage = readBoolean(properties, "property-storage", true) && neighborLookup;
        boolean blockstateCacheDedup = readBoolean(properties, "blockstate-cache-dedup", true);
        boolean dataComponentEmptyMap = readBoolean(properties, "data-component-empty-map", true);
        boolean compactFastMap = readBoolean(properties, "compact-fast-map", false);
        current = new OptimizationSettings(
                neighborLookup,
                propertyStorage,
                blockstateCacheDedup,
                dataComponentEmptyMap,
                compactFastMap
        );
        return current;
    }

    private static boolean readBoolean(Properties properties, String key, boolean fallback) {
        String value = System.getProperty("tokira." + key);
        if (value == null) {
            value = properties.getProperty(key);
        }
        if (value == null) {
            return fallback;
        }
        return Boolean.parseBoolean(value.trim());
    }

    public static OptimizationSettings get() {
        return current;
    }

    public boolean neighborLookup() {
        return neighborLookup;
    }

    public boolean propertyStorage() {
        return propertyStorage;
    }

    public boolean blockstateCacheDedup() {
        return blockstateCacheDedup;
    }

    public boolean dataComponentEmptyMap() {
        return dataComponentEmptyMap;
    }

    public boolean compactFastMap() {
        return compactFastMap;
    }
}
