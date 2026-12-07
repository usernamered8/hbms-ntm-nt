import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.golem.harness.api.Client;
import dev.golem.harness.api.Expect;
import dev.golem.harness.api.Fixtures;
import dev.golem.harness.api.Scenario;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The three optional addons and the showcase datapack, all in one real client.
 *
 * <p>The addons are dropped into {@code runs/harness/mods} as dev jars. This scenario reads the files
 * they must have produced ({@code hbmnt-fixed.json}, {@code hbmnt-emc/values.json}) and proves that
 * NT:Configured's override reached HBM's runtime config: {@code hbmnt-configured.json} asks for
 * {@code 1.20_enableGuns=false}, so a real gun must ignore both reload and fire, while {@code hbm.cfg}
 * itself must still say {@code true} (the override is never written back).
 *
 * <p>The datapack is pre-installed in the world's {@code datapacks}. After {@code /reload} the two
 * small structures are placed with {@code /place template} (the command for a datapack's
 * {@code structures/*.nbt}) and their corner blocks checked.
 */
public final class RcAddonsAndPack implements Scenario {

    private static final Path CONFIG = Path.of("versions/1.20.1-fabric/runs/harness/config");
    private static final String AMMO = "hbm:ammo_standard_m357_sp";
    private static final int Y = 140;

    @Override
    public void run(Client c) throws Exception {
        c.waitInWorld(120_000L);
        c.markLog();

        filesTheAddonsWrote();
        memoryName(c);

        String cfg = Files.readString(CONFIG.resolve("hbm.cfg"), StandardCharsets.UTF_8);
        Expect.that(cfg.contains("B:1.20_enableGuns=true"),
                "hbm.cfg keeps its own value; NT:Configured overrides are not written back");
        gunsIgnored(c);

        datapack(c);

        c.cmd("gamemode creative");
        c.cmd("forceload remove all");
        c.cmd("difficulty peaceful");
        Expect.logCleanSinceMark(c, "/(ERROR|FATAL)[]]|Exception");
    }

    private void filesTheAddonsWrote() throws Exception {
        Path fixedFile = CONFIG.resolve("hbmnt-fixed.json");
        Expect.that(Files.isRegularFile(fixedFile), "NT:Fixed created " + fixedFile);
        JsonObject fixed = JsonParser.parseString(Files.readString(fixedFile, StandardCharsets.UTF_8))
                .getAsJsonObject();
        Expect.that(fixed.has("repairDamageResistances")
                        && fixed.get("repairDamageResistances").getAsBoolean(),
                "NT:Fixed repairDamageResistances is on");

        Path configuredFile = CONFIG.resolve("hbmnt-configured.json");
        Expect.that(Files.isRegularFile(configuredFile), "NT:Configured's file is read from " + configuredFile);

        Path valuesFile = CONFIG.resolve("hbmnt-emc/values.json");
        Expect.that(Files.isRegularFile(valuesFile), "NT:EMC wrote " + valuesFile);
        JsonObject root = JsonParser.parseString(Files.readString(valuesFile, StandardCharsets.UTF_8))
                .getAsJsonObject();
        JsonObject values = root.getAsJsonObject("values");
        Expect.that(values.size() > 1000, "NT:EMC valued the whole item registry, got " + values.size());
        Expect.that(values.has("hbm:ingot_uranium"), "NT:EMC has hbm:ingot_uranium");
        Expect.equal(128L, values.get("hbm:ingot_uranium").getAsLong(), "NT:EMC ingot heuristic");
        JsonArray blacklistProbe = new JsonArray();
        for (String id : values.keySet()) {
            if (id.startsWith("hbm:coin_") || id.startsWith("hbm:holotape_") || id.startsWith("hbm:plushie")) {
                blacklistProbe.add(id);
            }
        }
        Expect.equal(0, blacklistProbe.size(), "NT:EMC leaves rare/collectible ids out: " + blacklistProbe);
    }

    /** hbm:memory shipped in 1.7 with the raw key item.null.name; NT:Fixed gives it a real name. */
    private void memoryName(Client c) {
        c.cmd("gamemode creative");
        c.cmd("clear @s");
        c.cmd("give @s hbm:memory");
        c.waitTicks(5);
        String name = null;
        for (JsonElement e : c.inventory().getAsJsonArray("slots")) {
            JsonObject slot = e.getAsJsonObject();
            if ("hbm:memory".equals(slot.get("id").getAsString())) {
                name = slot.get("name").getAsString();
            }
        }
        Expect.that(name != null, "hbm:memory is in the inventory");
        Expect.equal("MO8 Memory Card", name, "NT:Fixed renamed hbm:memory (was item.null.name)");
        c.cmd("clear @s");
    }

    /** 1.20_enableGuns=false from NT:Configured must reach the gun code, which otherwise fires and reloads. */
    private void gunsIgnored(Client c) {
        Fixtures.platform(c, 0, Y, 0, 14);
        c.cmd("fill -14 " + (Y + 1) + " -14 14 " + (Y + 12) + " 14 minecraft:air");
        c.cmd("difficulty normal");
        c.cmd("gamemode survival");
        c.cmd("kill @e[type=!player]");
        c.teleport(0.5, Y + 1, -6.5);
        c.look(0, 0);
        c.cmd("clear @s");
        c.cmd("give @s hbm:gun_light_revolver");
        c.cmd("give @s " + AMMO + " 64");
        c.hotbar(1);
        c.waitTicks(20);
        c.cmd("summon minecraft:iron_golem 0.5 " + (Y + 1) + " 2.5 {NoAI:1b,PersistenceRequired:1b}");
        c.waitTicks(5);
        c.lookAt(0.5, Y + 2.3, 2.5);

        int before = count(c, AMMO);
        double health = golemHealth(c);
        c.key("r");
        c.waitTicks(80);
        int afterReload = count(c, AMMO);
        c.keyDown("mouse.left");
        c.waitTicks(2);
        c.keyUp("mouse.left");
        c.waitTicks(20);
        double afterShot = golemHealth(c);
        System.out.println("[RcAddonsAndPack] ammo " + before + " -> " + afterReload + ", golem " + health
                + " -> " + afterShot);
        Expect.equal(before, afterReload, "NT:Configured disabled reloading (R consumed no rounds)");
        Expect.equal(health, afterShot, "NT:Configured disabled firing (golem health unchanged)");
        c.cmd("kill @e[type=!player]");
    }

    /** The showcase datapack after /reload: the two small structures land where the file says. */
    private void datapack(Client c) {
        // showcase_items spans 27x25 from 40,40, so the force-loaded area must reach x/z 67.
        c.cmd("forceload add 0 0 95 95");
        c.cmd("reload");
        c.waitTicks(40);
        c.cmd("gamemode creative");
        c.cmd("fill 8 " + Y + " 8 70 " + (Y + 6) + " 70 minecraft:air");
        c.waitTicks(2);

        c.cmd("place template hbmnt:showcase_bombs 20 " + Y + " 20");
        c.waitTicks(5);
        Expect.block(c, 20, Y, 20, "minecraft:grass_block");
        Expect.block(c, 20, Y + 1, 20, "hbm:bomb_multi");
        Expect.block(c, 26, Y + 1, 26, "hbm:trapdoor_steel");
        c.teleport(24.5, Y + 4, 16.5);
        c.look(0, 35);
        c.waitTicks(10);
        c.screenshot("showcase-bombs");

        c.cmd("place template hbmnt:showcase_items 40 " + Y + " 40");
        c.waitTicks(5);
        Expect.block(c, 40, Y, 40, "minecraft:stone");
        Expect.block(c, 40, Y + 1, 40, "minecraft:chest");
        Expect.block(c, 42, Y + 1, 40, "minecraft:chest");
        c.teleport(43.5, Y + 3, 38.5);
        c.look(0, 40);
        c.waitTicks(10);
        c.screenshot("showcase-items");
    }

    private static double golemHealth(Client c) {
        JsonObject p = new JsonObject();
        p.addProperty("radius", 32);
        p.addProperty("type", "minecraft:iron_golem");
        p.addProperty("server", true);
        JsonObject r = c.query("entities", p);
        JsonObject side = r.has("entities") ? r : r.getAsJsonObject("server");
        JsonArray list = side.getAsJsonArray("entities");
        Expect.that(list != null && list.size() > 0, "golem exists: " + r);
        return list.get(0).getAsJsonObject().get("health").getAsDouble();
    }

    private static int count(Client c, String item) {
        int n = 0;
        for (JsonElement e : c.inventory().getAsJsonArray("slots")) {
            JsonObject s = e.getAsJsonObject();
            if (item.equals(s.get("id").getAsString())) n += s.get("count").getAsInt();
        }
        return n;
    }
}
