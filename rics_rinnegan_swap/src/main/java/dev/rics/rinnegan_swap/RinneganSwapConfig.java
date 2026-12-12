package dev.rics.rinnegan_swap;

import dev.rics.common_lib.JsonConfigFile;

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

    /** Gson fields match the on-disk JSON keys. */
    public static final class Data {
        public int max_distance = DEFAULT_DISTANCE;
        public int max_cost = DEFAULT_COST;
        public int min_cost = DEFAULT_MIN_COST;
        public int cooldown_seconds = DEFAULT_COOLDOWN;
        public int player_swap_delay_seconds = DEFAULT_PLAYER_DELAY;
        public boolean allow_player_swap = true;
    }

    private static final JsonConfigFile<Data> FILE = new JsonConfigFile<>(
        "rics_rinnegan_swap",
        Data.class,
        Data::new,
        RinneganSwapConfig::sanitize,
        "Ric's Rinnegan Swap");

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

    public static void reset() {
        set(DEFAULT_DISTANCE, DEFAULT_COST, DEFAULT_MIN_COST, DEFAULT_COOLDOWN, DEFAULT_PLAYER_DELAY, true);
    }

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

    private static void sanitize(Data data) {
        if (data == null) {
            return;
        }
        data.max_distance = Math.clamp(data.max_distance, MIN_DISTANCE, MAX_DISTANCE);
        data.max_cost = Math.clamp(data.max_cost, LOWEST_COST, MAX_COST);
        data.min_cost = Math.clamp(data.min_cost, LOWEST_COST, data.max_cost);
        data.cooldown_seconds = Math.clamp(data.cooldown_seconds, 0, MAX_COOLDOWN);
        data.player_swap_delay_seconds = Math.clamp(data.player_swap_delay_seconds, 0, MAX_PLAYER_DELAY);
    }

    private static void apply(Data data) {
        sanitize(data);
        maxDistance = data.max_distance;
        maxCost = data.max_cost;
        minCost = data.min_cost;
        cooldownSeconds = data.cooldown_seconds;
        playerDelaySeconds = data.player_swap_delay_seconds;
        allowPlayerSwap = data.allow_player_swap;
    }

    private static Data snapshot() {
        Data data = new Data();
        data.max_distance = maxDistance;
        data.max_cost = maxCost;
        data.min_cost = minCost;
        data.cooldown_seconds = cooldownSeconds;
        data.player_swap_delay_seconds = playerDelaySeconds;
        data.allow_player_swap = allowPlayerSwap;
        return data;
    }

    public static void load() {
        apply(FILE.load());
    }

    public static void save() {
        FILE.save(snapshot());
    }
}
