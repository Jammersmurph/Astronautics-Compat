package dev.jammersmurph.astronauticscompat;

import com.encdata.astronautics.content.blocks.oxygen_compressor.OxygenCompressorBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.fluids.FluidUtil;

@EventBusSubscriber(modid = Compat.ID)
public final class MachineInteractions {
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void use(PlayerInteractEvent.RightClickBlock event) {
        var level = event.getLevel();
        var state = level.getBlockState(event.getPos());
        if (!BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals("astronautics")) return;
        if (WrenchPickup.isWrench(event.getItemStack()) && state.getBlock() instanceof IWrenchable wrenchable) {
            var context = new UseOnContext(event.getEntity(), event.getHand(), event.getHitVec());
            var result = event.getEntity().isShiftKeyDown() ? wrenchable.onSneakWrenched(state, context)
                    : wrenchable.onWrenched(state, context);
            event.setCanceled(true);
            event.setCancellationResult(result);
        } else if (state.getBlock() instanceof OxygenCompressorBlock
                && FluidUtil.interactWithFluidHandler(event.getEntity(), event.getHand(), level,
                        event.getPos(), event.getFace())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        }
    }
}
