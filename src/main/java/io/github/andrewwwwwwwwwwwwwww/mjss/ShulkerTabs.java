package io.github.andrewwwwwwwwwwwwwww.mjss;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public final class ShulkerTabs {
    public static final int TAB_COUNT = 6;
    public static final int FIRST_MAIN_SLOT = Inventory.SELECTION_SIZE;
    public static final int MAIN_SLOTS = 27;

    public static final List<ItemStack> EMPTY = Collections.nCopies(TAB_COUNT, ItemStack.EMPTY);

    public static final AttachmentType<List<ItemStack>> TABS = AttachmentRegistry.<List<ItemStack>>builder()
        .initializer(() -> EMPTY)
        .persistent(ItemStack.OPTIONAL_CODEC.listOf().xmap(ShulkerTabs::normalize, list -> list))
        .syncWith(ItemStack.OPTIONAL_LIST_STREAM_CODEC.map(ShulkerTabs::normalize, list -> list), AttachmentSyncPredicate.targetOnly())
        .copyOnDeath()
        .buildAndRegister(Identifier.fromNamespaceAndPath(Mjss.MOD_ID, "tabs"));

    private ShulkerTabs() {
    }

    public static void init() {
    }

    private static List<ItemStack> normalize(final List<ItemStack> list) {
        List<ItemStack> out = new ArrayList<>(TAB_COUNT);
        for (int i = 0; i < TAB_COUNT; i++) {
            ItemStack stack = i < list.size() ? list.get(i) : null;
            out.add(stack == null ? ItemStack.EMPTY : stack);
        }
        return Collections.unmodifiableList(out);
    }

    public static List<ItemStack> get(final Player player) {
        return player.getAttachedOrElse(TABS, EMPTY);
    }

    public static ItemStack get(final Player player, final int tab) {
        return get(player).get(tab);
    }

    public static void set(final Player player, final int tab, final ItemStack stack) {
        List<ItemStack> copy = new ArrayList<>(get(player));
        copy.set(tab, stack);
        player.setAttached(TABS, Collections.unmodifiableList(copy));
    }

    public static void clear(final Player player) {
        player.setAttached(TABS, EMPTY);
    }

    public static boolean isShulkerBox(final ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock;
    }

    static ItemStack swap(final Player player, final ItemStack box) {
        if (!isShulkerBox(box) || box.has(DataComponents.CONTAINER_LOOT)) {
            return null;
        }

        ItemContainerContents contents = box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        List<ItemStack> boxItems = new ArrayList<>(contents.itemCopies().toList());
        while (boxItems.size() < MAIN_SLOTS) {
            boxItems.add(ItemStack.EMPTY);
        }

        Inventory inventory = player.getInventory();
        boolean changed = false;
        for (int i = 0; i < MAIN_SLOTS; i++) {
            int slot = FIRST_MAIN_SLOT + i;
            ItemStack fromInventory = inventory.getItem(slot);
            // shulker boxes stay where they are
            if (!fromInventory.isEmpty() && !fromInventory.getItem().canFitInsideContainerItems()) {
                continue;
            }

            ItemStack fromBox = boxItems.get(i);
            if (fromInventory.isEmpty() && fromBox.isEmpty()) {
                continue;
            }

            boxItems.set(i, fromInventory);
            inventory.setItem(slot, fromBox);
            changed = true;
        }

        if (!changed) {
            return null;
        }

        inventory.setChanged();
        ItemStack updated = box.copy();
        updated.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(boxItems));
        return updated;
    }
}
