package io.github.andrewwwwwwwwwwwwwww.mjss.mixin.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int mjss$getLeftPos();

    @Accessor("topPos")
    int mjss$getTopPos();
}
