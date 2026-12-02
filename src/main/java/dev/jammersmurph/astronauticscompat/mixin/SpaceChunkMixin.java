package dev.jammersmurph.astronauticscompat.mixin;

import net.minecraft.server.level.ServerChunkCache;
import org.spongepowered.asm.mixin.Mixin;

/** Marker for the post-apply patch to Astronautics' already merged virtual-chunk predicate. */
@Mixin(value = ServerChunkCache.class, priority = 900)
public abstract class SpaceChunkMixin {}
