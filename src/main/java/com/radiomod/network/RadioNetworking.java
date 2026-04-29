package com.radiomod.network;

import com.radiomod.RadioMod;
import com.radiomod.block.RadioBlockEntity;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public class RadioNetworking {
    // IDs de los packets
    public static final Identifier PLAY_RADIO_PACKET = Identifier.fromNamespaceAndPath(RadioMod.MOD_ID, "play_radio");
    public static final Identifier STOP_RADIO_PACKET = Identifier.fromNamespaceAndPath(RadioMod.MOD_ID, "stop_radio");
    
    public static void registerPackets() {
        // Registrar payloads para Cliente -> Servidor (serverboundPlay)
        PayloadTypeRegistry.serverboundPlay().register(PlayRadioPayload.TYPE, PlayRadioPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(StopRadioPayload.TYPE, StopRadioPayload.CODEC);
        
        // Registrar payloads para Servidor -> Cliente (clientboundPlay)
        PayloadTypeRegistry.clientboundPlay().register(PlayRadioPayload.TYPE, PlayRadioPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(StopRadioPayload.TYPE, StopRadioPayload.CODEC);
        
        // Manejar packet de reproducir radio (Cliente -> Servidor)
        ServerPlayNetworking.registerGlobalReceiver(PlayRadioPayload.TYPE, (payload, context) -> {
            ServerLevel level = (ServerLevel) context.player().level();
            MinecraftServer server = level.getServer();
            
            server.execute(() -> {
                if (context.player().level().getBlockEntity(payload.pos()) instanceof RadioBlockEntity radioEntity) {
                    radioEntity.setAudioUrl(payload.url());
                    radioEntity.setPlaying(true);
                    
                    // Sincronizar con todos los clientes cercanos
                    server.getPlayerList().getPlayers().forEach(player -> {
                        if (player.level() == context.player().level()) {
                            double distance = player.distanceToSqr(
                                payload.pos().getX(), 
                                payload.pos().getY(), 
                                payload.pos().getZ()
                            );
                            // Enviar a jugadores dentro de 64 bloques
                            if (distance < 64 * 64) {
                                ServerPlayNetworking.send(player, payload);
                            }
                        }
                    });
                }
            });
        });
        
        // Manejar packet de detener radio (Cliente -> Servidor)
        ServerPlayNetworking.registerGlobalReceiver(StopRadioPayload.TYPE, (payload, context) -> {
            ServerLevel level = (ServerLevel) context.player().level();
            MinecraftServer server = level.getServer();
            
            server.execute(() -> {
                if (context.player().level().getBlockEntity(payload.pos()) instanceof RadioBlockEntity radioEntity) {
                    radioEntity.setPlaying(false);
                    
                    // Sincronizar con todos los clientes cercanos
                    server.getPlayerList().getPlayers().forEach(player -> {
                        if (player.level() == context.player().level()) {
                            double distance = player.distanceToSqr(
                                payload.pos().getX(), 
                                payload.pos().getY(), 
                                payload.pos().getZ()
                            );
                            if (distance < 64 * 64) {
                                ServerPlayNetworking.send(player, payload);
                            }
                        }
                    });
                }
            });
        });
        
        System.out.println("Radio Networking registrado con soporte multiplayer!");
    }
}
