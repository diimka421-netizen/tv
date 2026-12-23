package com.example.vktv.block;

import com.example.vktv.VkTvMod;
import com.example.vktv.client.WatermediaBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TvBlockEntity extends BlockEntity {
    private String url = "";
    private boolean playing = false;
    private float volume = 0.8f;

    public Object clientMediaPlayer = null;
    private String loadedUrl = "";

    public TvBlockEntity(BlockPos pos, BlockState state) {
        super(VkTvMod.TV_BLOCK_ENTITY.get(), pos, state);
    }

    public String getUrl() {
        return url;
    }

    public boolean isPlaying() {
        return playing;
    }

    public float getVolume() {
        return volume;
    }

    public void setVideoData(String url, boolean playing, float volume) {
        this.url = url != null ? url.trim() : "";
        this.playing = playing;
        this.volume = Math.max(0.0f, Math.min(1.0f, volume));
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TvBlockEntity tv) {
        if (!tv.playing || tv.url.isEmpty()) {
            if (tv.clientMediaPlayer != null) {
                WatermediaBridge.release(tv.clientMediaPlayer);
                tv.clientMediaPlayer = null;
                tv.loadedUrl = "";
            }
            return;
        }

        if (tv.clientMediaPlayer == null || !tv.url.equals(tv.loadedUrl)) {
            if (tv.clientMediaPlayer != null) {
                WatermediaBridge.release(tv.clientMediaPlayer);
            }
            tv.clientMediaPlayer = WatermediaBridge.createAndStart(tv.url, tv.volume);
            tv.loadedUrl = tv.url;
        } else {
            WatermediaBridge.updateVolume(tv.clientMediaPlayer, tv.volume, pos);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && level.isClientSide && clientMediaPlayer != null) {
            WatermediaBridge.release(clientMediaPlayer);
            clientMediaPlayer = null;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("VideoUrl", this.url);
        tag.putBoolean("Playing", this.playing);
        tag.putFloat("Volume", this.volume);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.url = tag.getString("VideoUrl");
        this.playing = tag.getBoolean("Playing");
        this.volume = tag.contains("Volume") ? tag.getFloat("Volume") : 0.8f;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
