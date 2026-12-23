package com.example.vktv.network;

import com.example.vktv.VkTvMod;
import com.example.vktv.block.TvBlockEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateTvUrlPayload(BlockPos pos, String url, boolean playing, float volume) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<UpdateTvUrlPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(VkTvMod.MODID, "update_tv"));

    public static final StreamCodec<ByteBuf, UpdateTvUrlPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, UpdateTvUrlPayload::pos,
            ByteBufCodecs.STRING_UTF8, UpdateTvUrlPayload::url,
            ByteBufCodecs.BOOL, UpdateTvUrlPayload::playing,
            ByteBufCodecs.FLOAT, UpdateTvUrlPayload::volume,
            UpdateTvUrlPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleServer(final UpdateTvUrlPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                if (player.level().isLoaded(payload.pos()) && player.distanceToSqr(payload.pos().getCenter()) <= 64.0) {
                    if (player.level().getBlockEntity(payload.pos()) instanceof TvBlockEntity tv) {
                        tv.setVideoData(payload.url(), payload.playing(), payload.volume());
                    }
                }
            }
        });
    }
}
