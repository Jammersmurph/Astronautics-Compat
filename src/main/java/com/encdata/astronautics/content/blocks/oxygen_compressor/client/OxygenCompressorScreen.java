package com.encdata.astronautics.content.blocks.oxygen_compressor.client;

import com.encdata.astronautics.client.screens.OxygenMachineScreen;
import com.encdata.astronautics.content.misc.OxygenFluidStorage;
import com.encdata.astronautics.content.blocks.oxygen_compressor.OxygenCompressorMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class OxygenCompressorScreen extends OxygenMachineScreen<OxygenCompressorMenu> {
    public OxygenCompressorScreen(OxygenCompressorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected int progress() {
        return menu.progress();
    }

    @Override
    protected int progressCapacity() {
        return Math.max(1, menu.itemCapacity());
    }

    @Override
    protected Component progressText() {
        return Component.translatable("gui.astronautics.oxygen.item_amount", menu.progress(), menu.itemCapacity());
    }

    @Override
    protected Component secondaryText() {
        return Component.translatable("gui.astronautics.oxygen.buffer", menu.oxygen(), OxygenFluidStorage.CAPACITY);
    }
}
