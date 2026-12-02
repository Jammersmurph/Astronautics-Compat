package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.advancement.AstronauticsAdvancementService;
import com.encdata.astronautics.content.blocks.atmospheric_control.AtmosphericControlUnitBlockEntity;
import com.encdata.astronautics.registry.AstronauticsItems;
import dev.jammersmurph.astronauticscompat.OxygenMachine;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AstronauticsAdvancementService.class)
public abstract class AdvancementMixin {
    @Redirect(method = "hasPoweredOxygenOutpost", at = @At(value = "INVOKE",
            target = "Lcom/encdata/astronautics/content/blocks/atmospheric_control/AtmosphericControlUnitBlockEntity;oxygenTank()Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack compat$fluidOutpost(AtmosphericControlUnitBlockEntity unit) {
        return ((OxygenMachine) (Object) unit).compat$oxygen().isEmpty()
                ? ItemStack.EMPTY : new ItemStack(AstronauticsItems.OXYGEN_TANK.get());
    }
}
