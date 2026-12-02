package dev.jammersmurph.astronauticscompat.client;

import dev.jammersmurph.astronauticscompat.OxygenBuffer;
import dev.jammersmurph.astronauticscompat.OxygenMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Addon-owned UI; no copied or bundled Panelworks code or textures. */
public final class OxygenScreen extends AbstractContainerScreen<OxygenMenu> {
    public OxygenScreen(OxygenMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 176;
        inventoryLabelY = 82;
    }
    @Override protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xffc6c6c6);
        g.fill(x + 7, y + 19, x + 169, y + 80, 0xff999999);
        for (var slot : menu.slots) {
            g.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0xff373737);
            g.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, 0xff8b8b8b);
        }
        int capacity = menu.capacity();
        int width = capacity <= 0 ? 0 : Math.clamp((long) menu.amount() * 86 / capacity, 0, 86);
        g.fill(x + 76, y + 48, x + 162, y + 55, 0xff373737);
        g.fill(x + 76, y + 48, x + 76 + width, y + 55, 0xff36c7ff);
    }
    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        String value = menu.amount() + " / " + menu.capacity() + " mB";
        g.drawString(font, value, 76, 37, 0xff404040, false);
        g.drawString(font, "O2: " + menu.oxygen() + " / " + OxygenBuffer.CAPACITY + " mB",
                9, 68, 0xff404040, false);
    }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
