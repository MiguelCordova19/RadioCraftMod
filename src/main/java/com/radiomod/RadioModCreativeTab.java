package com.radiomod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class RadioModCreativeTab {
    
    public static final ResourceKey<CreativeModeTab> RADIO_TAB_KEY = ResourceKey.create(
        BuiltInRegistries.CREATIVE_MODE_TAB.key(), 
        Identifier.fromNamespaceAndPath(RadioMod.MOD_ID, "radio_tab")
    );

    public static final CreativeModeTab RADIO_TAB = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
        .icon(() -> new ItemStack(RadioMod.RADIO_BLOCK_ITEM))
        .title(Component.translatable("itemGroup.radiomod.radio_tab"))
        .displayItems((params, output) -> {
            // Agregar la radio
            output.accept(RadioMod.RADIO_BLOCK_ITEM);
            
            // Aquí puedes agregar más items en el futuro
            // output.accept(RadioMod.OTRO_ITEM);
        })
        .build();

    public static void initialize() {
        // Registrar la pestaña creativa
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, RADIO_TAB_KEY, RADIO_TAB);
    }
}
