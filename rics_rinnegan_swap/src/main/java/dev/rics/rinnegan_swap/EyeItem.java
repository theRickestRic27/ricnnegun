package dev.rics.rinnegan_swap;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/**
 * Eye that triggers the swap cast from {@code Item.use}, not only from the {@code using_item}
 * advancement. Carpet {@code /player use} (once) starts and stops using in the same tick, so the
 * advancement never fires; calling the datapack here makes that path work.
 */
final class EyeItem extends Item {
    private final boolean reusable;
    private final int loreLines;

    EyeItem(Properties properties, boolean reusable, int loreLines) {
        super(properties);
        this.reusable = reusable;
        this.loreLines = loreLines;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            var stack = serverPlayer.getItemInHand(hand);
            if (serverPlayer.getCooldowns().isOnCooldown(stack)) {
                serverPlayer.level().playSound(null, serverPlayer.getX(), serverPlayer.getY(),
                    serverPlayer.getZ(), SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 1.0f, 1.0f);
                announce(serverPlayer, Component.translatable(
                    "message.rics_rinnegan_swap.cooldown", stack.getHoverName().getString()));
                return InteractionResult.FAIL;
            }
            RinneganSwap.triggerUse(serverPlayer);
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay display,
        Consumer<Component> tooltip,
        TooltipFlag flag
    ) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        String path = reusable ? "overpowered_eye" : "eye";
        for (int i = 1; i <= loreLines; i++) {
            tooltip.accept(Component.translatable("item.rics_rinnegan_swap." + path + ".lore." + i)
                .withStyle(style -> style.withItalic(false).withColor(ChatFormatting.GRAY)));
        }
    }

    /** Failure lines go to every player's chat so a Carpet bot's result is visible without its action bar. */
    static void announce(ServerPlayer user, Component reason) {
        var line = Component.empty()
            .append(user.getName().copy().withStyle(ChatFormatting.LIGHT_PURPLE))
            .append(Component.literal(" · ").withStyle(ChatFormatting.GRAY))
            .append(reason.copy().withStyle(ChatFormatting.RED));
        var server = user.level().getServer();
        if (server != null) {
            server.getPlayerList().broadcastSystemMessage(line, false);
        }
    }
}
