package io.github.andrewwwwwwwwwwwwwww.mjss;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import io.github.andrewwwwwwwwwwwwwww.mjss.network.TabClickPayload;
import io.github.andrewwwwwwwwwwwwwww.mjss.network.TabSwapPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public final class Mjss implements ModInitializer {
    public static final String MOD_ID = "mjss";

    private static final int LID_TICKS = 10;
    private static final Map<UUID, Integer> PENDING_CLOSE = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        ShulkerTabs.init();

        PayloadTypeRegistry.serverboundPlay().register(TabClickPayload.TYPE, TabClickPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TabSwapPayload.TYPE, TabSwapPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TabClickPayload.TYPE, (payload, context) -> onClick(context.player(), payload));
        ServerPlayNetworking.registerGlobalReceiver(TabSwapPayload.TYPE, (payload, context) -> onSwap(context.player(), payload.tab()));
        ServerTickEvents.END_SERVER_TICK.register(Mjss::tickSounds);
    }

    private static boolean canUseTabs(final ServerPlayer player, final int tab) {
        return tab >= 0 && tab < ShulkerTabs.TAB_COUNT
            && player.isAlive() && !player.isSpectator()
            && player.containerMenu == player.inventoryMenu;
    }

    private static void onClick(final ServerPlayer player, final TabClickPayload payload) {
        int tab = payload.tab();
        if (!canUseTabs(player, tab)) {
            return;
        }

        AbstractContainerMenu menu = player.containerMenu;
        ItemStack carried = menu.getCarried();
        ItemStack inTab = ShulkerTabs.get(player, tab);

        if (payload.shift()) {
            if (inTab.isEmpty() || !carried.isEmpty()) {
                return;
            }
            ItemStack moving = inTab.copy();
            if (player.getInventory().add(moving) && moving.isEmpty()) {
                ShulkerTabs.set(player, tab, ItemStack.EMPTY);
                menu.broadcastChanges();
            }
            return;
        }

        if (ShulkerTabs.isShulkerBox(carried)) {
            if (carried.getCount() == 1) {
                ShulkerTabs.set(player, tab, carried);
                menu.setCarried(inTab);
            } else if (inTab.isEmpty()) {
                ShulkerTabs.set(player, tab, carried.split(1));
            } else {
                return;
            }
            menu.broadcastChanges();
            return;
        }

        if (carried.isEmpty() && !inTab.isEmpty()) {
            swap(player, tab);
        }
    }

    private static void onSwap(final ServerPlayer player, final int tab) {
        if (canUseTabs(player, tab) && !ShulkerTabs.get(player, tab).isEmpty()) {
            swap(player, tab);
        }
    }

    private static void swap(final ServerPlayer player, final int tab) {
        ItemStack updated = ShulkerTabs.swap(player, ShulkerTabs.get(player, tab));
        if (updated == null) {
            return;
        }
        ShulkerTabs.set(player, tab, updated);
        player.containerMenu.broadcastChanges();
        playLid(player, SoundEvents.SHULKER_BOX_OPEN);
        PENDING_CLOSE.put(player.getUUID(), LID_TICKS);
    }

    private static void playLid(final ServerPlayer player, final SoundEvent sound) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.BLOCKS,
            0.5F, player.level().getRandom().nextFloat() * 0.1F + 0.9F);
    }

    private static void tickSounds(final MinecraftServer server) {
        if (PENDING_CLOSE.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Integer>> it = PENDING_CLOSE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> entry = it.next();
            int left = entry.getValue() - 1;
            if (left > 0) {
                entry.setValue(left);
                continue;
            }
            it.remove();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player != null) {
                playLid(player, SoundEvents.SHULKER_BOX_CLOSE);
            }
        }
    }
}
