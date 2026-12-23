package com.example.vktv.client;

import com.example.vktv.block.TvBlock;
import com.example.vktv.block.TvBlockEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class TvBlockEntityRenderer implements BlockEntityRenderer<TvBlockEntity> {

    private static final ResourceLocation FALLBACK_SCREEN =
            ResourceLocation.withDefaultNamespace("textures/block/black_concrete.png");

    public TvBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TvBlockEntity tv, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        Direction facing = tv.getBlockState().getValue(TvBlock.FACING);
        poseStack.translate(0.5, 0.0, 0.5);
        float angle = switch (facing) {
            case SOUTH -> 180f;
            case WEST -> 90f;
            case EAST -> -90f;
            default -> 0f;
        };
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));

        int glTex = tv.isPlaying() ? WatermediaBridge.getGlTexture(tv.clientMediaPlayer) : -1;

        Matrix4f matrix = poseStack.last().pose();
        float x1 = -0.92f;
        float x2 = 0.92f;
        float y1 = 0.12f;
        float y2 = 1.05f;
        float z = 0.245f;

        if (glTex > 0) {
            RenderSystem.setShaderTexture(0, glTex);
        }

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entitySolid(FALLBACK_SCREEN));
        int light = 0xF000F0;

        consumer.addVertex(matrix, x1, y1, z).setColor(255, 255, 255, 255).setUv(0f, 1f).setOverlay(packedOverlay).setLight(light).setNormal(0f, 0f, -1f);
        consumer.addVertex(matrix, x2, y1, z).setColor(255, 255, 255, 255).setUv(1f, 1f).setOverlay(packedOverlay).setLight(light).setNormal(0f, 0f, -1f);
        consumer.addVertex(matrix, x2, y2, z).setColor(255, 255, 255, 255).setUv(1f, 0f).setOverlay(packedOverlay).setLight(light).setNormal(0f, 0f, -1f);
        consumer.addVertex(matrix, x1, y2, z).setColor(255, 255, 255, 255).setUv(0f, 0f).setOverlay(packedOverlay).setLight(light).setNormal(0f, 0f, -1f);

        poseStack.popPose();
    }
}
