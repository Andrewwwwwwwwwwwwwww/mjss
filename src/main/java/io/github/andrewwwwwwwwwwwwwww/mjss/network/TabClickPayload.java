package io.github.andrewwwwwwwwwwwwwww.mjss.network;

import io.github.andrewwwwwwwwwwwwwww.mjss.Mjss;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TabClickPayload(int tab, boolean shift) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TabClickPayload> TYPE =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(Mjss.MOD_ID, "tab_click"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TabClickPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, TabClickPayload::tab,
        ByteBufCodecs.BOOL, TabClickPayload::shift,
        TabClickPayload::new);

    @Override
    public CustomPacketPayload.Type<TabClickPayload> type() {
        return TYPE;
    }
}
