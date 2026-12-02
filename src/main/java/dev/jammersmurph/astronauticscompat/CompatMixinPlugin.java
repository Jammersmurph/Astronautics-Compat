package dev.jammersmurph.astronauticscompat;

import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import java.util.List;
import java.util.Set;

public final class CompatMixinPlugin implements IMixinConfigPlugin {
    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return List.of(); }
    @Override public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        if (mixin.endsWith(".FxntJetpackSpaceMixin"))
            return FMLLoader.getLoadingModList().getModFileById("fxntstorage") != null;
        if (mixin.endsWith(".PropulsionSpaceForceMixin"))
            return FMLLoader.getLoadingModList().getModFileById("createpropulsion") != null;
        return true;
    }

    @Override public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) {
        if (!mixin.endsWith(".SpaceChunkMixin")) return;
        // A mixin class is not a runtime target. Patch the predicate after the
        // higher-priority official mixin has merged it into ServerChunkCache.
        var method = node.methods.stream().filter(m -> m.name.contains("astronautics$isVirtualSpace")
                && m.desc.equals("(II)Z")).findFirst().orElseThrow(
                () -> new IllegalStateException("Unsupported Astronautics virtual-chunk hook"));
        var level = node.fields.stream().filter(f -> f.desc.equals("Lnet/minecraft/server/level/ServerLevel;"))
                .findFirst().orElseThrow();
        method.instructions.clear();
        method.tryCatchBlocks.clear();
        if (method.localVariables != null) method.localVariables.clear();
        method.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        method.instructions.add(new FieldInsnNode(Opcodes.GETFIELD, node.name, level.name, level.desc));
        method.instructions.add(new VarInsnNode(Opcodes.ILOAD, 1));
        method.instructions.add(new VarInsnNode(Opcodes.ILOAD, 2));
        method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "dev/jammersmurph/astronauticscompat/SpaceChunks", "isVirtual",
                "(Lnet/minecraft/server/level/ServerLevel;II)Z", false));
        method.instructions.add(new InsnNode(Opcodes.IRETURN));
        method.maxStack = 3;
        method.maxLocals = 3;
    }
}
