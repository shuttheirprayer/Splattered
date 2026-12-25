package com.misanthropy.splattered;

import com.misanthropy.splattered.item.WetRagItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;

public final class SplatteredItems {

    public static final Item WET_RAG = new WetRagItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath(Splattered.MOD_ID, "wet_rag"))).durability(256));

    private SplatteredItems() {
    }

    public static void register() {
        net.minecraft.core.Registry.register(BuiltInRegistries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath(Splattered.MOD_ID, "wet_rag"), WET_RAG);
        net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> entries.accept(WET_RAG));
    }
}
