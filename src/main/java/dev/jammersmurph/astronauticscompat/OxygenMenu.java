package dev.jammersmurph.astronauticscompat;

import com.encdata.astronautics.content.misc.OxygenStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class OxygenMenu extends AbstractContainerMenu {
    public final boolean compressor;
    private final BlockPos pos;
    private final BlockEntity machine;
    private final Container inventory;
    private final DataSlot oxygen = DataSlot.standalone();
    private final DataSlot amount = DataSlot.standalone();
    private final DataSlot capacity = DataSlot.standalone();

    public OxygenMenu(int id, Inventory player, BlockPos pos, boolean compressor) {
        super(compressor ? Compat.COMPRESSOR.get() : Compat.DISTRIBUTOR.get(), id);
        this.compressor = compressor;
        this.pos = pos;
        machine = player.player.level().getBlockEntity(pos);
        inventory = !player.player.level().isClientSide && machine instanceof Container container
                ? container : new SimpleContainer(1);
        if (compressor) addSlot(new Slot(inventory, 0, 26, 38) {
            @Override public boolean mayPlace(ItemStack stack) { return Refill.accepts(stack); }
            @Override public int getMaxStackSize() { return 1; }
        });
        addDataSlot(oxygen);
        addDataSlot(amount);
        addDataSlot(capacity);
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) {
            addSlot(new Slot(player, 9 + row * 9 + col, 8 + col * 18, 94 + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(player, col, 8 + col * 18, 152));
    }

    public static void open(Player player, BlockPos pos, boolean compressor) {
        if (player instanceof ServerPlayer server) server.openMenu(new SimpleMenuProvider(
                (id, inventory, ignored) -> new OxygenMenu(id, inventory, pos, compressor),
                Component.translatable(compressor ? "block.astronautics.oxygen_compressor"
                        : "block.astronautics.oxygen_distributor")), pos);
    }

    public int oxygen() { return oxygen.get(); }
    public int amount() { return compressor ? amount.get() : oxygen(); }
    public int capacity() { return compressor ? capacity.get() : OxygenBuffer.CAPACITY; }

    @Override public void broadcastChanges() {
        if (machine != null && machine.getLevel() != null && !machine.getLevel().isClientSide) {
            oxygen.set(((OxygenMachine) machine).compat$oxygen().getFluidAmount());
            amount.set(OxygenStorage.get(inventory.getItem(0)));
            capacity.set(Refill.capacity(inventory.getItem(0)));
        }
        super.broadcastChanges();
    }

    @Override public boolean stillValid(Player player) {
        return machine != null && player.level().getBlockEntity(pos) == machine
                && player.distanceToSqr(pos.getCenter()) <= 64;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack item = slot.getItem();
        ItemStack copy = item.copy();
        int start = compressor ? 1 : 0;
        boolean moved;
        if (compressor && index == 0) moved = moveItemStackTo(item, start, slots.size(), true);
        else if (compressor && Refill.accepts(item)) moved = moveItemStackTo(item, 0, 1, false);
        else if (index < start + 27) moved = moveItemStackTo(item, start + 27, slots.size(), false);
        else moved = moveItemStackTo(item, start, start + 27, false);
        if (!moved) return ItemStack.EMPTY;
        if (item.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, item);
        return copy;
    }
}
