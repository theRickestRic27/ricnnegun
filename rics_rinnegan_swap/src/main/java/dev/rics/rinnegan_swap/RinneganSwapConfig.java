package dev.rics.rinnegan_swap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Persistent configuration, stored in {@code config/rics_rinnegan_swap.json}.
 *
 * <p>A swap is possible up to {@link #maxDistance} blocks away (straight line). Its cost scales linearly with the
 * straight-line distance to the target: a target at {@link #maxDistance} costs {@link #maxCost}
 * levels, closer targets cost proportionally less, rounded down, never less than {@link #MIN_COST} levels and
 * never more than {@link #maxCost}.
 */
public final class RinneganSwapConfig {
    public static final int DEFAULT_DISTANCE = 100;
    public static final int DEFAULT_COST = 30;
    public static final int MIN_DISTANCE = 1;
    public static final int MAX_DISTANCE = 256;
    /** Costs are in the interval (2, maxCost], so 3 levels is the cheapest swap. */
    public static final int MIN_COST = 3;
    public static final int MAX_COST = 1000;
    public static final int DEFAULT_COOLDOWN = 5;
    /** Seconds before an eye can be used again after a successful swap, 0 = no cooldown. */
    public static final int MAX_COOLDOWN = 600;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static volatile int maxDistance = DEFAULT_DISTANCE;
    private static volatile int maxCost = DEFAULT_COST;
    private static volatile int cooldownSeconds = DEFAULT_COOLDOWN;

    private RinneganSwapConfig() {}

    public static int maxDistance() { return maxDistance; }

    public static int maxCost() { return maxCost; }

    public static int cooldownSeconds() { return cooldownSeconds; }

    /** Targets up to 1.5x the maximum distance are detected so the player can be told they are too far. */
    public static int scanDistance() { return (maxDistance * 3 + 1) / 2; }

    public static void set(int distance, int cost, int cooldown) {
        maxDistance = Math.clamp(distance, MIN_DISTANCE, MAX_DISTANCE);
        maxCost = Math.clamp(cost, MIN_COST, MAX_COST);
        cooldownSeconds = Math.clamp(cooldown, 0, MAX_COOLDOWN);
    }

    public static void reset() { set(DEFAULT_DISTANCE, DEFAULT_COST, DEFAULT_COOLDOWN); }

    /** Cost in levels for a target at the given straight-line distance (same math as the datapack, which works in tenths of a block). */
    public static int cost(double blocks, int distance, int cost) {
        long tenths = (long) Math.floor(blocks * 10.0);
        long levels = (long) cost * tenths / ((long) distance * 10L);
        return (int) Math.clamp(levels, MIN_COST, cost);
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("rics_rinnegan_swap.json");
    }

    public static void load() {
        Path path = file();
        if (!Files.exists(path)) {
            reset();
            save();
            return;
        }
        try {
            JsonObject json = GSON.fromJson(Files.readString(path), JsonObject.class);
            int distance = json != null && json.has("max_distance") ? json.get("max_distance").getAsInt() : DEFAULT_DISTANCE;
            int cost = json != null && json.has("max_cost") ? json.get("max_cost").getAsInt() : DEFAULT_COST;
            int cooldown = json != null && json.has("cooldown_seconds") ? json.get("cooldown_seconds").getAsInt() : DEFAULT_COOLDOWN;
            set(distance, cost, cooldown);
        } catch (IOException | RuntimeException e) {
            RinneganSwap.LOGGER.warn("Could not read {}; using defaults", path, e);
            reset();
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("max_distance", maxDistance);
        json.addProperty("max_cost", maxCost);
        json.addProperty("cooldown_seconds", cooldownSeconds);
        try {
            Files.writeString(file(), GSON.toJson(json) + System.lineSeparator());
        } catch (IOException e) {
            RinneganSwap.LOGGER.warn("Could not write {}", file(), e);
        }
    }
}
