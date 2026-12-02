package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.content.blocks.atmospheric_control.AtmosphericControlUnitBlockEntity;
import com.encdata.astronautics.content.misc.OxygenStorage;
import com.encdata.astronautics.registry.AstronauticsItems;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.jammersmurph.astronauticscompat.OxygenBuffer;
import dev.jammersmurph.astronauticscompat.OxygenMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AtmosphericControlUnitBlockEntity.class)
public abstract class DistributorMixin implements OxygenMachine {
    @Shadow private ItemStack oxygenTank;
    @Unique private ItemStack compat$refund = ItemStack.EMPTY;
    @Unique private OxygenBuffer compat$buffer;

    @Override public OxygenBuffer compat$oxygen() {
        if (compat$buffer == null) compat$buffer = new OxygenBuffer(
                () -> ((KineticBlockEntity) (Object) this).setChanged());
        return compat$buffer;
    }

    @Inject(method = "getOxygenHandler", at = @At("HEAD"), cancellable = true)
    private void compat$pipes(Direction side, CallbackInfoReturnable<IFluidHandler> cir) {
        cir.setReturnValue(compat$oxygen());
    }

    @Inject(method = "drainOxygen", at = @At("HEAD"), cancellable = true)
    private void compat$consume(int requested, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(compat$oxygen().drain(Math.max(0, requested),
                IFluidHandler.FluidAction.EXECUTE).getAmount());
    }

    @Inject(method = "insertOxygenTank", at = @At("HEAD"), cancellable = true)
    private void compat$noInstalledTank(ItemStack item, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void compat$noAutomationSlot(int slot, ItemStack item, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "setItem", at = @At("HEAD"), cancellable = true)
    private void compat$noSlot(int slot, ItemStack item, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "serverTick", at = @At("TAIL"))
    private static void compat$refundTank(Level level, BlockPos pos, BlockState state,
                                          AtmosphericControlUnitBlockEntity unit, CallbackInfo ci) {
        ((OxygenMachine) (Object) unit).compat$dropLegacy();
    }

    @Override public void compat$dropLegacy() {
        var be = (KineticBlockEntity) (Object) this;
        if (be.getLevel() == null || be.getLevel().isClientSide || compat$refund.isEmpty()) return;
        var pos = be.getBlockPos();
        Containers.dropItemStack(be.getLevel(), pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, compat$refund);
        compat$refund = ItemStack.EMPTY;
        be.setChanged();
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void compat$save(CompoundTag tag, HolderLookup.Provider registries, boolean packet, CallbackInfo ci) {
        tag.remove("OxygenTank");
        tag.put("OxygenFluid", compat$oxygen().writeToNBT(registries, new CompoundTag()));
        if (!compat$refund.isEmpty()) tag.put("LegacyTankReturn", compat$refund.save(registries));
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void compat$load(CompoundTag tag, HolderLookup.Provider registries, boolean packet, CallbackInfo ci) {
        compat$oxygen().read(registries, tag.getCompound("OxygenFluid"));
        compat$refund = tag.contains("LegacyTankReturn")
                ? ItemStack.parseOptional(registries, tag.getCompound("LegacyTankReturn")) : ItemStack.EMPTY;
        if (!tag.contains("OxygenFluid") && !oxygenTank.isEmpty()) {
            compat$refund = oxygenTank.copy();
            if (oxygenTank.is(AstronauticsItems.OXYGEN_TANK.get())) {
                compat$oxygen().restoreLegacy(Math.min(OxygenStorage.TANK_CAPACITY, OxygenStorage.get(oxygenTank)));
                compat$refund = oxygenTank.transmuteCopy(AstronauticsItems.EMPTY_OXYGEN_TANK.get(), 1);
                OxygenStorage.set(compat$refund, 0);
            }
        }
        oxygenTank = ItemStack.EMPTY;
    }
}
