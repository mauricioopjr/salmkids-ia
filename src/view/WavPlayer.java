package view;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/** Toca arquivos .wav empacotados no projeto. */
public class WavPlayer {

    public static synchronized void tocar(String arquivoWav) {
        try (InputStream is = WavPlayer.class.getResourceAsStream(arquivoWav)) {
            if (is == null) {
                System.err.println("Arquivo de áudio não encontrado: " + arquivoWav);
                return;
            }
            AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(is));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException | IllegalArgumentException e) {
            // Sem placa de som ou formato não suportado: o jogo continua sem áudio.
            System.err.println("Áudio indisponível: " + e.getMessage());
        }
    }
}
