package com.example.vktv;

import com.example.vktv.block.TvBlock;
import com.example.vktv.block.TvBlockEntity;
import com.example.vktv.client.TvBlockEntityRenderer;
import com.example.vktv.client.TvScreen;
import com.example.vktv.network.UpdateTvUrlPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(VkTvMod.MODID)
public class VkTvMod {
    public static final String MODID = "vktv";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredBlock<Block> TV_BLOCK = BLOCKS.register("tv_block",
            () -> new TvBlock(BlockBehaviour.Properties.of()
                    .strength(2.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    public static final DeferredItem<BlockItem> TV_ITEM = ITEMS.register("tv_block",
            () -> new BlockItem(TV_BLOCK.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TvBlockEntity>> TV_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("tv_block_entity",
                    () -> BlockEntityType.Builder.of(TvBlockEntity::new, TV_BLOCK.get()).build(null));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> VKTV_TAB = CREATIVE_TABS.register("vktv_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.vktv"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> TV_ITEM.get().getDefaultInstance())
                    .displayItems((parameters, output) -> output.accept(TV_ITEM.get()))
                    .build());

    public VkTvMod(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        modEventBus.addListener(this::registerPayloads);
    }

    private void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                UpdateTvUrlPayload.TYPE,
                UpdateTvUrlPayload.STREAM_CODEC,
                UpdateTvUrlPayload::handleServer
        );
    }

    public static void openTvScreenClient(BlockPos pos, String currentUrl, boolean playing, float volume) {
        Minecraft.getInstance().setScreen(new TvScreen(pos, currentUrl, playing, volume));
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(TV_BLOCK_ENTITY.get(), TvBlockEntityRenderer::new);
        }
    }
}
