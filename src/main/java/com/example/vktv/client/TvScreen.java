package com.example.vktv.client;

import com.example.vktv.network.UpdateTvUrlPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class TvScreen extends Screen {
    private final BlockPos pos;
    private String initialUrl;
    private boolean playing;
    private float volume;
    private EditBox urlBox;

    public TvScreen(BlockPos pos, String currentUrl, boolean playing, float volume) {
        super(Component.literal("Настройка телевизора"));
        this.pos = pos;
        this.initialUrl = currentUrl != null ? currentUrl : "";
        this.playing = playing;
        this.volume = volume;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.urlBox = new EditBox(this.font, centerX - 150, centerY - 30, 300, 20, Component.literal("URL видео"));
        this.urlBox.setMaxLength(2048);
        this.urlBox.setValue(this.initialUrl);
        this.addRenderableWidget(this.urlBox);

        this.addRenderableWidget(Button.builder(Component.literal("Запустить"), btn -> {
            PacketDistributor.sendToServer(new UpdateTvUrlPayload(this.pos, this.urlBox.getValue(), true, this.volume));
            this.onClose();
        }).bounds(centerX - 150, centerY + 5, 95, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Стоп"), btn -> {
            PacketDistributor.sendToServer(new UpdateTvUrlPayload(this.pos, this.urlBox.getValue(), false, this.volume));
            this.onClose();
        }).bounds(centerX - 47, centerY + 5, 95, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Звук: " + Math.round(this.volume * 100) + "%"), btn -> {
            this.volume += 0.2f;
            if (this.volume > 1.05f) this.volume = 0.0f;
            btn.setMessage(Component.literal("Звук: " + Math.round(this.volume * 100) + "%"));
            PacketDistributor.sendToServer(new UpdateTvUrlPayload(this.pos, this.urlBox.getValue(), this.playing, this.volume));
        }).bounds(centerX + 55, centerY + 5, 95, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        graphics.drawCenteredString(this.font, this.title, centerX, centerY - 60, 0xFFFFFF);
        graphics.drawCenteredString(this.font, "Вставьте прямую ссылку на видео (.mp4 / .m3u8):", centerX, centerY - 45, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
