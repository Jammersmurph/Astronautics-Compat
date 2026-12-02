package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.content.items.OxygenTankItem;
import com.encdata.astronautics.registry.AstronauticsItems;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(OxygenTankItem.class)
public abstract class OxygenTankItemMixin {
    @ModifyExpressionValue(method = "use", at = @At(value = "NEW", target = "net/minecraft/world/item/ItemStack"))
    private ItemStack compat$preserveComponents(ItemStack original, Level level, Player player, InteractionHand hand) {
        return player.getItemInHand(hand).transmuteCopy(AstronauticsItems.EMPTY_OXYGEN_TANK.get(), 1);
    }
}
