package com.example.vktv.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.URI;

public class WatermediaBridge {
    private static final Logger LOGGER = LoggerFactory.getLogger("VkTvWatermedia");
    private static boolean checked = false;
    private static boolean available = false;
    private static Class<?> playerClass;

    private static void init() {
        if (checked) return;
        checked = true;
        try {
            playerClass = Class.forName("me.srrapero720.watermedia.api.player.SyncVideoPlayer");
            available = true;
            LOGGER.info("WATERMeDIA обнаружена, видеоплеер активирован.");
        } catch (ClassNotFoundException e) {
            available = false;
            LOGGER.warn("Мод WATERMeDIA не установлен! Видео не будет воспроизводиться.");
        }
    }

    public static boolean isAvailable() {
        init();
        return available;
    }

    public static Object createAndStart(String url, float volume) {
        if (!isAvailable()) return null;
        try {
            Constructor<?> ctor = playerClass.getConstructor(java.util.concurrent.Executor.class);
            Object player = ctor.newInstance(Minecraft.getInstance());
            Method startMethod = playerClass.getMethod("start", URI.class);
            startMethod.invoke(player, URI.create(url));
            Method setVolume = playerClass.getMethod("setVolume", int.class);
            setVolume.invoke(player, (int) (volume * 100));
            return player;
        } catch (Exception e) {
            LOGGER.error("Ошибка запуска видео: {}", e.getMessage());
            return null;
        }
    }

    public static void updateVolume(Object player, float volume, BlockPos pos) {
        if (player == null || !isAvailable()) return;
        try {
            Minecraft mc = Minecraft.getInstance();
            float finalVol = volume;
            if (mc.player != null) {
                double dist = Math.sqrt(mc.player.distanceToSqr(pos.getCenter()));
                double attenuation = Math.max(0.0, 1.0 - (dist / 24.0));
                finalVol = (float) (volume * attenuation);
            }
            Method setVolume = playerClass.getMethod("setVolume", int.class);
            setVolume.invoke(player, (int) (finalVol * 100));
        } catch (Exception ignored) {
        }
    }

    public static int getGlTexture(Object player) {
        if (player == null || !isAvailable()) return -1;
        try {
            Method prepareTexture = playerClass.getMethod("preRender");
            prepareTexture.invoke(player);
            Method textureMethod = playerClass.getMethod("texture");
            Object texId = textureMethod.invoke(player);
            return texId instanceof Integer id ? id : -1;
        } catch (Exception e) {
            return -1;
        }
    }

    public static void release(Object player) {
        if (player == null || !isAvailable()) return;
        try {
            Method releaseMethod = playerClass.getMethod("release");
            releaseMethod.invoke(player);
        } catch (Exception ignored) {
        }
    }
}
