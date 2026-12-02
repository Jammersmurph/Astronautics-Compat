package com.encdata.astronautics.content.misc;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.List;

/** Preserve contents/configuration, but never stale kinetic networks or ship ownership. */
public final class MachineWrenchPickup {
    private static final List<String> PORTABLE_KEYS = List.of(
            "Fuel", "FuelRemainder", "OxygenFluid", "Tank", "LegacyTankReturn",
            "Mode", "TargetBody", "TargetAltitude");
    private static final ThreadLocal<BlockEntity> PICKING_UP = new ThreadLocal<>();

    private MachineWrenchPickup() {}

    public static CompoundTag portableData(CompoundTag saved) {
        CompoundTag portable = new CompoundTag();
        for (String key : PORTABLE_KEYS) {
            if (saved.contains(key)) portable.put(key, saved.get(key).copy());
        }
        return portable;
    }

    public static boolean isPickingUp(BlockEntity entity) {
        return entity != null && PICKING_UP.get() == entity;
    }

    public static InteractionResult pickUp(BlockState state, UseOnContext context) {
        var player = context.getPlayer();
        var pos = context.getClickedPos();
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (player == null || !player.mayBuild() || !level.mayInteract(player, pos)) return InteractionResult.FAIL;
        // Match Create's break event so claims/protection mods can veto pickup.
        if (NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled()) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity entity = level.getBlockEntity(pos);
        ItemStack stack = new ItemStack(state.getBlock());
        if (entity != null) {
            CompoundTag data = portableData(entity.saveWithoutMetadata(level.registryAccess()));
            if (!data.isEmpty()) BlockItem.setBlockEntityData(stack, entity.getType(), data);
        }

        BlockEntity previous = PICKING_UP.get();
        PICKING_UP.set(entity);
        boolean removed;
        try {
            removed = level.destroyBlock(pos, false);
        } finally {
            if (previous == null) PICKING_UP.remove();
            else PICKING_UP.set(previous);
        }
        if (!removed) return InteractionResult.FAIL;
        player.getInventory().placeItemBackInInventory(stack);
        IWrenchable.playRemoveSound(level, pos);
        return InteractionResult.SUCCESS;
    }
}
