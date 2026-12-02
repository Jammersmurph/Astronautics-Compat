package com.encdata.astronautics.client.screens;

import com.encdata.astronautics.content.misc.OxygenDistributorMenu;
import com.encdata.astronautics.content.misc.OxygenFluidStorage;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class OxygenDistributorScreen extends OxygenMachineScreen<OxygenDistributorMenu> {
    public OxygenDistributorScreen(OxygenDistributorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected int progress() {
        return menu.oxygen();
    }

    @Override
    protected int progressCapacity() {
        return OxygenFluidStorage.CAPACITY;
    }

    @Override
    protected Component progressText() {
        return Component.translatable("gui.astronautics.oxygen.fluid_amount", menu.oxygen(), OxygenFluidStorage.CAPACITY);
    }

    @Override
    protected boolean hasMachineSlot() { return false; }

    @Override
    protected Component secondaryText() {
        return Component.translatable("gui.astronautics.oxygen.buffer", menu.oxygen(), OxygenFluidStorage.CAPACITY);
    }
}
