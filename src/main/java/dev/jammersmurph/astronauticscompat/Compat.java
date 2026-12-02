package dev.jammersmurph.astronauticscompat;

import com.encdata.astronautics.registry.AstronauticsBlockEntities;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(Compat.ID)
public final class Compat {
    public static final String ID = "astronautics_compat";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    public static final DeferredHolder<MenuType<?>, MenuType<OxygenMenu>> COMPRESSOR =
            MENUS.register("compressor", () -> IMenuTypeExtension.create(
                    (id, inventory, data) -> new OxygenMenu(id, inventory, data.readBlockPos(), true)));
    public static final DeferredHolder<MenuType<?>, MenuType<OxygenMenu>> DISTRIBUTOR =
            MENUS.register("distributor", () -> IMenuTypeExtension.create(
                    (id, inventory, data) -> new OxygenMenu(id, inventory, data.readBlockPos(), false)));

    public Compat(IEventBus bus) {
        MENUS.register(bus);
        bus.addListener(Compat::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        // Distributor already has an official provider; its method is patched instead.
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                AstronauticsBlockEntities.OXYGEN_COMPRESSOR.get(),
                (be, side) -> ((OxygenMachine) (Object) be).compat$oxygen());
    }
}
