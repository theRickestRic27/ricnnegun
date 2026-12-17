package dev.rics.rinnegan_swap.mixin;

import dev.rics.rinnegan_swap.RinneganSwap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Custom anvil prices for Unbreaking on the Rinnesharingan eye (I=5, II=15, III=30 levels). */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
    @Shadow @Final private DataSlot cost;

    @Inject(method = "createResult", at = @At("TAIL"))
    private void rics_rinnegan_swap$unbreakingCost(CallbackInfo ci) {
        AnvilMenu self = (AnvilMenu) (Object) this;
        ItemStack input = self.getSlot(0).getItem();
        ItemStack addition = self.getSlot(1).getItem();
        ItemStack result = self.getSlot(2).getItem();
        if (input.isEmpty() || addition.isEmpty() || result.isEmpty()) return;
        if (!RinneganSwap.isOverpoweredEye(input) || !RinneganSwap.isOverpoweredEye(result)) return;
        if (!addition.has(DataComponents.STORED_ENCHANTMENTS)) return;
        int level = 0;
        for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(result).entrySet()) {
            if (entry.getKey().is(Enchantments.UNBREAKING)) {
                level = entry.getIntValue();
                break;
            }
        }
        if (level < 1 || level > 3) return;
        this.cost.set(level == 1 ? 5 : level == 2 ? 15 : 30);
        // createResult calls broadcastChanges before returning; push the new price to clients too.
        self.broadcastChanges();
    }
}
