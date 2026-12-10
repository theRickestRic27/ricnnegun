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
 * Manhattan distance to the target: a Manhattan distance equal to {@link #maxDistance} costs {@link #maxCost}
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

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static volatile int maxDistance = DEFAULT_DISTANCE;
    private static volatile int maxCost = DEFAULT_COST;

    private RinneganSwapConfig() {}

    public static int maxDistance() { return maxDistance; }

    public static int maxCost() { return maxCost; }

    /** Targets up to 1.5x the maximum distance are detected so the player can be told they are too far. */
    public static int scanDistance() { return (maxDistance * 3 + 1) / 2; }

    public static void set(int distance, int cost) {
        maxDistance = Math.clamp(distance, MIN_DISTANCE, MAX_DISTANCE);
        maxCost = Math.clamp(cost, MIN_COST, MAX_COST);
    }

    public static void reset() { set(DEFAULT_DISTANCE, DEFAULT_COST); }

    /** Cost in levels for a target at the given Manhattan distance (same math as the datapack). */
    public static int cost(double manhattan, int distance, int cost) {
        long milli = (long) Math.floor(manhattan * 1000.0);
        long levels = (long) cost * milli / ((long) distance * 1000L);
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
            set(distance, cost);
        } catch (IOException | RuntimeException e) {
            RinneganSwap.LOGGER.warn("Could not read {}; using defaults", path, e);
            reset();
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("max_distance", maxDistance);
        json.addProperty("max_cost", maxCost);
        try {
            Files.writeString(file(), GSON.toJson(json) + System.lineSeparator());
        } catch (IOException e) {
            RinneganSwap.LOGGER.warn("Could not write {}", file(), e);
        }
    }
}
