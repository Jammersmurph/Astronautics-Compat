package dev.jammersmurph.astronauticscompat;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;

class ChunkPatchTest {
    @Test void patchesOnlyOfficialPredicate() {
        var node = new ClassNode();
        node.name = "net/minecraft/server/level/ServerChunkCache";
        node.fields.add(new FieldNode(0, "level", "Lnet/minecraft/server/level/ServerLevel;", null, null));
        var predicate = new MethodNode(Opcodes.ACC_PRIVATE, "astronautics$isVirtualSpace", "(II)Z", null, null);
        predicate.instructions.add(new InsnNode(Opcodes.ICONST_1));
        predicate.instructions.add(new InsnNode(Opcodes.IRETURN));
        node.methods.add(predicate);
        var unrelated = new MethodNode(0, "other", "()V", null, null);
        unrelated.instructions.add(new InsnNode(Opcodes.RETURN));
        node.methods.add(unrelated);
        new CompatMixinPlugin().postApply(node.name, node, "test.SpaceChunkMixin", null);
        assertEquals(6, predicate.instructions.size());
        var call = (MethodInsnNode) predicate.instructions.get(4);
        assertEquals("dev/jammersmurph/astronauticscompat/SpaceChunks", call.owner);
        assertEquals("isVirtual", call.name);
        assertEquals("(Lnet/minecraft/server/level/ServerLevel;II)Z", call.desc);
        assertEquals(1, unrelated.instructions.size());
    }

    @Test void unsupportedUpstreamFailsLoudly() {
        assertThrows(IllegalStateException.class, () -> new CompatMixinPlugin()
                .postApply("test", new ClassNode(), "test.SpaceChunkMixin", null));
    }
}
