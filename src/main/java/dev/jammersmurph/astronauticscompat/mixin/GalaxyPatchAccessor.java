package dev.jammersmurph.astronauticscompat.mixin;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "com.encdata.astronautics.space.SpaceDataLoader$Patch")
public interface GalaxyPatchAccessor {
    @Accessor("priority") int compat$priority();
    @Accessor("mode") String compat$mode();
    @Accessor("path") ResourceLocation compat$path();
}
