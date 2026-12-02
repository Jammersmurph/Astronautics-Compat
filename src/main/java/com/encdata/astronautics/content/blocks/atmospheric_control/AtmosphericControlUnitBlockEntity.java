package com.encdata.astronautics.content.blocks.atmospheric_control;

import com.encdata.astronautics.content.misc.OxygenFluidStorage;
import com.encdata.astronautics.content.misc.OxygenStorage;
import com.encdata.astronautics.content.misc.ShipAtmosphereSystem;
import com.encdata.astronautics.registry.AstronauticsBlockEntities;
import com.encdata.astronautics.registry.AstronauticsFluids;
import com.encdata.astronautics.registry.AstronauticsItems;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.block.BlockEntitySubLevelActor;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

public final class AtmosphericControlUnitBlockEntity extends KineticBlockEntity
        implements BlockEntitySubLevelActor {
    private static final String FLUID_TAG = "OxygenFluid";
    private static final String LEGACY_RETURN_TAG = "LegacyTankReturn";
    private final OxygenFluidStorage oxygen = new OxygenFluidStorage(this::setChanged);
    // One-time refund for tanks installed before the distributor became fluid-only.
    private ItemStack legacyTankReturn = ItemStack.EMPTY;

    public AtmosphericControlUnitBlockEntity(BlockPos pos, BlockState state) {
        super(AstronauticsBlockEntities.OXYGEN_DISTRIBUTOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  AtmosphericControlUnitBlockEntity unit) {
        unit.tick();
        unit.dropLegacyTank();
        boolean powered = unit.isPowered();
        if (state.getValue(AtmosphericControlUnitBlock.POWERED) != powered) {
            level.setBlock(pos, state.setValue(AtmosphericControlUnitBlock.POWERED, powered), 3);
        }
        var subLevel = Sable.HELPER.getContaining(level, pos);
        if (subLevel instanceof ServerSubLevel serverSubLevel) {
            ShipAtmosphereSystem.register(unit, serverSubLevel);
        } else {
            ShipAtmosphereSystem.registerWorld(unit);
        }
    }

    @Override
    public void sable$physicsTick(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep) {
        ShipAtmosphereSystem.register(this, subLevel);
    }

    public int oxygenAmount() {
        return oxygen.getFluidAmount();
    }

    public int drainOxygen(int requested) {
        return oxygen.drain(requested, IFluidHandler.FluidAction.EXECUTE).getAmount();
    }

    public IFluidHandler getOxygenHandler(@Nullable Direction side) {
        return oxygen;
    }

    public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getCenter()) <= 64.0;
    }

    public boolean isPowered() {
        return level != null && !level.isClientSide && Math.abs(getSpeed()) >= 1.0F && !isOverStressed();
    }

    public void dropLegacyTank() {
        if (level == null || level.isClientSide || legacyTankReturn.isEmpty()) return;
        Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, legacyTankReturn);
        legacyTankReturn = ItemStack.EMPTY;
        setChanged();
    }

    @Override
    public float calculateStressApplied() { return 4.0F; }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put(FLUID_TAG, oxygen.writeToNBT(registries, new CompoundTag()));
        if (!legacyTankReturn.isEmpty()) tag.put(LEGACY_RETURN_TAG, legacyTankReturn.save(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        oxygen.load(registries, tag.getCompound(FLUID_TAG));
        legacyTankReturn = tag.contains(LEGACY_RETURN_TAG)
                ? ItemStack.parseOptional(registries, tag.getCompound(LEGACY_RETURN_TAG)) : ItemStack.EMPTY;
        if (!tag.contains(FLUID_TAG) && tag.contains("OxygenTank")) {
            ItemStack old = ItemStack.parseOptional(registries, tag.getCompound("OxygenTank"));
            if (old.is(AstronauticsItems.OXYGEN_TANK.get())) {
                int amount = Math.min(OxygenStorage.TANK_CAPACITY, OxygenStorage.get(old));
                if (amount > 0) oxygen.setFluid(new FluidStack(AstronauticsFluids.OXYGEN.source.get(), amount));
                legacyTankReturn = old.transmuteCopy(AstronauticsItems.EMPTY_OXYGEN_TANK.get(), 1);
                OxygenStorage.set(legacyTankReturn, 0);
            } else {
                legacyTankReturn = old;
            }
        }
    }
}
