package com.rasmus.cropmod.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Hides that 26.4 dropped the mouse and time parameters from the screen drawing methods. */
public abstract class ModScreen extends Screen {

    protected ModScreen(Component title) {
        super(title);
    }

    protected abstract void drawForeground(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

    @Override
    public final void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        drawForeground(graphics, mouseX, mouseY);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }
}
