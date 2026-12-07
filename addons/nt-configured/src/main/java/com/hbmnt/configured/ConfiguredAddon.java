package com.hbmnt.configured;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hbm.config.Configuration;
import dev.golem.core.platform.ModEntry;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Applies a JSON file of {@code hbm.cfg} overrides before HBM reads its configuration.
 *
 * <p>HBM's own config file is written by the mod and is easy to lose when a pack updates it. This
 * addon keeps the overrides in {@code config/hbmnt-configured.json}, outside the mod's file, and
 * feeds them to {@link Configuration#override}. HBM never writes the overrides into {@code hbm.cfg},
 * so disabling the addon restores the file's own values.
 *
 * <p>The file is read from Fabric's {@code preLaunch} phase, the earliest hook, which runs before
 * HBM's own entrypoint reads {@code hbm.cfg}. The Golem Core {@code substitute()} phase is kept as
 * a second, loader-neutral chance; both share one guard, so the file is applied exactly once.
 */
public final class ConfiguredAddon implements ModEntry, PreLaunchEntrypoint {

    private static final Logger LOG = LoggerFactory.getLogger("hbmnt-configured");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE = "hbmnt-configured.json";
    private static volatile boolean loaded;

    /**
     * Fabric's pre-launch phase is the earliest hook and runs before HBM's own entrypoint. The
     * Golem Core {@code substitute()} phase is a second, loader-neutral chance; the guard keeps the
     * file from being read and applied twice.
     */
    @Override
    public void onPreLaunch() {
        load();
    }

    @Override
    public void substitute() {
        load();
    }

    private static synchronized void load() {
        if (loaded) return;
        loaded = true;

        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE);
        if (!Files.isRegularFile(path)) {
            writeTemplate(path);
            return;
        }

        JsonObject root;
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            root = GSON.fromJson(reader, JsonObject.class);
        } catch (Exception e) {
            LOG.error("cannot read {}; no hbm.cfg overrides applied", path, e);
            return;
        }
        if (root == null || !root.has("overrides") || !root.get("overrides").isJsonArray()) return;

        int applied = 0;
        List<String> failed = new ArrayList<>();
        for (JsonElement element : root.getAsJsonArray("overrides")) {
            if (!element.isJsonObject()) continue;
            JsonObject entry = element.getAsJsonObject();
            String category = string(entry, "category");
            String key = string(entry, "key");
            if (category == null || key == null || !entry.has("value")) {
                failed.add(String.valueOf(entry));
                continue;
            }
            try {
                apply(category, key, entry.get("value"), string(entry, "type"));
                applied++;
            } catch (RuntimeException e) {
                failed.add(category + "/" + key + ": " + e.getMessage());
            }
        }
        if (applied > 0) LOG.info("applied {} hbm.cfg override(s) from {}", applied, path);
        if (!failed.isEmpty()) LOG.warn("{} override(s) were not applied: {}", failed.size(), failed);
    }

    private static void apply(String category, String key, JsonElement value, String type) {
        String t = type == null ? "" : type.toLowerCase(java.util.Locale.ROOT);
        if (value.isJsonArray()) {
            JsonArray array = value.getAsJsonArray();
            boolean allInts = true;
            for (JsonElement e : array) {
                if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()
                        || e.getAsDouble() != Math.rint(e.getAsDouble())) {
                    allInts = false;
                    break;
                }
            }
            if (t.equals("string[]") || t.equals("string")) {
                String[] values = new String[array.size()];
                for (int i = 0; i < values.length; i++) values[i] = array.get(i).getAsString();
                Configuration.override(category, key, values);
            } else {
                if (!allInts) throw new IllegalArgumentException("array is not integral; set \"type\": \"string[]\"");
                int[] values = new int[array.size()];
                for (int i = 0; i < values.length; i++) values[i] = array.get(i).getAsInt();
                Configuration.override(category, key, values);
            }
            return;
        }
        if (!value.isJsonPrimitive()) throw new IllegalArgumentException("value must be a primitive or an array");
        var primitive = value.getAsJsonPrimitive();
        if (t.equals("boolean") || (t.isEmpty() && primitive.isBoolean())) {
            Configuration.override(category, key, primitive.getAsBoolean());
        } else if (t.equals("double") || (t.isEmpty() && primitive.isNumber() && !isIntegral(primitive))) {
            Configuration.override(category, key, primitive.getAsDouble());
        } else if (t.equals("int") || (t.isEmpty() && primitive.isNumber())) {
            Configuration.override(category, key, primitive.getAsInt());
        } else if (t.equals("string") || (t.isEmpty() && primitive.isString())) {
            Configuration.override(category, key, primitive.getAsString());
        } else {
            throw new IllegalArgumentException("cannot infer the value type; set \"type\"");
        }
    }

    private static boolean isIntegral(com.google.gson.JsonPrimitive primitive) {
        return primitive.getAsDouble() == Math.rint(primitive.getAsDouble());
    }

    private static String string(JsonObject object, String key) {
        return object.has(key) && object.get(key).isJsonPrimitive() ? object.get(key).getAsString() : null;
    }

    private static void writeTemplate(Path path) {
        JsonObject root = new JsonObject();
        root.addProperty("_comment",
                "hbm.cfg overrides applied by HBM's NTM NT:Configured. Values here win over hbm.cfg and are never "
                        + "written back. Category and key are exactly the ones in hbm.cfg; type may be boolean, int, "
                        + "double, string, int[] or string[] (inferred when omitted).");
        JsonArray examples = new JsonArray();
        examples.add(example("01_general", "1.94_mobSetBonuses", true, "boolean"));
        examples.add(example("13_radiation", "RADIATION_2_dropChance", 0.5, "double"));
        examples.add(example("09_machines", "9.50_energyRatioHE", 5, "int"));
        root.add("examples_do_not_apply", examples);
        root.add("overrides", new JsonArray());

        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
            LOG.info("wrote {}; no overrides are active yet", path);
        } catch (IOException e) {
            LOG.error("cannot write {}", path, e);
        }
    }

    private static JsonObject example(String category, String key, Object value, String type) {
        JsonObject o = new JsonObject();
        o.addProperty("category", category);
        o.addProperty("key", key);
        if (value instanceof Boolean b) o.addProperty("value", b);
        else if (value instanceof Number n) o.addProperty("value", n);
        else o.addProperty("value", String.valueOf(value));
        o.addProperty("type", type);
        return o;
    }

    @Override
    public void declare() {
        // Nothing to register.
    }
}
