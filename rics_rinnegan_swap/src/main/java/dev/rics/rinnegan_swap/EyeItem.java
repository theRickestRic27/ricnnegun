package dev.rics.rinnegan_swap;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * Eye that triggers the swap cast from {@code Item.use}, not only from the {@code using_item}
 * advancement. Carpet {@code /player use} (once) starts and stops using in the same tick, so the
 * advancement never fires; calling the datapack here makes that path work.
 */
final class EyeItem extends Item {
    EyeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            var stack = serverPlayer.getItemInHand(hand);
            if (serverPlayer.getCooldowns().isOnCooldown(stack)) {
                announce(serverPlayer, "Eye on cooldown");
                return InteractionResult.FAIL;
            }
            RinneganSwap.triggerUse(serverPlayer);
        }
        return super.use(level, player, hand);
    }

    /** Failure lines go to every player's chat so a Carpet bot's result is visible without its action bar. */
    static void announce(ServerPlayer user, String reason) {
        var line = Component.empty()
            .append(user.getName().copy().withStyle(ChatFormatting.LIGHT_PURPLE))
            .append(Component.literal(" · ").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(reason).withStyle(ChatFormatting.RED));
        var server = user.level().getServer();
        if (server != null) {
            server.getPlayerList().broadcastSystemMessage(line, false);
        }
    }
}
