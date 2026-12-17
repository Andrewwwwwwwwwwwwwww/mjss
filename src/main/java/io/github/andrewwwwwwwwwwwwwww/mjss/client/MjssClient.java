package io.github.andrewwwwwwwwwwwwwww.mjss.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.andrewwwwwwwwwwwwwww.mjss.ShulkerTabs;
import io.github.andrewwwwwwwwwwwwwww.mjss.network.TabClickPayload;
import io.github.andrewwwwwwwwwwwwwww.mjss.network.TabSwapPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public final class MjssClient implements ClientModInitializer {
    public static final KeyMapping SWAP_MODIFIER =
        new KeyMapping("key.mjss.swap_modifier", InputConstants.KEY_LALT, KeyMapping.Category.INVENTORY);

    private static boolean pressedOnTab;

    @Override
    public void onInitializeClient() {
        KeyMappingHelper.registerKeyMapping(SWAP_MODIFIER, KeyMappingContext.forScreen(InventoryScreen.class));

        ClientTooltipComponentCallback.EVENT.register(component ->
            component instanceof ShulkerPreview preview ? new ShulkerPreview.Client(preview) : null);

        ScreenEvents.AFTER_INIT.register((minecraft, screen, width, height) -> {
            if (!(screen instanceof InventoryScreen inventory)) {
                return;
            }
            pressedOnTab = false;
            ScreenMouseEvents.allowMouseClick(screen).register((s, event) -> onMouseClick(inventory, event));
            ScreenMouseEvents.allowMouseRelease(screen).register((s, event) -> onMouseRelease());
            ScreenKeyboardEvents.allowKeyPress(screen).register((s, event) -> onKeyPress(event));
        });
    }

    private static boolean onMouseClick(final InventoryScreen screen, final MouseButtonEvent event) {
        if (modifierDown()) {
            int hotbar = hotbarIndex(event);
            if (hotbar >= 0) {
                pressedOnTab = true;
                sendSwap(hotbar);
                return false;
            }
        }

        int tab = TabsUi.tabAt(screen, event.x(), event.y());
        if (tab < 0) {
            return true;
        }
        pressedOnTab = true;
        if (event.isLeftMouse()) {
            ClientPlayNetworking.send(new TabClickPayload(tab, event.hasShiftDown()));
        }
        // eat it, clicking outside the panel would throw the held item
        return false;
    }

    private static boolean onMouseRelease() {
        if (pressedOnTab) {
            pressedOnTab = false;
            return false;
        }
        return true;
    }

    private static boolean onKeyPress(final KeyEvent event) {
        if (!modifierDown()) {
            return true;
        }
        KeyMapping[] keys = Minecraft.getInstance().options.keyHotbarSlots;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].matches(event)) {
                if (!event.repeat()) {
                    sendSwap(i);
                }
                return false;
            }
        }
        return true;
    }

    private static int hotbarIndex(final MouseButtonEvent event) {
        KeyMapping[] keys = Minecraft.getInstance().options.keyHotbarSlots;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].matchesMouse(event)) {
                return i;
            }
        }
        return -1;
    }

    private static void sendSwap(final int hotbar) {
        if (hotbar < ShulkerTabs.TAB_COUNT) {
            ClientPlayNetworking.send(new TabSwapPayload(hotbar));
        }
    }

    static boolean modifierDown() {
        InputConstants.Key key = KeyMappingHelper.getBoundKeyOf(SWAP_MODIFIER);
        if (key.equals(InputConstants.UNKNOWN)) {
            return false;
        }
        if (key.getType() == InputConstants.Type.KEYBOARD) {
            return InputConstants.isKeyDown(key.getValue());
        }
        return SWAP_MODIFIER.isDown();
    }
}
