package dev.jammersmurph.astronauticscompat;

import com.encdata.astronautics.space.SpaceConstants;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import net.minecraft.server.level.ServerLevel;

public final class SpaceChunks {
    private SpaceChunks() {}
    public static boolean isVirtual(ServerLevel level, int x, int z) {
        if (!SpaceConstants.isSpace(level)) return false;
        var plots = SubLevelContainer.getContainer(level);
        return plots == null || !plots.inBounds(x, z);
    }
}
