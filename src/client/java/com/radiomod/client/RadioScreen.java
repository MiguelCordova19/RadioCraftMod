package com.radiomod.client;

import com.radiomod.block.RadioBlockEntity;
import com.radiomod.network.PlayRadioPayload;
import com.radiomod.network.StopRadioPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;

public class RadioScreen extends Screen {
    private final RadioBlockEntity radioEntity;
    private final BlockPos blockPos;
    private final Screen parent;
    private EditBox urlInput;
    private Button playButton;
    private Button stopButton;
    private Button closeButton;

    public RadioScreen(RadioBlockEntity radioEntity, BlockPos pos, Screen parent) {
        super(Component.literal("Radio"));
        this.radioEntity = radioEntity;
        this.blockPos = pos;
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // Campo de texto para la URL
        urlInput = new EditBox(
            this.font,
            centerX - 150,
            centerY - 30,
            300,
            20,
            Component.literal("URL")
        );
        urlInput.setMaxLength(500);
        urlInput.setValue(radioEntity.getAudioUrl());
        urlInput.setHint(Component.literal("Ingresa la URL del audio..."));
        this.addRenderableWidget(urlInput);

        // Botón Play
        playButton = Button.builder(
            Component.literal("▶ Play"),
            button -> {
                String url = urlInput.getValue();
                if (url.isEmpty()) {
                    System.out.println("[RadioCraft GUI] ERROR: URL vacía");
                    return;
                }
                
                // Validar que sea una URL de Discord
                if (!isValidDiscordUrl(url)) {
                    System.out.println("[RadioCraft GUI] ERROR: URL no válida. Solo se permiten URLs de Discord CDN");
                    // Mostrar mensaje de error al jugador
                    if (this.minecraft != null && this.minecraft.player != null) {
                        this.minecraft.player.sendSystemMessage(
                            Component.literal("§c[RadioCraft] Error: Solo se permiten URLs de Discord CDN")
                        );
                        this.minecraft.player.sendSystemMessage(
                            Component.literal("§e[RadioCraft] Ejemplo: https://cdn.discordapp.com/attachments/...")
                        );
                    }
                    return;
                }
                
                System.out.println("[RadioCraft GUI] Enviando packet PlayRadio: url=" + url);
                // Enviar packet al servidor
                ClientPlayNetworking.send(new PlayRadioPayload(blockPos, url));
                
                // Reproducir localmente también
                radioEntity.setAudioUrl(url);
                radioEntity.playAudio();
            }
        )
        .bounds(centerX - 100, centerY + 10, 95, 20)
        .build();
        this.addRenderableWidget(playButton);

        // Botón Stop
        stopButton = Button.builder(
            Component.literal("■ Stop"),
            button -> {
                System.out.println("[RadioCraft GUI] Enviando packet StopRadio");
                // Enviar packet al servidor
                ClientPlayNetworking.send(new StopRadioPayload(blockPos));
                
                // Detener localmente también
                radioEntity.stopAudio();
            }
        )
        .bounds(centerX + 5, centerY + 10, 95, 20)
        .build();
        this.addRenderableWidget(stopButton);

        // Botón Cerrar
        closeButton = Button.builder(
            Component.literal("Cerrar"),
            button -> this.onClose()
        )
        .bounds(centerX - 50, centerY + 40, 100, 20)
        .build();
        this.addRenderableWidget(closeButton);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // Título
        graphics.text(
            this.font,
            "Radio - Reproductor de Audio",
            centerX - this.font.width("Radio - Reproductor de Audio") / 2,
            centerY - 60,
            0xFFFFFF,
            true
        );

        // Instrucciones
        String instructions = "Solo URLs de Discord CDN (cdn.discordapp.com)";
        graphics.text(
            this.font,
            instructions,
            centerX - this.font.width(instructions) / 2,
            centerY - 45,
            0xFFAA00,
            true
        );

        // Estado
        String status = radioEntity.isPlaying() ? "▶ Reproduciendo..." : "■ Detenido";
        int statusColor = radioEntity.isPlaying() ? 0x00FF00 : 0xFF0000;
        graphics.text(
            this.font,
            status,
            centerX - this.font.width(status) / 2,
            centerY + 70,
            statusColor,
            true
        );
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
    
    // Validar que la URL sea de Discord CDN
    private boolean isValidDiscordUrl(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        
        // Verificar que sea una URL de Discord CDN
        return url.startsWith("https://cdn.discordapp.com/") || 
               url.startsWith("https://media.discordapp.net/");
    }
}
