package com.maordobo.crowstar5minetale;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

final class UnifiedContent {
    private static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(CrowStar5Minetale.MODID);
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(CrowStar5Minetale.MODID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CrowStar5Minetale.MODID);

    private static final List<DeferredBlock<Block>> BLOCK_ITEMS = new ArrayList<>();
    private static final List<DeferredItem<Item>> ITEMS_ONLY = new ArrayList<>();

    static {
        try (InputStream input = UnifiedContent.class.getResourceAsStream(
                "/assets/minetale/content-registry.json")) {
            if (input == null) {
                throw new IllegalStateException("Missing Minetale content registry");
            }
            JsonObject registry = JsonParser.parseReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
            registerBlocks(registry.getAsJsonArray("blocks"));
            registerItems(registry.getAsJsonArray("items"));
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private UnifiedContent() {
    }

    private static void registerBlocks(JsonArray names) {
        for (int index = 0; index < names.size(); index++) {
            String name = names.get(index).getAsString();
            DeferredBlock<Block> block = BLOCKS.registerSimpleBlock(
                    name, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5f, 6.0f));
            BLOCK_ITEMS.add(block);
            ITEMS.registerSimpleBlockItem(name, block);
        }
    }

    private static void registerItems(JsonArray names) {
        for (int index = 0; index < names.size(); index++) {
            String name = names.get(index).getAsString();
            ITEMS_ONLY.add(ITEMS.registerSimpleItem(name, new Item.Properties()));
        }
    }

    static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
        CREATIVE_TABS.register(eventBus);

        CREATIVE_TABS.register("minetale", () -> CreativeModeTab.builder()
                .title(Component.literal("CrowStar5 - Minetale"))
                .icon(() -> ITEMS_ONLY.isEmpty()
                        ? BLOCK_ITEMS.get(0).get().asItem().getDefaultInstance()
                        : ITEMS_ONLY.get(0).get().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    for (DeferredBlock<Block> block : BLOCK_ITEMS) {
                        output.accept(block.get().asItem());
                    }
                    for (DeferredItem<Item> item : ITEMS_ONLY) {
                        output.accept(item.get());
                    }
                })
                .build());
    }
}
