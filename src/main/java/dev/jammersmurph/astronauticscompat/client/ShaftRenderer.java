package dev.jammersmurph.astronauticscompat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

public final class ShaftRenderer<T extends KineticBlockEntity> extends SafeBlockEntityRenderer<T> {
    public ShaftRenderer(BlockEntityRendererProvider.Context context) {}
    @Override protected void renderSafe(T machine, float partialTick, PoseStack pose,
                                         MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        try {
            pose.translate(0, -2.0 / 16, 0);
            var shaft = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF,
                    machine.getBlockState(), Direction.DOWN);
            KineticBlockEntityRenderer.renderRotatingBuffer(machine, shaft, pose,
                    buffers.getBuffer(RenderType.solid()), light);
        } finally { pose.popPose(); }
    }
}
