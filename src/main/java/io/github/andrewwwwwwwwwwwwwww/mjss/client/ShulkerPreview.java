package io.github.andrewwwwwwwwwwwwwww.mjss.client;

import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public record ShulkerPreview(List<Entry> entries) implements TooltipComponent {

    public static final class Entry {
        private final ItemStack stack;
        private int count;

        Entry(final ItemStack stack, final int count) {
            this.stack = stack;
            this.count = count;
        }

        public ItemStack stack() {
            return this.stack;
        }

        public int count() {
            return this.count;
        }

        void add(final int more) {
            this.count += more;
        }
    }

    public static final class Client implements ClientTooltipComponent {
        private static final Identifier INVENTORY = Identifier.withDefaultNamespace("textures/gui/container/inventory.png");
        private static final int TEX = 256;
        private static final int PANEL_W = 176, PANEL_H = 166, BORDER = 4;
        private static final int SLOT_U = 7, SLOT_V = 83, SLOT = 18;
        private static final int PAD = 7;
        private static final int COLUMNS = 9;
        private static final int PANEL_FILL = 0xFFC6C6C6;

        private final List<Entry> entries;
        private final int columns, rows;

        public Client(final ShulkerPreview preview) {
            this.entries = preview.entries();
            this.columns = Math.max(1, Math.min(COLUMNS, this.entries.size()));
            this.rows = Math.max(1, (this.entries.size() + COLUMNS - 1) / COLUMNS);
        }

        private int panelWidth() {
            return this.columns * SLOT + PAD * 2;
        }

        private int panelHeight() {
            return this.rows * SLOT + PAD * 2;
        }

        @Override
        public int getWidth(final Font font) {
            return this.panelWidth();
        }

        @Override
        public int getHeight(final Font font) {
            return this.panelHeight() + 2;
        }

        @Override
        public void extractImage(final Font font, final int x, final int y, final int w, final int h, final GuiGraphicsExtractor graphics) {
            int pw = this.panelWidth(), ph = this.panelHeight();
            panel(graphics, x, y, pw, ph);
            for (int i = 0; i < this.entries.size(); i++) {
                int sx = x + PAD + (i % COLUMNS) * SLOT, sy = y + PAD + (i / COLUMNS) * SLOT;
                graphics.blit(GuiPipeline.TEXTURED, INVENTORY, sx, sy, SLOT_U, SLOT_V, SLOT, SLOT, TEX, TEX);
                Entry entry = this.entries.get(i);
                graphics.item(entry.stack(), sx + 1, sy + 1, i);
                graphics.itemDecorations(font, entry.stack(), sx + 1, sy + 1, ""); // bar only, count drawn below
                if (entry.count() != 1) {
                    count(graphics, font, countText(entry.count()), sx + 1, sy + 1);
                }
            }
        }

        private static void panel(final GuiGraphicsExtractor g, final int x, final int y, final int w, final int h) {
            int r = PANEL_W - BORDER, b = PANEL_H - BORDER;
            g.fill(x + BORDER, y + BORDER, x + w - BORDER, y + h - BORDER, PANEL_FILL);
            g.blit(GuiPipeline.TEXTURED, INVENTORY, x, y, 0, 0, BORDER, BORDER, TEX, TEX);
            g.blit(GuiPipeline.TEXTURED, INVENTORY, x + w - BORDER, y, r, 0, BORDER, BORDER, TEX, TEX);
            g.blit(GuiPipeline.TEXTURED, INVENTORY, x, y + h - BORDER, 0, b, BORDER, BORDER, TEX, TEX);
            g.blit(GuiPipeline.TEXTURED, INVENTORY, x + w - BORDER, y + h - BORDER, r, b, BORDER, BORDER, TEX, TEX);
            g.blit(GuiPipeline.TEXTURED, INVENTORY, x + BORDER, y, BORDER, 0, w - 2 * BORDER, BORDER, TEX, TEX);
            g.blit(GuiPipeline.TEXTURED, INVENTORY, x + BORDER, y + h - BORDER, BORDER, b, w - 2 * BORDER, BORDER, TEX, TEX);
            g.blit(GuiPipeline.TEXTURED, INVENTORY, x, y + BORDER, 0, BORDER, BORDER, h - 2 * BORDER, TEX, TEX);
            g.blit(GuiPipeline.TEXTURED, INVENTORY, x + w - BORDER, y + BORDER, r, BORDER, BORDER, h - 2 * BORDER, TEX, TEX);
        }

        private static void count(final GuiGraphicsExtractor g, final Font font, final String text, final int x, final int y) {
            g.pose().pushMatrix();
            g.pose().scale(0.5F, 0.5F);
            g.text(font, text, (x + 17) * 2 - font.width(text), (y + 12) * 2, 0xFFFFFFFF, true);
            g.pose().popMatrix();
        }

        static String countText(final int n) {
            if (n < 1000) {
                return Integer.toString(n);
            }
            int tenths = n / 100;
            return tenths % 10 == 0 ? (tenths / 10) + "k" : (tenths / 10) + "." + (tenths % 10) + "k";
        }
    }
}
