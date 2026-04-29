package com.radiomod;

import com.radiomod.block.RadioBlock;
import com.radiomod.block.RadioBlockEntity;
import com.radiomod.command.RadioCommand;
import com.radiomod.network.RadioNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class RadioMod implements ModInitializer {

    public static final String MOD_ID = "radiomod";

    // Crear la clave del bloque primero
    public static final ResourceKey<Block> RADIO_BLOCK_KEY = ResourceKey.create(
        Registries.BLOCK, 
        Identifier.fromNamespaceAndPath(MOD_ID, "radio_block")
    );

    // Crear el bloque con su ID configurado
    public static final Block RADIO_BLOCK = new RadioBlock(
        BlockBehaviour.Properties.of()
            .strength(2.0f)
            .noOcclusion()  // Permite ver a través de las partes vacías
            .setId(RADIO_BLOCK_KEY)
    );

    // Registrar el BlockEntity usando Fabric API
    public static final BlockEntityType<RadioBlockEntity> RADIO_BLOCK_ENTITY = 
        net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder
            .create(RadioBlockEntity::new, RADIO_BLOCK)
            .build();

    public static Item RADIO_BLOCK_ITEM;

    @Override
    public void onInitialize() {
        // Crear la clave del item
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, 
            Identifier.fromNamespaceAndPath(MOD_ID, "radio_block"));

        // Registrar el bloque
        Registry.register(BuiltInRegistries.BLOCK, RADIO_BLOCK_KEY, RADIO_BLOCK);

        // Registrar el item del bloque
        RADIO_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM, itemKey, 
            new BlockItem(RADIO_BLOCK, new Item.Properties().setId(itemKey)));

        // Registrar el BlockEntity
        Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "radio_block_entity"),
            RADIO_BLOCK_ENTITY
        );

        // Registrar la pestaña creativa personalizada
        RadioModCreativeTab.initialize();

        // Registrar comandos
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            RadioCommand.register(dispatcher);
        });
        
        // Registrar networking para multiplayer
        RadioNetworking.registerPackets();

        System.out.println("RadioCraft iniciado 🚀 v1.0.1");
        System.out.println("Craftea una radio con: Hierro + Redstone + Note Block + Jukebox");
        System.out.println("Solo se permiten URLs de Discord CDN por seguridad");
    }
}
