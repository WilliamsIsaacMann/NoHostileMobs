package itamio.nohostilemobs;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Loader-independent blocked-mob rules backed by {@code config/nohostilemobs.json}.
 *
 * <p>The blocked set is an immutable snapshot published through a volatile field, so a
 * failed reload never loses the last good rules and readers never see a partial list.
 * The file is re-checked at most once per second from the spawn path.</p>
 */
public final class NoHostileMobsRules {
    public static final String FILE_NAME = "nohostilemobs.json";
    public static final String KEY_BLOCKED_MOBS = "blockedMobs";

    /** The original 1.12.2 defaults, plus the modern rename of zombie pigman. */
    private static final String[] DEFAULT_BLOCKED = {
        "minecraft:zombie",
        "minecraft:skeleton",
        "minecraft:creeper",
        "minecraft:spider",
        "minecraft:cave_spider",
        "minecraft:enderman",
        "minecraft:blaze",
        "minecraft:ghast",
        "minecraft:slime",
        "minecraft:magma_cube",
        "minecraft:witch",
        "minecraft:silverfish",
        "minecraft:endermite",
        "minecraft:guardian",
        "minecraft:elder_guardian",
        "minecraft:shulker",
        "minecraft:husk",
        "minecraft:stray",
        "minecraft:zombie_villager",
        "minecraft:wither_skeleton",
        "minecraft:zombie_pigman",
        "minecraft:zombified_piglin",
        "minecraft:evoker",
        "minecraft:vindicator",
        "minecraft:vex"
    };

    private static final long RELOAD_CHECK_INTERVAL_MS = 1000L;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static volatile Set<String> blocked = unmodifiable(new LinkedHashSet<String>(Arrays.asList(DEFAULT_BLOCKED)));
    private static volatile Path configPath;
    private static volatile long lastModified = Long.MIN_VALUE;
    private static volatile long lastCheckMs = Long.MIN_VALUE;

    private NoHostileMobsRules() {
    }

    /** Points the rules at {@code <configDir>/nohostilemobs.json}, writing defaults when absent. */
    public static synchronized void init(Path configDir) {
        Path path = configDir.resolve(FILE_NAME);
        configPath = path;
        if (!Files.exists(path)) {
            try {
                writeDefaults(path);
            } catch (IOException e) {
                System.err.println("[nohostilemobs] Could not write default config " + path + ": " + e);
            }
        }
        reload(path, true);
        lastCheckMs = System.currentTimeMillis();
    }

    /** True when the given registry id (for example {@code minecraft:zombie}) is blocked. */
    public static boolean isBlocked(String entityId) {
        maybeReload();
        return entityId != null && blocked.contains(entityId);
    }

    /** Current immutable snapshot, for logging and tests. */
    public static Set<String> blockedMobs() {
        return blocked;
    }

    private static void maybeReload() {
        Path path = configPath;
        if (path == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastCheckMs < RELOAD_CHECK_INTERVAL_MS) {
            return;
        }
        lastCheckMs = now;
        reload(path, false);
    }

    private static synchronized void reload(Path path, boolean initial) {
        long modified;
        try {
            modified = Files.getLastModifiedTime(path).toMillis();
        } catch (IOException e) {
            return;
        }
        if (!initial && modified == lastModified) {
            return;
        }
        try {
            Set<String> parsed = parseBlockedMobs(read(path));
            blocked = unmodifiable(parsed);
            lastModified = modified;
        } catch (RuntimeException | IOException e) {
            // Keep the last good rules; remember the mtime so a broken file is not re-parsed
            // every second. Saving the file again changes the mtime and retries.
            lastModified = modified;
            System.err.println("[nohostilemobs] Keeping previous rules, could not read " + path + ": " + e.getMessage());
        }
    }

    private static String read(Path path) throws IOException {
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

    /** Parses a config document; throws {@link IllegalArgumentException} when it is not valid. */
    static Set<String> parseBlockedMobs(String json) {
        JsonElement root = new JsonParser().parse(json);
        if (root == null || !root.isJsonObject()) {
            throw new IllegalArgumentException("root must be a JSON object");
        }
        JsonElement listElement = root.getAsJsonObject().get(KEY_BLOCKED_MOBS);
        if (listElement == null || !listElement.isJsonArray()) {
            throw new IllegalArgumentException("\"" + KEY_BLOCKED_MOBS + "\" must be an array of strings");
        }
        Set<String> ids = new LinkedHashSet<String>();
        for (JsonElement element : listElement.getAsJsonArray()) {
            if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("\"" + KEY_BLOCKED_MOBS + "\" must contain only strings");
            }
            String id = normalize(element.getAsString());
            if (!id.isEmpty()) {
                ids.add(id);
            }
        }
        return ids;
    }

    /** Trims and lowercases a registry id; empty strings are dropped by the parser. */
    static String normalize(String id) {
        return id == null ? "" : id.trim().toLowerCase(Locale.ROOT);
    }

    /** The default config document, also used by the unit tests. */
    static String defaultJson() {
        JsonObject root = new JsonObject();
        JsonArray array = new JsonArray();
        for (String id : DEFAULT_BLOCKED) {
            array.add(id);
        }
        root.add(KEY_BLOCKED_MOBS, array);
        return GSON.toJson(root);
    }

    private static void writeDefaults(Path path) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(path, defaultJson().getBytes(StandardCharsets.UTF_8));
    }

    private static Set<String> unmodifiable(Set<String> ids) {
        return Collections.unmodifiableSet(ids);
    }
}
