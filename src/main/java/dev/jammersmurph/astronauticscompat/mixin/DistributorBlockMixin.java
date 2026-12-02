package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.content.blocks.atmospheric_control.AtmosphericControlUnitBlock;
import dev.jammersmurph.astronauticscompat.OxygenMenu;
import dev.jammersmurph.astronauticscompat.OxygenMachine;
import dev.jammersmurph.astronauticscompat.WrenchPickup;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AtmosphericControlUnitBlock.class)
public abstract class DistributorBlockMixin {
    @Inject(method = "onRemove", at = @At("HEAD"))
    private void compat$refundBeforeBreak(BlockState state, Level level, BlockPos pos,
                                          BlockState next, boolean moving, CallbackInfo ci) {
        if (!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof OxygenMachine machine
                && WrenchPickup.ACTIVE.get() != level.getBlockEntity(pos)) machine.compat$dropLegacy();
    }
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void compat$fluid(ItemStack item, BlockState state, Level level, BlockPos pos,
                              Player player, InteractionHand hand, BlockHitResult hit,
                              CallbackInfoReturnable<ItemInteractionResult> cir) {
        if (WrenchPickup.isWrench(item)) cir.setReturnValue(ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION);
        else cir.setReturnValue(FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection())
                ? ItemInteractionResult.sidedSuccess(level.isClientSide)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
    }

    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void compat$menu(BlockState state, Level level, BlockPos pos, Player player,
                             BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        OxygenMenu.open(player, pos, false);
        cir.setReturnValue(InteractionResult.sidedSuccess(level.isClientSide));
    }
}
