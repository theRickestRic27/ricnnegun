package dev.rics.rinnegan_swap;

import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.rics.common_lib.WorldConfigSync;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.enchantment.Enchantments;

public final class RinneganSwap implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("rics_rinnegan_swap");
    private static final Identifier CONFIG_STORAGE = Identifier.fromNamespaceAndPath("rics_rinnegan_swap", "config");
    /** Set while a world is running so WorldConfigSync can update command storage. */
    private static volatile MinecraftServer activeServer;
    static Item standard;
    static Item overpowered;
    static final ResourceKey<CreativeModeTab> TAB = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("tools_and_utilities"));
    private static final Set<DataComponentType<?>> OLD_DEFAULTS = Set.of(
        DataComponents.ITEM_NAME, DataComponents.ITEM_MODEL, DataComponents.MAX_STACK_SIZE,
        DataComponents.ENCHANTMENT_GLINT_OVERRIDE, DataComponents.CONSUMABLE,
        DataComponents.USE_EFFECTS, DataComponents.CUSTOM_DATA, DataComponents.MAX_DAMAGE,
        DataComponents.DAMAGE, DataComponents.ENCHANTABLE, DataComponents.REPAIRABLE);

    private static Item register(String path, boolean reusable) {
        var key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("rics_rinnegan_swap", path));
        var properties = new Item.Properties().setId(key).stacksTo(reusable ? 1 : 16)
            .component(DataComponents.CONSUMABLE, Consumable.builder().consumeSeconds(1_000_000f)
                .animation(ItemUseAnimation.NONE).hasConsumeParticles(false).build())
            .component(DataComponents.USE_EFFECTS, new UseEffects(true, false, 1f));
        properties.component(DataComponents.ITEM_NAME, Component.translatable("item.rics_rinnegan_swap." + path)
            .withStyle(reusable ? ChatFormatting.DARK_PURPLE : ChatFormatting.LIGHT_PURPLE));
        if (reusable) {
            // Durability 64; Unbreaking via anvil. No forced glint.
            properties.durability(64).enchantable(15).repairable(Items.LAPIS_LAZULI);
        }
        // Lore is drawn in EyeItem.appendHoverText (default LORE component did not show in Mod Tests).
        int loreLines = reusable ? 1 : 2;
        return Registry.register(BuiltInRegistries.ITEM, key, new EyeItem(properties, reusable, loreLines));
    }

    /** True for the reusable Rinnesharingan eye stack (used by the anvil cost mixin). */
    public static boolean isOverpoweredEye(ItemStack stack) {
        return overpowered != null && stack.is(overpowered);
    }

    /** One durability on a successful survival Rinnesharingan swap (datapack calls {@code wear}). */
    private static int wearEye(ServerPlayer player) {
        var stack = player.getMainHandItem();
        if (!stack.is(overpowered) || !stack.isDamageableItem()) return 0;
        var level = player.level();
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) return 0;
        stack.hurtAndBreak(1, serverLevel, player, broken -> {});
        return 1;
    }

    /**
     * Runs the datapack use function for a player who just right-clicked an eye.
     * Used by {@link EyeItem} so Carpet bots that only hold use for one tick still cast.
     */
    static void triggerUse(ServerPlayer player) {
        var server = player.level().getServer();
        if (server == null) return;
        var source = player.createCommandSourceStack()
            .withPermission(PermissionSet.ALL_PERMISSIONS)
            .withSuppressedOutput();
        server.getCommands().performPrefixedCommand(source, "function rics_rinnegan_swap:use");
    }

    /** Copies the current configuration into the command storage read by the datapack functions. */
    public static void applyConfig(MinecraftServer server) {
        var tag = new CompoundTag();
        tag.putInt("max_distance", RinneganSwapConfig.maxDistance());
        tag.putInt("scan_distance", RinneganSwapConfig.scanDistance());
        tag.putInt("min_cost", RinneganSwapConfig.minCost());
        tag.putInt("player_delay", RinneganSwapConfig.playerDelaySeconds() * 20);
        tag.putInt("allow_players", RinneganSwapConfig.allowPlayerSwap() ? 1 : 0);
        server.getCommandStorage().set(CONFIG_STORAGE, tag);
    }

    /** Starts the shared cooldown of both eyes for a player (called by the datapack after a successful swap). */
    private static int startCooldown(ServerPlayer player) {
        return setCooldown(player, RinneganSwapConfig.cooldownSeconds() * 20);
    }

    /** Locks both eyes for the delay of a pending player swap (the normal cooldown starts when it ends or is cancelled). */
    private static int holdEyes(ServerPlayer player) {
        return setCooldown(player, RinneganSwapConfig.playerDelaySeconds() * 20);
    }

    private static int setCooldown(ServerPlayer player, int ticks) {
        var cooldowns = player.getCooldowns();
        if (ticks <= 0) {
            cooldowns.removeCooldown(BuiltInRegistries.ITEM.getKey(standard));
            cooldowns.removeCooldown(BuiltInRegistries.ITEM.getKey(overpowered));
            return 0;
        }
        cooldowns.addCooldown(BuiltInRegistries.ITEM.getKey(standard), ticks);
        cooldowns.addCooldown(BuiltInRegistries.ITEM.getKey(overpowered), ticks);
        return ticks;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> quote(String name, boolean price) {
        return Commands.literal(name).then(Commands.argument("target", EntityArgument.entity()).executes(context -> {
            var target = EntityArgument.getEntity(context, "target");
            int blocks = RinneganSwapConfig.blocks(context.getSource().getPosition().distanceTo(target.position()));
            return price ? RinneganSwapConfig.cost(blocks) : blocks;
        }));
    }

    /** Operators change world settings from the config screen; Ric's Common Lib wires Save / JOIN push. */
    private static void registerConfigSync() {
        WorldConfigSync.register(ConfigPacket.TYPE, ConfigPacket.CODEC, new WorldConfigSync.Handler<>() {
            @Override public boolean valid(ConfigPacket packet) { return packet.valid(); }
            @Override public void applyOnWorld(ConfigPacket packet) {
                RinneganSwapConfig.set(packet.maxDistance(), packet.maxCost(), packet.minCost(),
                    packet.cooldownSeconds(), packet.playerDelaySeconds(), packet.allowPlayerSwap());
                RinneganSwapConfig.save();
                var server = activeServer;
                if (server != null) applyConfig(server);
            }
            @Override public ConfigPacket current() { return ConfigPacket.current(); }
            @Override public void applyOnClient(ConfigPacket packet) {
                RinneganSwapConfig.set(packet.maxDistance(), packet.maxCost(), packet.minCost(),
                    packet.cooldownSeconds(), packet.playerDelaySeconds(), packet.allowPlayerSwap());
            }
            @Override public void reloadLocal() { RinneganSwapConfig.load(); }
            @Override public String deniedMessage() {
                return "Ric's Rinnegan Swap: only operators can change the settings.";
            }
            @Override public String savedMessage() {
                return "Ric's Rinnegan Swap: settings saved.";
            }
        });
    }

    static ItemStack upgrade(ItemStack stack) {
        if (!stack.is(Items.AMETHYST_SHARD)) return stack;
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) return stack;
        var tag = custom.copyTag();
        if (!tag.getBooleanOr("rinnegun", false)) return stack;

        var converted = new ItemStack(tag.getBooleanOr("reusable", false) ? overpowered : standard,
                                      stack.getCount());
        converted.applyComponents(stack.getComponentsPatch().forget(OLD_DEFAULTS::contains));
        tag.remove("rinnegun");
        tag.remove("reusable");
        if (!tag.isEmpty()) converted.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return converted;
    }

    @Override
    public void onInitialize() {
        RinneganSwapConfig.load();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> RinneganSwapConfig.load());
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            activeServer = server;
            applyConfig(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            if (activeServer == server) activeServer = null;
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("rics_rinnegan_swap")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("cooldown").executes(context -> {
                    var player = context.getSource().getPlayer();
                    return player == null ? 0 : startCooldown(player);
                }).then(Commands.literal("hold").executes(context -> {
                    var player = context.getSource().getPlayer();
                    return player == null ? 0 : holdEyes(player);
                })))
                .then(Commands.literal("wear").executes(context -> {
                    var player = context.getSource().getPlayer();
                    return player == null ? 0 : wearEye(player);
                }))
                // The datapack asks these two for the distance and the price, so the action bar, the swap and the
                // config screen examples all use RinneganSwapConfig.blocks and RinneganSwapConfig.cost.
                .then(quote("blocks", false))
                .then(quote("cost", true))));
        registerConfigSync();
        standard = register("eye", false);
        overpowered = register("overpowered_eye", true);
        // Rinnesharingan accepts only Unbreaking (I/II/III) via anvil; independent of game language.
        EnchantmentEvents.ALLOW_ENCHANTING.register((enchantment, target, context) -> {
            if (target.is(overpowered)) {
                return enchantment.is(Enchantments.UNBREAKING) ? TriState.TRUE : TriState.FALSE;
            }
            return TriState.DEFAULT;
        });
        CreativeModeTabEvents.modifyOutputEvent(TAB).register(output -> {
            output.accept(standard);
            output.accept(overpowered);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            for (var player : server.getPlayerList().getPlayers()) {
                var inventory = player.getInventory();
                for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                    var stack = inventory.getItem(slot);
                    var converted = upgrade(stack);
                    if (stack != converted) inventory.setItem(slot, converted);
                }
            }
        });
    }
}
