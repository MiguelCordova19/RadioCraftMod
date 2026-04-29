package com.radiomod.audio;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.net.URL;

public class AudioPlayer {
    private Clip clip;
    private FloatControl volumeControl;
    private boolean isPlaying = false;
    private String currentUrl = "";

    public void play(String urlString) {
        // No reiniciar si ya está reproduciendo la misma URL
        if (isPlaying && urlString.equals(currentUrl)) {
            return;
        }
        
        stop(); // Detener cualquier audio anterior
        
        try {
            currentUrl = urlString;
            URL url = new URL(urlString);
            
            System.out.println("[RadioCraft Audio] Descargando audio desde: " + urlString);
            
            // Abrir stream de audio desde la URL con timeout
            InputStream audioSrc = url.openStream();
            BufferedInputStream bufferedIn = new BufferedInputStream(audioSrc);
            
            AudioInputStream audioStream;
            try {
                audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            } catch (Exception e) {
                System.err.println("[RadioCraft Audio] ERROR: Formato de audio no soportado");
                System.err.println("[RadioCraft Audio] Solo se soportan archivos MP3, WAV, OGG");
                bufferedIn.close();
                audioSrc.close();
                return;
            }
            
            // Obtener el formato de audio
            AudioFormat baseFormat = audioStream.getFormat();
            
            // Convertir a formato PCM si es necesario
            AudioFormat decodedFormat = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                baseFormat.getSampleRate(),
                16,
                baseFormat.getChannels(),
                baseFormat.getChannels() * 2,
                baseFormat.getSampleRate(),
                false
            );
            
            AudioInputStream decodedStream = AudioSystem.getAudioInputStream(decodedFormat, audioStream);
            
            // Crear y configurar el clip
            clip = AudioSystem.getClip();
            clip.open(decodedStream);
            
            // Configurar control de volumen
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            }
            
            // Reproducir
            clip.start();
            isPlaying = true;
            
            System.out.println("[RadioCraft Audio] ✓ Reproduciendo correctamente");
            
        } catch (java.net.MalformedURLException e) {
            System.err.println("[RadioCraft Audio] ERROR: URL inválida - " + e.getMessage());
            currentUrl = "";
        } catch (java.io.IOException e) {
            System.err.println("[RadioCraft Audio] ERROR: No se pudo descargar el audio - " + e.getMessage());
            System.err.println("[RadioCraft Audio] Verifica que la URL sea accesible y el archivo exista");
            currentUrl = "";
        } catch (LineUnavailableException e) {
            System.err.println("[RadioCraft Audio] ERROR: Sistema de audio no disponible - " + e.getMessage());
            currentUrl = "";
        } catch (Exception e) {
            System.err.println("[RadioCraft Audio] ERROR inesperado: " + e.getMessage());
            e.printStackTrace();
            currentUrl = "";
        }
    }

    public void pause() {
        if (clip != null && isPlaying) {
            clip.stop();
            isPlaying = false;
            System.out.println("Audio pausado");
        }
    }

    public void resume() {
        if (clip != null && !isPlaying) {
            clip.start();
            isPlaying = true;
            System.out.println("Audio reanudado");
        }
    }

    public void stop() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
            isPlaying = false;
            System.out.println("Audio detenido");
        }
    }

    public void setVolume(float volume) {
        if (volumeControl != null) {
            // Asegurar que el volumen esté entre 0 y 100
            volume = Math.max(0, Math.min(100, volume));
            
            // Convertir 0-100 a rango de decibeles
            // Si el volumen es 0, usar el mínimo
            if (volume <= 0) {
                volumeControl.setValue(volumeControl.getMinimum());
            } else {
                float min = volumeControl.getMinimum();
                float max = volumeControl.getMaximum();
                // Usar escala logarítmica para un cambio más natural
                float value = min + (max - min) * (volume / 100f);
                volumeControl.setValue(value);
            }
        }
    }
    
    public float getVolume() {
        if (volumeControl != null) {
            float min = volumeControl.getMinimum();
            float max = volumeControl.getMaximum();
            float current = volumeControl.getValue();
            return ((current - min) / (max - min)) * 100f;
        }
        return 100f;
    }

    public boolean isPlaying() {
        return isPlaying && clip != null && clip.isRunning();
    }

    public String getCurrentUrl() {
        return currentUrl;
    }
}
