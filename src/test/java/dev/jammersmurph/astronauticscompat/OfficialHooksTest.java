package dev.jammersmurph.astronauticscompat;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

/** Inspects the actual pinned official dependency without loading its game classes. */
class OfficialHooksTest {
    private ClassNode read(String name) throws IOException {
        try (var stream = getClass().getClassLoader().getResourceAsStream(name + ".class")) {
            assertNotNull(stream, name);
            var node = new ClassNode();
            new ClassReader(stream).accept(node, 0);
            return node;
        }
    }

    @Test void officialChunkPredicateIsPresent() throws IOException {
        var node = read("com/encdata/astronautics/mixin/SpaceVirtualServerChunkMixin");
        assertTrue(node.methods.stream().anyMatch(m -> m.name.equals("astronautics$isVirtualSpace")
                && m.desc.equals("(II)Z")));
    }

    @Test void oxygenAndHandleHooksArePresent() throws IOException {
        var compressor = read("com/encdata/astronautics/content/blocks/oxygen_compressor/OxygenCompressorBlockEntity");
        for (String method : new String[]{"serverTick", "read", "write", "progress", "insertEmptyTank", "canPlaceItem"})
            assertTrue(compressor.methods.stream().anyMatch(m -> m.name.equals(method)), method);
        var distributor = read("com/encdata/astronautics/content/blocks/atmospheric_control/AtmosphericControlUnitBlockEntity");
        for (String method : new String[]{"getOxygenHandler", "drainOxygen", "read", "write", "serverTick", "setItem"})
            assertTrue(distributor.methods.stream().anyMatch(m -> m.name.equals(method)), method);
        var grab = read("com/encdata/astronautics/client/ZeroGGrab");
        assertTrue(grab.methods.stream().anyMatch(m -> m.name.equals("tryGrab")
                && m.desc.equals("(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/phys/BlockHitResult;)Z")));
    }
}
