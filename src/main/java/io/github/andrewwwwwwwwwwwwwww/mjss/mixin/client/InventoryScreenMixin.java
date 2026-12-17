package io.github.andrewwwwwwwwwwwwwww.mjss.mixin.client;

import io.github.andrewwwwwwwwwwwwwww.mjss.client.TabsUi;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {
    @Inject(
        method = "extractBackground",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"
        )
    )
    private void mjss$drawTabs(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
        TabsUi.drawTabs((InventoryScreen) (Object) this, graphics);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void mjss$drawHover(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
        TabsUi.drawHover((InventoryScreen) (Object) this, graphics);
    }
}
