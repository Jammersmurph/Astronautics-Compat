package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.content.blocks.oxygen_compressor.OxygenCompressorBlockEntity;
import com.encdata.astronautics.content.misc.OxygenStorage;
import com.encdata.astronautics.registry.AstronauticsItems;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.jammersmurph.astronauticscompat.OxygenBuffer;
import dev.jammersmurph.astronauticscompat.OxygenMachine;
import dev.jammersmurph.astronauticscompat.Refill;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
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

@Mixin(OxygenCompressorBlockEntity.class)
public abstract class CompressorMixin implements OxygenMachine {
    @Shadow private ItemStack tank;
    @Unique private OxygenBuffer compat$buffer;

    @Override public OxygenBuffer compat$oxygen() {
        if (compat$buffer == null) compat$buffer = new OxygenBuffer(
                () -> ((KineticBlockEntity) (Object) this).setChanged());
        return compat$buffer;
    }

    @Inject(method = "serverTick", at = @At("HEAD"), cancellable = true)
    private static void compat$refill(Level level, BlockPos pos, BlockState state,
                                      OxygenCompressorBlockEntity machine, CallbackInfo ci) {
        ci.cancel();
        machine.tick();
        if (!machine.isPowered()) return;
        var inventory = (net.minecraft.world.Container) machine;
        ItemStack item = inventory.getItem(0);
        OxygenBuffer oxygen = ((OxygenMachine) (Object) machine).compat$oxygen();
        int moved = Refill.amount(OxygenStorage.get(item), Refill.capacity(item), oxygen.getFluidAmount());
        if (moved == 0) return;
        if (item.is(AstronauticsItems.EMPTY_OXYGEN_TANK.get())) {
            item = item.transmuteCopy(AstronauticsItems.OXYGEN_TANK.get(), 1);
            inventory.setItem(0, item);
        }
        OxygenStorage.insert(item, moved, Refill.capacity(item));
        oxygen.drain(moved, IFluidHandler.FluidAction.EXECUTE);
        machine.setChanged();
    }

    @Inject(method = "insertEmptyTank", at = @At("HEAD"), cancellable = true)
    private void compat$insert(ItemStack item, CallbackInfoReturnable<Boolean> cir) {
        boolean accepted = tank.isEmpty() && Refill.accepts(item);
        if (accepted) {
            tank = item.copyWithCount(1);
            ((KineticBlockEntity) (Object) this).setChanged();
        }
        cir.setReturnValue(accepted);
    }

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void compat$slot(int slot, ItemStack item, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(slot == 0 && Refill.accepts(item));
    }

    @Inject(method = "progress", at = @At("HEAD"), cancellable = true)
    private void compat$progress(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(OxygenStorage.get(tank));
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void compat$save(CompoundTag tag, HolderLookup.Provider registries, boolean packet, CallbackInfo ci) {
        tag.put("OxygenFluid", compat$oxygen().writeToNBT(registries, new CompoundTag()));
        tag.remove("Progress");
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void compat$load(CompoundTag tag, HolderLookup.Provider registries, boolean packet, CallbackInfo ci) {
        compat$oxygen().read(registries, tag.getCompound("OxygenFluid"));
    }
}
