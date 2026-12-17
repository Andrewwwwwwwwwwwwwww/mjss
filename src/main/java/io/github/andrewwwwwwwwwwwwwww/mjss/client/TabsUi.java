package io.github.andrewwwwwwwwwwwwwww.mjss.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import io.github.andrewwwwwwwwwwwwwww.mjss.Mjss;
import io.github.andrewwwwwwwwwwwwwww.mjss.ShulkerTabs;
import io.github.andrewwwwwwwwwwwwwww.mjss.mixin.client.AbstractContainerScreenAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public final class TabsUi {
    public static final int TAB_WIDTH = 26;
    public static final int TAB_HEIGHT = 32;
    public static final int TAB_TOP = -28;
    public static final int VISIBLE_TOP = TAB_TOP + 2;
    public static final int[] TAB_X = {0, 30, 60, 90, 120, 150};

    private static final Identifier TAB_SPRITE = Identifier.fromNamespaceAndPath(Mjss.MOD_ID, "tab");
    private static final Identifier EMPTY_TAB_SPRITE = Identifier.fromNamespaceAndPath(Mjss.MOD_ID, "empty_tab");
    private static final Component EMPTY = Component.translatable("mjss.preview.empty").withStyle(ChatFormatting.GRAY);

    private TabsUi() {
    }

    private static int left(final InventoryScreen screen) {
        return ((AbstractContainerScreenAccessor) screen).mjss$getLeftPos();
    }

    private static int top(final InventoryScreen screen) {
        return ((AbstractContainerScreenAccessor) screen).mjss$getTopPos();
    }

    public static int tabAt(final InventoryScreen screen, final double mx, final double my) {
        int top = top(screen);
        if (my < top + VISIBLE_TOP || my >= top) {
            return -1;
        }
        int left = left(screen);
        for (int i = 0; i < ShulkerTabs.TAB_COUNT; i++) {
            int x = left + TAB_X[i];
            if (mx >= x && mx < x + TAB_WIDTH) {
                return i;
            }
        }
        return -1;
    }

    public static void drawTabs(final InventoryScreen screen, final GuiGraphicsExtractor graphics) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        List<ItemStack> tabs = ShulkerTabs.get(player);
        int left = left(screen), y = top(screen) + TAB_TOP;
        for (int i = 0; i < ShulkerTabs.TAB_COUNT; i++) {
            int x = left + TAB_X[i];
            graphics.blitSprite(GuiPipeline.TEXTURED, TAB_SPRITE, x, y, TAB_WIDTH, TAB_HEIGHT);
            ItemStack box = tabs.get(i);
            if (box.isEmpty()) {
                graphics.blitSprite(GuiPipeline.TEXTURED, EMPTY_TAB_SPRITE, x + 5, y + 9, 16, 16);
            } else {
                graphics.fakeItem(box, x + 5, y + 9);
            }
        }
    }

    public static void drawHover(final InventoryScreen screen, final GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        int mx = graphics.mouseX(), my = graphics.mouseY();
        if (player == null || mx < 0) {
            return;
        }
        int tab = tabAt(screen, mx, my);
        if (tab < 0) {
            return;
        }
        graphics.requestCursor(CursorTypes.POINTING_HAND);

        ItemStack box = ShulkerTabs.get(player, tab);
        if (box.isEmpty() || !player.containerMenu.getCarried().isEmpty()) {
            return;
        }

        List<ShulkerPreview.Entry> entries = merge(box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
        List<FormattedCharSequence> lines = new ArrayList<>(2);
        lines.add(box.getStyledHoverName().getVisualOrderText());
        Optional<TooltipComponent> image = Optional.empty();
        if (entries.isEmpty()) {
            lines.add(EMPTY.getVisualOrderText());
        } else {
            image = Optional.of(new ShulkerPreview(entries));
        }
        graphics.setTooltipForNextFrame(minecraft.font, lines, image, DefaultTooltipPositioner.INSTANCE, mx, my, true,
            box.get(DataComponents.TOOLTIP_STYLE), 1);
    }

    static List<ShulkerPreview.Entry> merge(final ItemContainerContents contents) {
        List<ShulkerPreview.Entry> out = new ArrayList<>();
        contents.nonEmptyItemCopyStream().forEach(stack -> {
            for (ShulkerPreview.Entry entry : out) {
                if (ItemStack.isSameItemSameComponents(entry.stack(), stack)) {
                    entry.add(stack.getCount());
                    return;
                }
            }
            out.add(new ShulkerPreview.Entry(stack.copyWithCount(1), stack.getCount()));
        });
        return out;
    }
}
