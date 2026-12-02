package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.content.blocks.atmospheric_control.AtmosphericControlUnitBlock;
import com.encdata.astronautics.content.blocks.oxygen_compressor.OxygenCompressorBlock;
import com.encdata.astronautics.content.blocks.center_of_mass_core.CenterOfMassCoreBlock;
import com.encdata.astronautics.content.blocks.ship_computer.ShipComputerBlock;
import com.encdata.astronautics.content.blocks.thruster.DirectionalThrusterBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import dev.jammersmurph.astronauticscompat.WrenchPickup;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({AtmosphericControlUnitBlock.class, OxygenCompressorBlock.class,
        CenterOfMassCoreBlock.class, ShipComputerBlock.class, DirectionalThrusterBlock.class})
public abstract class MachineBlockMixin implements IWrenchable {
    @Override public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return WrenchPickup.pickup(state, context);
    }
}
