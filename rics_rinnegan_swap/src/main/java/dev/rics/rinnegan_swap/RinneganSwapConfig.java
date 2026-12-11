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
 * <p>A swap is possible up to {@link #maxDistance} blocks away (straight line). The distance is counted in whole
 * blocks, rounded up (what the action bar shows). Its cost scales linearly with that distance: a target at
 * {@link #maxDistance} costs {@link #maxCost} levels, closer targets cost proportionally less, rounded down, never
 * less than {@link #minCost} levels and never more than {@link #maxCost}.
 *
 * <p>{@link #blocks} and {@link #cost(int, int, int, int)} are the only implementation of the distance and the
 * price: the datapack (action bar and the swap itself) and the config screen examples all call them.
 */
public final class RinneganSwapConfig {
    public static final int DEFAULT_DISTANCE = 100;
    public static final int DEFAULT_COST = 30;
    public static final int DEFAULT_MIN_COST = 3;
    public static final int DEFAULT_COOLDOWN = 5;
    /** Seconds the player who is swapped has to cancel (by crouching); 0 swaps players at once. */
    public static final int DEFAULT_PLAYER_DELAY = 3;
    public static final int MAX_PLAYER_DELAY = 60;
    public static final int MIN_DISTANCE = 1;
    public static final int MAX_DISTANCE = 256;
    /** Lowest value of the maximum and the minimum cost. */
    public static final int LOWEST_COST = 1;
    public static final int MAX_COST = 1000;
    /** Seconds before an eye can be used again after a successful swap, 0 = no cooldown. */
    public static final int MAX_COOLDOWN = 600;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static volatile int maxDistance = DEFAULT_DISTANCE;
    private static volatile int maxCost = DEFAULT_COST;
    private static volatile int minCost = DEFAULT_MIN_COST;
    private static volatile int cooldownSeconds = DEFAULT_COOLDOWN;
    private static volatile int playerDelaySeconds = DEFAULT_PLAYER_DELAY;
    private static volatile boolean allowPlayerSwap = true;

    private RinneganSwapConfig() {}

    public static int maxDistance() { return maxDistance; }

    public static int maxCost() { return maxCost; }

    public static int minCost() { return minCost; }

    public static int cooldownSeconds() { return cooldownSeconds; }

    public static int playerDelaySeconds() { return playerDelaySeconds; }

    public static boolean allowPlayerSwap() { return allowPlayerSwap; }

    /** Targets up to 1.5x the maximum distance are detected so the player can be told they are too far. */
    public static int scanDistance() { return (maxDistance * 3 + 1) / 2; }

    /** True when the values are inside their limits and the minimum cost does not exceed the maximum cost. */
    public static boolean valid(int distance, int cost, int min, int cooldown, int playerDelay) {
        return distance >= MIN_DISTANCE && distance <= MAX_DISTANCE
            && cost >= LOWEST_COST && cost <= MAX_COST
            && min >= LOWEST_COST && min <= cost
            && cooldown >= 0 && cooldown <= MAX_COOLDOWN
            && playerDelay >= 0 && playerDelay <= MAX_PLAYER_DELAY;
    }

    public static void set(int distance, int cost, int min, int cooldown, int playerDelay, boolean allowPlayers) {
        maxDistance = Math.clamp(distance, MIN_DISTANCE, MAX_DISTANCE);
        maxCost = Math.clamp(cost, LOWEST_COST, MAX_COST);
        minCost = Math.clamp(min, LOWEST_COST, maxCost);
        cooldownSeconds = Math.clamp(cooldown, 0, MAX_COOLDOWN);
        playerDelaySeconds = Math.clamp(playerDelay, 0, MAX_PLAYER_DELAY);
        allowPlayerSwap = allowPlayers;
    }

    public static void reset() { set(DEFAULT_DISTANCE, DEFAULT_COST, DEFAULT_MIN_COST, DEFAULT_COOLDOWN, DEFAULT_PLAYER_DELAY, true); }

    /** Distance shown and priced: the straight-line distance in whole blocks, rounded up (0 for the same spot). */
    public static int blocks(double distance) {
        return (int) Math.max(0, Math.ceil(distance - 1.0E-6));
    }

    /** Levels for a target at the given whole-block distance (used by the datapack and by the config screen examples). */
    public static int cost(int blocks, int distance, int maxCost, int minCost) {
        long levels = (long) maxCost * blocks / Math.max(1, distance);
        return (int) Math.clamp(levels, minCost, maxCost);
    }

    /** Levels for a target at the given whole-block distance with the values in use. */
    public static int cost(int blocks) {
        return cost(blocks, maxDistance, maxCost, minCost);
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
            int min = json != null && json.has("min_cost") ? json.get("min_cost").getAsInt() : DEFAULT_MIN_COST;
            int cooldown = json != null && json.has("cooldown_seconds") ? json.get("cooldown_seconds").getAsInt() : DEFAULT_COOLDOWN;
            int delay = json != null && json.has("player_swap_delay_seconds") ? json.get("player_swap_delay_seconds").getAsInt() : DEFAULT_PLAYER_DELAY;
            boolean allow = json == null || !json.has("allow_player_swap") || json.get("allow_player_swap").getAsBoolean();
            set(distance, cost, min, cooldown, delay, allow);
        } catch (IOException | RuntimeException e) {
            RinneganSwap.LOGGER.warn("Could not read {}; using defaults", path, e);
            reset();
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("max_distance", maxDistance);
        json.addProperty("max_cost", maxCost);
        json.addProperty("min_cost", minCost);
        json.addProperty("cooldown_seconds", cooldownSeconds);
        json.addProperty("allow_player_swap", allowPlayerSwap);
        json.addProperty("player_swap_delay_seconds", playerDelaySeconds);
        try {
            Files.writeString(file(), GSON.toJson(json) + System.lineSeparator());
        } catch (IOException e) {
            RinneganSwap.LOGGER.warn("Could not write {}", file(), e);
        }
    }
}
