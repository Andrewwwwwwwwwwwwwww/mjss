package io.github.andrewwwwwwwwwwwwwww.mjss.mixin;

import io.github.andrewwwwwwwwwwwwwww.mjss.ShulkerTabs;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
    @Shadow @Final public Player player;

    @Inject(method = "dropAll", at = @At("TAIL"))
    private void mjss$dropTabs(final CallbackInfo ci) {
        if (this.player.level().isClientSide()) {
            return;
        }
        boolean any = false;
        for (ItemStack stack : ShulkerTabs.get(this.player)) {
            if (stack.isEmpty()) {
                continue;
            }
            any = true;
            ItemEntity drop = this.player.createItemStackToDrop(stack, true, false);
            if (drop != null) {
                this.player.level().addFreshEntity(drop);
            }
        }
        if (any) {
            ShulkerTabs.clear(this.player);
        }
    }
}
