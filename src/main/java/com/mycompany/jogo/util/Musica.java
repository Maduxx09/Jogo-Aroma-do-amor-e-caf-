package com.mycompany.jogo.util;

import com.mycompany.jogo.App;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/** Música de fundo do jogo. */
public class Musica {

    private static MediaPlayer player;

    public static void tocar() {
        try {
            var arquivo = App.class.getResource("musica.mp3");
            if (arquivo == null || player != null) return;

            player = new MediaPlayer(new Media(arquivo.toExternalForm()));
            player.setCycleCount(MediaPlayer.INDEFINITE); // repete sempre
            player.setVolume(0.3);                        // de 0 a 1
            player.setOnError(() -> System.err.println("Erro na música: " + player.getError()));
            player.play();
        } catch (Exception e) {
            // se o áudio falhar, o jogo abre mesmo assim
            System.err.println("Não foi possível tocar a música: " + e.getMessage());
        }
    }
}
