package dev.jammersmurph.astronauticscompat;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import java.util.List;

public final class WrenchPickup {
    public static final ThreadLocal<BlockEntity> ACTIVE = new ThreadLocal<>();
    private static final List<String> PORTABLE = List.of("Fuel", "FuelRemainder", "OxygenFluid",
            "Tank", "LegacyTankReturn", "OxygenTank", "Mode", "TargetBody", "TargetAltitude");
    private static final TagKey<Item> WRENCHES = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("c", "tools/wrench"));
    private WrenchPickup() {}

    public static boolean isWrench(ItemStack stack) { return AllItems.WRENCH.isIn(stack) || stack.is(WRENCHES); }

    public static CompoundTag portable(CompoundTag saved) {
        CompoundTag result = new CompoundTag();
        for (String key : PORTABLE) if (saved.contains(key)) result.put(key, saved.get(key).copy());
        return result;
    }

    public static InteractionResult pickup(BlockState state, UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        var player = context.getPlayer();
        var pos = context.getClickedPos();
        if (player == null || !player.mayBuild() || !level.mayInteract(player, pos)) return InteractionResult.FAIL;
        if (NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled())
            return InteractionResult.SUCCESS;
        BlockEntity be = level.getBlockEntity(pos);
        ItemStack item = new ItemStack(state.getBlock());
        if (be != null) {
            var data = portable(be.saveWithoutMetadata(level.registryAccess()));
            if (!data.isEmpty()) BlockItem.setBlockEntityData(item, be.getType(), data);
        }
        var previous = ACTIVE.get();
        ACTIVE.set(be);
        boolean removed;
        try { removed = level.destroyBlock(pos, false); }
        finally {
            if (previous == null) ACTIVE.remove();
            else ACTIVE.set(previous);
        }
        if (!removed) return InteractionResult.FAIL;
        player.getInventory().placeItemBackInInventory(item);
        IWrenchable.playRemoveSound(level, pos);
        return InteractionResult.SUCCESS;
    }
}
