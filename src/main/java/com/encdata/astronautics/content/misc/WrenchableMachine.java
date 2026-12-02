package com.encdata.astronautics.content.misc;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.AllItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

public interface WrenchableMachine extends IWrenchable {
    TagKey<Item> WRENCHES = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("c", "tools/wrench"));

    static boolean isWrench(ItemStack stack) {
        return AllItems.WRENCH.isIn(stack) || stack.is(WRENCHES);
    }

    @Override
    default InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return MachineWrenchPickup.pickUp(state, context);
    }
}
