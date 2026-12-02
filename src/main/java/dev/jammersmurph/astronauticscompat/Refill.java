package dev.jammersmurph.astronauticscompat;

import com.encdata.astronautics.content.misc.OxygenStorage;
import com.encdata.astronautics.registry.AstronauticsItems;
import net.minecraft.world.item.ItemStack;

public final class Refill {
    private Refill() {}

    public static int capacity(ItemStack item) {
        if (item.is(AstronauticsItems.EMPTY_OXYGEN_TANK.get())
                || item.is(AstronauticsItems.OXYGEN_TANK.get())) return OxygenStorage.TANK_CAPACITY;
        if (item.is(AstronauticsItems.SPACE_SUIT_CHESTPLATE.get())) return OxygenStorage.SUIT_CAPACITY;
        return 0;
    }

    public static boolean accepts(ItemStack item) {
        return capacity(item) > OxygenStorage.get(item);
    }

    public static int amount(int stored, int capacity, int available) {
        return Math.max(0, Math.min(10, Math.min(capacity - stored, available)));
    }
}
