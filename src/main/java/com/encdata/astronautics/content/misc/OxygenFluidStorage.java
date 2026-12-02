package com.encdata.astronautics.content.misc;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import java.util.function.Predicate;

/** A pipe-accessible oxygen buffer; tagged oxygen variants can top up one another. */
public final class OxygenFluidStorage extends FluidTank {
    public static final int CAPACITY = 8_000;
    public static final TagKey<Fluid> OXYGEN = TagKey.create(Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "oxygen"));
    private final Runnable changed;

    public OxygenFluidStorage(Runnable changed) {
        this(changed, OxygenFluidStorage::isOxygen);
    }

    OxygenFluidStorage(Runnable changed, Predicate<FluidStack> validator) {
        super(CAPACITY, validator);
        this.changed = changed;
    }

    public static boolean isOxygen(FluidStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(OXYGEN)) return true;
        // These known IDs also work before tags are available during world loading.
        return isKnownOxygenId(BuiltInRegistries.FLUID.getKey(stack.getFluid()));
    }

    static boolean isKnownOxygenId(ResourceLocation id) {
        return id != null && ((id.getNamespace().equals("astronautics")
                && (id.getPath().equals("oxygen") || id.getPath().equals("oxygen_flowing")))
                || (id.getNamespace().equals("create_submarine")
                && (id.getPath().equals("oxygen") || id.getPath().equals("flowing_oxygen")
                || id.getPath().equals("oxygen_flowing"))));
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (!isFluidValid(resource)) return 0;
        // Preserve the stored fluid identity for extraction, but accept either mod's oxygen.
        FluidStack compatible = isEmpty() ? resource : getFluid().copyWithAmount(resource.getAmount());
        return super.fill(compatible, action);
    }

    @Override
    protected void onContentsChanged() {
        changed.run();
    }

    public void load(HolderLookup.Provider registries, CompoundTag tag) {
        readFromNBT(registries, tag);
        if (!isEmpty() && !isOxygen(getFluid())) setFluid(FluidStack.EMPTY);
        else if (getFluidAmount() > getCapacity()) setFluid(getFluid().copyWithAmount(getCapacity()));
    }
}
