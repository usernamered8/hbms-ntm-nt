package com.hbmnt.emc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.golem.core.platform.ModEntry;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gives every HBM item an EMC value, except the rare/collectible ids listed in the config, and
 * hands the table to ProjectE when it is installed. ProjectE has no compile-time dependency here:
 * the bridge is reflective and simply does nothing when the mod is absent. In every case the
 * computed table is written to {@code config/hbmnt-emc/values.json}, so a pack can audit or reuse
 * it with another EMC mod.
 *
 * <p>The value is a starting point, not a balance statement: it follows the item id (dust, ingot,
 * block, machine) and can be overridden per id. Edit the config, delete values.json and restart to
 * regenerate.
 */
public final class EmcAddon implements ModEntry {

    private static final Logger LOG = LoggerFactory.getLogger("hbmnt-emc");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String CONFIG = "hbmnt-emc.json";
    private static final String OUT_DIR = "hbmnt-emc";

    private static final List<String> DEFAULT_BLACKLIST = List.of(
            "hbm:secret_*",
            "hbm:book_secret",
            "hbm:holotape_*",
            "hbm:trinket_*",
            "hbm:achievement_icon_*",
            "hbm:coin_*",
            "hbm:plushie*",
            "hbm:snowglobe",
            "hbm:glitch",
            "hbm:particle_*",
            "hbm:dummy_*",
            "hbm:template_*",
            "hbm:test_*",
            "hbm:debug_*",
            "hbm:fluid_icon");

    @Override
    public void substitute() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(CONFIG);
        if (!Files.isRegularFile(path)) writeTemplate(path);
    }

    @Override
    public void declare() {
        // Nothing to register.
    }

    @Override
    public void registered() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve(CONFIG);
        Config config = readConfig(configPath);

        Map<String, Long> values = new TreeMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (id == null || !"hbm".equals(id.getNamespace())) continue;
            String key = id.toString();
            if (matchesAny(key, config.blacklist())) continue;
            Long explicit = config.overrides().get(key);
            values.put(key, explicit != null ? explicit : valueFor(id.getPath(), config.defaultValue()));
        }

        writeValues(values);
        if (values.isEmpty()) {
            LOG.warn("no HBM items were found; is the mod installed?");
            return;
        }

        int registered = pushToProjectE(values);
        if (registered < 0) {
            LOG.info("ProjectE is not installed; wrote {} EMC values to {}/values.json", values.size(), OUT_DIR);
        } else {
            LOG.info("registered {} EMC values with ProjectE ({} ids)", registered, values.size());
        }
    }

    private static Config readConfig(Path path) {
        long defaultValue = 64L;
        List<String> blacklist = new ArrayList<>(DEFAULT_BLACKLIST);
        Map<String, Long> overrides = new LinkedHashMap<>();
        if (!Files.isRegularFile(path)) return new Config(defaultValue, blacklist, overrides);

        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null) return new Config(defaultValue, blacklist, overrides);
            if (root.has("default")) defaultValue = root.get("default").getAsLong();
            if (root.has("blacklist") && root.get("blacklist").isJsonArray()) {
                blacklist.clear();
                for (JsonElement e : root.getAsJsonArray("blacklist")) blacklist.add(e.getAsString());
            }
            if (root.has("overrides") && root.get("overrides").isJsonObject()) {
                for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("overrides").entrySet()) {
                    overrides.put(e.getKey(), e.getValue().getAsLong());
                }
            }
        } catch (Exception e) {
            LOG.error("cannot read {}; using the defaults", path, e);
        }
        return new Config(defaultValue, blacklist, overrides);
    }

    private static long valueFor(String path, long fallback) {
        String id = path.toLowerCase(Locale.ROOT);
        if (id.contains("nugget")) return 7L;
        if (id.contains("tiny")) return 4L;
        if (id.contains("dust") || id.contains("powder")) return 16L;
        if (id.startsWith("crystal") || id.contains("_crystal") || id.startsWith("gem")) return 256L;
        if (id.startsWith("block_") || id.startsWith("ore_")) return 1024L;
        if (id.startsWith("machine_") || id.startsWith("cm_")) return 2048L;
        if (id.startsWith("ingot_") || id.startsWith("plate_") || id.startsWith("billet_")
                || id.startsWith("wire_") || id.startsWith("circuit_") || id.startsWith("part_")
                || id.startsWith("component_")) return 128L;
        return fallback;
    }

    private static boolean matchesAny(String id, List<String> patterns) {
        for (String glob : patterns) {
            if (glob != null && globToPattern(glob).matcher(id).matches()) return true;
        }
        return false;
    }

    private static Pattern globToPattern(String glob) {
        StringBuilder regex = new StringBuilder("^");
        for (int i = 0; i < glob.length(); i++) {
            char c = glob.charAt(i);
            if (c == '*') regex.append(".*");
            else if (c == '?') regex.append('.');
            else regex.append(Pattern.quote(String.valueOf(c)));
        }
        return Pattern.compile(regex.append('$').toString());
    }

    private static void writeValues(Map<String, Long> values) {
        Path dir = FabricLoader.getInstance().getConfigDir().resolve(OUT_DIR);
        Path file = dir.resolve("values.json");
        JsonObject root = new JsonObject();
        root.addProperty("_comment",
                "Generated by HBM's NTM NT:EMC. Key = item id, value = EMC. Regenerate by deleting this file "
                        + "and restarting; per-id overrides and the blacklist live in ../hbmnt-emc.json.");
        JsonObject table = new JsonObject();
        for (Map.Entry<String, Long> e : values.entrySet()) table.addProperty(e.getKey(), e.getValue());
        root.add("values", table);
        try {
            Files.createDirectories(dir);
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
            LOG.info("wrote {}", file);
        } catch (IOException e) {
            LOG.error("cannot write {}", file, e);
        }
    }

    /**
     * ProjectE's public API, reached without a compile dependency: {@code ProjectEAPI.getEMCProxy()}
     * exposes {@code registerCustomEMC(ItemStack, long)}. Newer ports renamed the service, so a few
     * method shapes are tried. Returns the number registered, or -1 when ProjectE is absent.
     */
    private static int pushToProjectE(Map<String, Long> values) {
        Object proxy;
        try {
            Class<?> api = Class.forName("moze_intel.projecte.api.ProjectEAPI");
            Method getter = findMethod(api, "getEMCProxy", 0);
            if (getter == null) getter = findMethod(api, "getEmcValueService", 0);
            if (getter == null) return -1;
            proxy = getter.invoke(null);
        } catch (ClassNotFoundException e) {
            return -1;
        } catch (ReflectiveOperationException | LinkageError e) {
            LOG.warn("ProjectE is present but its API could not be reached", e);
            return -1;
        }
        if (proxy == null) return -1;

        Method register = findMethod(proxy.getClass(), "registerCustomEMC", 2);
        if (register == null) register = findMethod(proxy.getClass(), "setEmcValue", 2);
        if (register == null) {
            LOG.warn("ProjectE's EMC service has no registerCustomEMC/setEmcValue method; values.json is still written");
            return 0;
        }
        register.setAccessible(true);

        int count = 0;
        for (Map.Entry<String, Long> e : values.entrySet()) {
            ResourceLocation id = ResourceLocation.tryParse(e.getKey());
            if (id == null) continue;
            Item item = BuiltInRegistries.ITEM.get(id);
            if (item == null || item == net.minecraft.world.item.Items.AIR) continue;
            try {
                register.invoke(proxy, new ItemStack(item), e.getValue());
                count++;
            } catch (ReflectiveOperationException | RuntimeException ex) {
                LOG.warn("ProjectE refused EMC for {}", id, ex);
                break;
            }
        }
        return count;
    }

    /** First public method with this name and argument count; used because the parameter types vary by port. */
    private static Method findMethod(Class<?> type, String name, int arity) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == arity) return method;
        }
        return null;
    }

    private static void writeTemplate(Path path) {
        JsonObject root = new JsonObject();
        root.addProperty("default", 64);
        root.addProperty("_comment",
                "EMC for every hbm: item except blacklist globs. Values follow the id (dust 16, ingot 128, "
                        + "block/ore 1024, machine 2048) unless overridden below. Rare/collectible ids are blacklisted.");
        JsonArray blacklist = new JsonArray();
        DEFAULT_BLACKLIST.forEach(blacklist::add);
        root.add("blacklist", blacklist);
        root.add("overrides", new JsonObject());
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException e) {
            LOG.error("cannot write {}", path, e);
        }
    }

    private record Config(long defaultValue, List<String> blacklist, Map<String, Long> overrides) {}
}
