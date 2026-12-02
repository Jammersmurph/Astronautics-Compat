package com.encdata.astronautics.content.blocks.oxygen_compressor;

import com.encdata.astronautics.content.misc.OxygenStorage;
import com.encdata.astronautics.content.misc.OxygenFluidStorage;
import com.encdata.astronautics.content.misc.OxygenTransfer;
import com.encdata.astronautics.registry.AstronauticsBlockEntities;
import com.encdata.astronautics.registry.AstronauticsItems;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

public final class OxygenCompressorBlockEntity extends KineticBlockEntity implements Container {
    public static final int FILL_RATE = 10;
    private static final String FLUID_TAG = "OxygenFluid";
    private static final String TANK_TAG = "Tank";
    private static final int TANK_SLOT = 0;
    private static final float MINIMUM_POWER_SPEED = 1.0F;
    private static final double MAX_INTERACTION_DISTANCE_SQUARED = 64.0;

    private ItemStack tank = ItemStack.EMPTY;
    private final OxygenFluidStorage oxygen = new OxygenFluidStorage(this::setChanged);

    public OxygenCompressorBlockEntity(BlockPos pos, BlockState state) {
        super(AstronauticsBlockEntities.OXYGEN_COMPRESSOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OxygenCompressorBlockEntity compressor) {
        compressor.tick();
        if (!compressor.isPowered()) return;
        int moved = OxygenTransfer.amount(OxygenStorage.get(compressor.tank),
                OxygenStorage.capacity(compressor.tank), compressor.oxygen.getFluidAmount(), FILL_RATE);
        if (moved <= 0) return;
        if (compressor.tank.is(AstronauticsItems.EMPTY_OXYGEN_TANK.get())) {
            compressor.tank = compressor.tank.transmuteCopy(AstronauticsItems.OXYGEN_TANK.get(), 1);
        }
        OxygenStorage.insert(compressor.tank, moved, OxygenStorage.capacity(compressor.tank));
        compressor.oxygen.drain(moved, IFluidHandler.FluidAction.EXECUTE);
        compressor.setChanged();
    }

    public IFluidHandler getOxygenHandler(@Nullable Direction side) {
        return oxygen;
    }

    public int oxygenAmount() {
        return oxygen.getFluidAmount();
    }

    public boolean insertEmptyTank(ItemStack stack) {
        if (!tank.isEmpty() || !OxygenStorage.canRefill(stack)) {
            return false;
        }
        tank = stack.copyWithCount(1);
        setChanged();
        return true;
    }

    public ItemStack removeTank() {
        ItemStack result = tank;
        tank = ItemStack.EMPTY;
        setChanged();
        return result;
    }

    public int progress() {
        return OxygenStorage.get(tank);
    }

    public int itemCapacity() {
        return OxygenStorage.capacity(tank);
    }

    public ItemStack tank() {
        return tank;
    }

    public boolean isPowered() {
        return Math.abs(getSpeed()) >= MINIMUM_POWER_SPEED && !isOverStressed();
    }
    @Override
    public float calculateStressApplied() {
        return 8.0F;
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return tank.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot == TANK_SLOT ? tank : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot != TANK_SLOT) return ItemStack.EMPTY;
        ItemStack result = tank.split(amount);
        setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot != TANK_SLOT) return ItemStack.EMPTY;
        ItemStack result = tank;
        tank = ItemStack.EMPTY;
        return result;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot != TANK_SLOT) return;
        tank = stack.copyWithCount(Math.min(1, stack.getCount()));
        setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == TANK_SLOT && OxygenStorage.canRefill(stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return level != null
                && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getCenter()) <= MAX_INTERACTION_DISTANCE_SQUARED;
    }

    @Override
    public void clearContent() {
        tank = ItemStack.EMPTY;
        setChanged();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!tank.isEmpty()) tag.put(TANK_TAG, tank.save(registries));
        tag.put(FLUID_TAG, oxygen.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank = tag.contains(TANK_TAG)
                ? ItemStack.parseOptional(registries, tag.getCompound(TANK_TAG)) : ItemStack.EMPTY;
        oxygen.load(registries, tag.getCompound(FLUID_TAG));
    }
}
