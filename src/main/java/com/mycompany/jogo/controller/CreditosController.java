package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import java.io.IOException;
import javafx.fxml.FXML;

/** Controla a tela de créditos (creditos.fxml): só tem o botão de voltar ao menu. */
public class CreditosController {

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menuPrincipal");
    }
}