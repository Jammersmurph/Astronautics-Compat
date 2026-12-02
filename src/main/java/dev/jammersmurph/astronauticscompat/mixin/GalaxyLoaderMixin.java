package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.space.SpaceDataLoader;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.jammersmurph.astronauticscompat.Compat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import java.util.Comparator;
import java.util.Map;

@Mixin(SpaceDataLoader.class)
public abstract class GalaxyLoaderMixin {
    @ModifyArg(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At(value = "INVOKE", target = "Ljava/util/List;sort(Ljava/util/Comparator;)V"), index = 0)
    private Comparator<?> compat$baseBeforeMerge(Comparator<?> original) {
        return Comparator.comparingInt((GalaxyPatchAccessor patch) -> patch.compat$priority())
                .thenComparing(patch -> patch.compat$mode().equals("merge"))
                .thenComparing(patch -> patch.compat$path().toString());
    }

    @WrapMethod(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V")
    private void compat$keepCatalog(Map<ResourceLocation, JsonElement> files, ResourceManager manager,
                                    ProfilerFiller profiler, Operation<Void> original) {
        try { original.call(files, manager, profiler); }
        catch (RuntimeException failure) {
            Compat.LOGGER.error("Galaxy patch failed; retaining the previous catalog", failure);
        }
    }
}
