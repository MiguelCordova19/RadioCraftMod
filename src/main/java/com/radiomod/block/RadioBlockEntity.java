package com.radiomod.block;

import com.radiomod.RadioMod;
import com.radiomod.audio.AudioPlayer;
import com.radiomod.network.PlayRadioPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RadioBlockEntity extends BlockEntity {
    private String audioUrl = "";
    private transient AudioPlayer audioPlayer;
    private boolean isPlaying = false;
    private int syncTimer = 0;
    private static final int SYNC_INTERVAL = 20; // Sincronizar cada segundo (20 ticks)

    public RadioBlockEntity(BlockPos pos, BlockState state) {
        super(RadioMod.RADIO_BLOCK_ENTITY, pos, state);
        this.audioPlayer = new AudioPlayer();
    }

    public void setAudioUrl(String url) {
        this.audioUrl = url;
        setChanged();
    }

    public String getAudioUrl() {
        return audioUrl;
    }
    
    public void setPlaying(boolean playing) {
        this.isPlaying = playing;
        setChanged();
    }

    public void playAudio() {
        if (!audioUrl.isEmpty()) {
            if (audioPlayer == null) {
                audioPlayer = new AudioPlayer();
            }
            
            // Solo reproducir si no está ya reproduciendo la misma URL
            if (!audioPlayer.isPlaying() || !audioUrl.equals(audioPlayer.getCurrentUrl())) {
                audioPlayer.play(audioUrl);
                isPlaying = true;
                setChanged();
                
                // Registrar en el sistema de audio posicional (solo en cliente)
                if (level != null && level.isClientSide()) {
                    try {
                        Class<?> clientClass = Class.forName("com.radiomod.client.RadioModClient");
                        java.lang.reflect.Method method = clientClass.getMethod("registerActiveRadio", BlockPos.class, RadioBlockEntity.class);
                        method.invoke(null, worldPosition, this);
                    } catch (Exception e) {
                        // Ignorar si no estamos en el cliente
                    }
                }
            } else {
                // Ya está reproduciendo la misma URL, solo marcar como playing
                isPlaying = true;
            }
        }
    }

    public void pauseAudio() {
        if (audioPlayer != null) {
            audioPlayer.pause();
        }
        isPlaying = false;
        setChanged();
    }

    public void stopAudio() {
        if (audioPlayer != null) {
            audioPlayer.stop();
        }
        isPlaying = false;
        setChanged();
        
        // Desregistrar del sistema de audio posicional (solo en cliente)
        if (level != null && level.isClientSide()) {
            try {
                Class<?> clientClass = Class.forName("com.radiomod.client.RadioModClient");
                java.lang.reflect.Method method = clientClass.getMethod("unregisterActiveRadio", BlockPos.class);
                method.invoke(null, worldPosition);
            } catch (Exception e) {
                // Ignorar si no estamos en el cliente
            }
        }
    }

    public boolean isPlaying() {
        return isPlaying && audioPlayer != null && audioPlayer.isPlaying();
    }

    public AudioPlayer getAudioPlayer() {
        if (audioPlayer == null) {
            audioPlayer = new AudioPlayer();
        }
        return audioPlayer;
    }
    
    // Método tick para sincronización periódica (solo servidor)
    public static void tick(Level level, BlockPos pos, BlockState state, RadioBlockEntity blockEntity) {
        if (level.isClientSide() || !blockEntity.isPlaying) {
            return;
        }
        
        blockEntity.syncTimer++;
        
        // Sincronizar cada segundo
        if (blockEntity.syncTimer >= SYNC_INTERVAL) {
            blockEntity.syncTimer = 0;
            blockEntity.syncWithNearbyPlayers((ServerLevel) level);
        }
    }
    
    // Sincronizar con jugadores cercanos
    private void syncWithNearbyPlayers(ServerLevel level) {
        if (audioUrl.isEmpty() || !isPlaying) {
            return;
        }
        
        PlayRadioPayload payload = new PlayRadioPayload(worldPosition, audioUrl);
        
        // Enviar a todos los jugadores dentro de 64 bloques
        for (ServerPlayer player : level.players()) {
            double distance = player.distanceToSqr(
                worldPosition.getX(), 
                worldPosition.getY(), 
                worldPosition.getZ()
            );
            
            if (distance < 64 * 64) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }
}
