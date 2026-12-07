package com.hbmnt.fixed;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.golem.core.platform.ModEntry;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.Version;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The bug-fix addon. Its first fix is the missing worn-armour attack/damage handlers: the Fabulous
 * Hat and No.9 helmets are defined by {@code ModArmorSetBItems.registerResistances()} and
 * {@code ModArmorSetItems.registerResistances()}, which builds before 1.0.8 never called from
 * {@code DamageResistanceHandler.init()}. The addon calls them only on those older builds; on 1.0.8
 * and newer the core already does it, and registering twice would run the helmet effects twice.
 *
 * <p>It also supplies readable names for items that 1.7 shipped with a raw translation key
 * ({@code item.hbm.memory} was literally {@code item.null.name}). That part is a resource override
 * and needs no code.
 */
public final class FixedAddon implements ModEntry {

    private static final Logger LOG = LoggerFactory.getLogger("hbmnt-fixed");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE = "hbmnt-fixed.json";

    private static Version firstFixedCore() {
        try {
            return Version.parse("1.0.8");
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void substitute() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE);
        if (!Files.isRegularFile(path)) {
            writeTemplate(path);
        }
    }

    @Override
    public void declare() {
        // Nothing to register.
    }

    @Override
    public void registered() {
        if (!repairDamageResistances()) return;

        String version = FabricLoader.getInstance().getModContainer("hbm")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
        Version parsed;
        try {
            parsed = Version.parse(version);
        } catch (Exception e) {
            parsed = null;
        }
        Version fixedIn = firstFixedCore();
        if (parsed != null && fixedIn != null && parsed.compareTo(fixedIn) >= 0) {
            LOG.info("HBM {} already registers the armour resistances; nothing to repair", version);
            return;
        }

        try {
            com.hbm.items.ModArmorSetBItems.registerResistances();
            com.hbm.items.ModArmorSetItems.registerResistances();
            LOG.info("registered the missing final-armour attack/damage handlers on HBM {}", version);
        } catch (LinkageError | RuntimeException e) {
            LOG.warn("could not register the armour resistances on HBM {}", version, e);
        }
    }

    private static boolean repairDamageResistances() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE);
        if (!Files.isRegularFile(path)) return true;
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null || !root.has("repairDamageResistances")) return true;
            return root.get("repairDamageResistances").getAsBoolean();
        } catch (Exception e) {
            LOG.warn("cannot read {}; keeping the fix enabled", path, e);
            return true;
        }
    }

    private static void writeTemplate(Path path) {
        JsonObject root = new JsonObject();
        root.addProperty("repairDamageResistances", true);
        root.addProperty("_comment",
                "Call the final-armour resistance registration on HBM builds before 1.0.8, where the Fabulous Hat "
                        + "and No.9 helmets silently did nothing. On 1.0.8+ the core does it and this addon does not "
                        + "register them a second time.");
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException e) {
            LOG.error("cannot write {}", path, e);
        }
    }
}
