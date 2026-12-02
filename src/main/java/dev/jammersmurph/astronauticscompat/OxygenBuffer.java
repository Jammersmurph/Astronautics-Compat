package dev.jammersmurph.astronauticscompat;

import com.encdata.astronautics.registry.AstronauticsFluids;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** A shared pipe buffer that accepts either mod's oxygen without destroying its identity. */
public final class OxygenBuffer extends FluidTank {
    public static final int CAPACITY = 8_000;
    private static final TagKey<Fluid> OXYGEN = TagKey.create(Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "oxygen"));
    private final Runnable changed;

    public OxygenBuffer(Runnable changed) {
        super(CAPACITY, OxygenBuffer::accepts);
        this.changed = changed;
    }

    public static boolean accepts(FluidStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(OXYGEN)) return true;
        var id = BuiltInRegistries.FLUID.getKey(stack.getFluid());
        return (id.getNamespace().equals("astronautics") || id.getNamespace().equals("create_submarine"))
                && (id.getPath().equals("oxygen") || id.getPath().equals("oxygen_flowing")
                || id.getPath().equals("flowing_oxygen"));
    }

    @Override public int fill(FluidStack resource, FluidAction action) {
        if (!accepts(resource)) return 0;
        return super.fill(isEmpty() ? resource : getFluid().copyWithAmount(resource.getAmount()), action);
    }

    @Override protected void onContentsChanged() { changed.run(); }

    public void read(HolderLookup.Provider registries, CompoundTag tag) {
        readFromNBT(registries, tag);
        if (!isEmpty() && !accepts(getFluid())) setFluid(FluidStack.EMPTY);
        if (getFluidAmount() > CAPACITY) setFluid(getFluid().copyWithAmount(CAPACITY));
    }

    public void restoreLegacy(int amount) {
        if (amount > 0) setFluid(new FluidStack(AstronauticsFluids.OXYGEN.source.get(),
                Math.min(CAPACITY, amount)));
    }
}
