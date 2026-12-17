package io.github.andrewwwwwwwwwwwwwww.mjss.network;

import io.github.andrewwwwwwwwwwwwwww.mjss.Mjss;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TabSwapPayload(int tab) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TabSwapPayload> TYPE =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(Mjss.MOD_ID, "tab_swap"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TabSwapPayload> CODEC =
        ByteBufCodecs.VAR_INT.map(TabSwapPayload::new, TabSwapPayload::tab).cast();

    @Override
    public CustomPacketPayload.Type<TabSwapPayload> type() {
        return TYPE;
    }
}
