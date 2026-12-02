package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.client.ZeroGGrab;
import dev.simulated_team.simulated.content.blocks.handle.HandleBlock;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ZeroGGrab.class)
public abstract class HandleOnlyMixin {
    @Inject(method = "tryGrab", at = @At("HEAD"), cancellable = true)
    private static void compat$onlyHandles(LocalPlayer player, BlockHitResult hit,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (!(player.level().getBlockState(hit.getBlockPos()).getBlock() instanceof HandleBlock))
            cir.setReturnValue(false);
    }
}
