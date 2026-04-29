package com.radiomod.client;

import com.radiomod.RadioMod;
import com.radiomod.block.RadioBlockEntity;
import com.radiomod.network.PlayRadioPayload;
import com.radiomod.network.StopRadioPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

public class RadioModClient implements ClientModInitializer {
    private static boolean wasRightClickPressed = false;
    
    // Configuración de audio posicional
    private static final double MAX_HEARING_DISTANCE = 32.0; // Distancia máxima en bloques
    private static final double MIN_HEARING_DISTANCE = 4.0;  // Distancia donde el volumen es 100%
    
    // Mapa para rastrear radios activas
    private static final Map<BlockPos, RadioBlockEntity> activeRadios = new HashMap<>();

    @Override
    public void onInitializeClient() {
        // Registrar receptores de packets del servidor
        ClientPlayNetworking.registerGlobalReceiver(PlayRadioPayload.TYPE, (payload, context) -> {
            System.out.println("[RadioCraft Client] Recibido packet PlayRadio: pos=" + payload.pos() + ", url=" + payload.url());
            context.client().execute(() -> {
                if (context.client().level != null && 
                    context.client().level.getBlockEntity(payload.pos()) instanceof RadioBlockEntity radioEntity) {
                    System.out.println("[RadioCraft Client] Reproduciendo audio en radio");
                    radioEntity.setAudioUrl(payload.url());
                    radioEntity.playAudio();
                } else {
                    System.out.println("[RadioCraft Client] ERROR: No se encontró RadioBlockEntity en " + payload.pos());
                }
            });
        });
        
        ClientPlayNetworking.registerGlobalReceiver(StopRadioPayload.TYPE, (payload, context) -> {
            System.out.println("[RadioCraft Client] Recibido packet StopRadio: pos=" + payload.pos());
            context.client().execute(() -> {
                if (context.client().level != null && 
                    context.client().level.getBlockEntity(payload.pos()) instanceof RadioBlockEntity radioEntity) {
                    radioEntity.stopAudio();
                }
            });
        });
        
        // Registrar el evento de clic derecho
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) return;

            boolean isRightClickPressed = client.options.keyUse.isDown();
            
            if (isRightClickPressed && !wasRightClickPressed) {
                // Detectar si el jugador está mirando una radio
                HitResult hitResult = client.hitResult;
                if (hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
                    BlockHitResult blockHit = (BlockHitResult) hitResult;
                    BlockPos pos = blockHit.getBlockPos();
                    
                    if (client.level.getBlockEntity(pos) instanceof RadioBlockEntity radioEntity) {
                        if (client.level.getBlockState(pos).getBlock() == RadioMod.RADIO_BLOCK) {
                            RadioScreenHandler.openScreen(radioEntity, pos);
                        }
                    }
                }
            }
            
            wasRightClickPressed = isRightClickPressed;
            
            // Actualizar volumen de todas las radios basado en distancia
            updatePositionalAudio(client);
        });

        System.out.println("RadioCraft Client iniciado con audio posicional y soporte multiplayer! v1.0.1");
    }
    
    private void updatePositionalAudio(Minecraft client) {
        if (client.player == null || client.level == null) return;
        
        Vec3 playerPos = client.player.position();
        
        // Iterar sobre las radios activas registradas
        activeRadios.entrySet().removeIf(entry -> {
            BlockPos radioPos = entry.getKey();
            RadioBlockEntity radioEntity = entry.getValue();
            
            // Verificar que la radio todavía existe y está cargada
            if (client.level.getBlockEntity(radioPos) != radioEntity) {
                // La radio fue removida o el chunk fue descargado
                return true;
            }
            
            if (radioEntity.isPlaying()) {
                // Calcular distancia al jugador
                double distance = Math.sqrt(
                    Math.pow(playerPos.x - radioPos.getX() - 0.5, 2) +
                    Math.pow(playerPos.y - radioPos.getY() - 0.5, 2) +
                    Math.pow(playerPos.z - radioPos.getZ() - 0.5, 2)
                );
                
                // Calcular volumen basado en distancia
                float volume = calculateVolumeFromDistance(distance);
                
                // Aplicar volumen
                if (radioEntity.getAudioPlayer() != null) {
                    radioEntity.getAudioPlayer().setVolume(volume);
                }
                
                return false; // Mantener en la lista
            } else {
                // Remover si ya no está reproduciendo
                return true;
            }
        });
    }
    
    private float calculateVolumeFromDistance(double distance) {
        if (distance <= MIN_HEARING_DISTANCE) {
            // Volumen máximo si está cerca
            return 100f;
        } else if (distance >= MAX_HEARING_DISTANCE) {
            // Sin sonido si está muy lejos
            return 0f;
        } else {
            // Interpolación logarítmica para un fade más natural
            double normalizedDistance = (distance - MIN_HEARING_DISTANCE) / (MAX_HEARING_DISTANCE - MIN_HEARING_DISTANCE);
            // Usar curva cuadrática inversa para un fade más suave
            float volume = (float) (100.0 * (1.0 - Math.pow(normalizedDistance, 2)));
            return Math.max(0f, Math.min(100f, volume));
        }
    }
    
    public static void registerActiveRadio(BlockPos pos, RadioBlockEntity entity) {
        activeRadios.put(pos, entity);
    }
    
    public static void unregisterActiveRadio(BlockPos pos) {
        activeRadios.remove(pos);
    }
}
