package com.rasmus.cropmod.config;

import me.shedaniel.clothconfig2.gui.entries.TooltipListEntry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Hides that 26.4 dropped the mouse and time parameters from the row drawing. */
@SuppressWarnings("deprecation")
abstract class RowEntry<T> extends TooltipListEntry<T> {

    RowEntry(Component fieldName) {
        super(fieldName, null, false);
    }

    protected abstract void drawRow(GuiGraphicsExtractor graphics, int x, int y, int width, int mouseX, int mouseY);

    @Override
    public final void extractRenderState(GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth,
            int entryHeight, boolean isHovered) {
        super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, isHovered);
        drawRow(graphics, x, y, entryWidth, graphics.mouseX(), graphics.mouseY());
    }
}
