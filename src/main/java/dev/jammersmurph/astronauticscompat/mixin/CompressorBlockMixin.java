package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.content.blocks.oxygen_compressor.OxygenCompressorBlock;
import dev.jammersmurph.astronauticscompat.OxygenMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OxygenCompressorBlock.class)
public abstract class CompressorBlockMixin {
    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void compat$menu(BlockState state, Level level, BlockPos pos, Player player,
                             BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        OxygenMenu.open(player, pos, true);
        cir.setReturnValue(InteractionResult.sidedSuccess(level.isClientSide));
    }
}
